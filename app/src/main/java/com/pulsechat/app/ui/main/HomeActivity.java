package com.pulsechat.app.ui.main;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;
import com.pulsechat.app.R;
import com.pulsechat.app.data.FirebaseRepository;
import com.pulsechat.app.model.UserProfile;
import com.pulsechat.app.ui.auth.LoginActivity;
import com.pulsechat.app.ui.settings.ProfileSettingsActivity;

import java.util.ArrayList;
import java.util.List;

/**
 * Main contacts hub displaying all other PulseChat users and quick navigation actions.
 */
public class HomeActivity extends AppCompatActivity {
    private final List<UserProfile> contactList = new ArrayList<>();
    private ContactAdapter contactAdapter;
    private TextView emptyStateView;

    private FirebaseRepository repository;
    private DatabaseReference usersRef;
    private ValueEventListener usersListener;
    private String currentUid;

    private final ActivityResultLauncher<Void> cameraLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicturePreview(), bitmap -> {
                if (bitmap != null) {
                    Toast.makeText(this, R.string.camera_photo_captured, Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        repository = new FirebaseRepository();
        currentUid = repository.getCurrentUid();
        if (currentUid == null) {
            redirectToLogin();
            return;
        }

        setContentView(R.layout.activity_home);
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        emptyStateView = findViewById(R.id.emptyContactsText);
        RecyclerView contactsRecycler = findViewById(R.id.contactsRecyclerView);
        contactsRecycler.setLayoutManager(new LinearLayoutManager(this));
        contactAdapter = new ContactAdapter(this, contactList);
        contactsRecycler.setAdapter(contactAdapter);

        ImageView logoutButton = findViewById(R.id.logoutButton);
        ImageView cameraButton = findViewById(R.id.cameraButton);
        ImageView settingsButton = findViewById(R.id.settingsButton);

        logoutButton.setOnClickListener(v -> showLogoutDialog());
        settingsButton.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, ProfileSettingsActivity.class)));
        cameraButton.setOnClickListener(v -> cameraLauncher.launch(null));

        subscribeToContacts();
    }

    private void subscribeToContacts() {
        usersRef = repository.getUsersRef();
        usersListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                contactList.clear();
                for (DataSnapshot child : snapshot.getChildren()) {
                    UserProfile profile = child.getValue(UserProfile.class);
                    if (profile != null && profile.getUid() != null
                            && !profile.getUid().equals(currentUid)) {
                        contactList.add(profile);
                    }
                }
                contactAdapter.notifyDataSetChanged();
                emptyStateView.setVisibility(contactList.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(HomeActivity.this,
                        R.string.error_loading_contacts,
                        Toast.LENGTH_SHORT).show();
            }
        };
        usersRef.addValueEventListener(usersListener);
    }

    private void showLogoutDialog() {
        Dialog dialog = new Dialog(this, R.style.PulseDialog);
        dialog.setContentView(R.layout.dialog_logout);
        Button confirmButton = dialog.findViewById(R.id.confirmLogoutButton);
        Button cancelButton = dialog.findViewById(R.id.cancelLogoutButton);

        confirmButton.setOnClickListener(v -> {
            dialog.dismiss();
            repository.getAuth().signOut();
            redirectToLogin();
        });
        cancelButton.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void redirectToLogin() {
        startActivity(new Intent(HomeActivity.this, LoginActivity.class));
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (usersRef != null && usersListener != null) {
            usersRef.removeEventListener(usersListener);
        }
    }
}
