package com.pulsechat.app.ui.settings;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.StorageReference;
import com.pulsechat.app.R;
import com.pulsechat.app.data.FirebaseRepository;
import com.pulsechat.app.model.UserProfile;
import com.pulsechat.app.util.ValidationUtils;
import com.squareup.picasso.Picasso;

import java.util.HashMap;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;

/**
 * Allows the signed-in user to update their display name, status message, and profile photo.
 */
public class ProfileSettingsActivity extends AppCompatActivity {
    private CircleImageView avatarView;
    private EditText nameInput;
    private EditText statusInput;
    private Button saveButton;
    private ProgressBar progressBar;

    private FirebaseRepository repository;
    private String currentUid;
    private String existingAvatarUrl = "";
    private Uri newAvatarUri;

    private final ActivityResultLauncher<String> pickAvatarLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    newAvatarUri = uri;
                    avatarView.setImageURI(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile_settings);
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        repository = new FirebaseRepository();
        currentUid = repository.getCurrentUid();
        if (currentUid == null) {
            finish();
            return;
        }

        avatarView = findViewById(R.id.settingsAvatarImage);
        nameInput = findViewById(R.id.settingsNameInput);
        statusInput = findViewById(R.id.settingsStatusInput);
        saveButton = findViewById(R.id.settingsSaveButton);
        progressBar = findViewById(R.id.settingsProgressBar);
        ImageButton backButton = findViewById(R.id.settingsBackButton);

        loadProfile();

        backButton.setOnClickListener(v -> finish());
        avatarView.setOnClickListener(v -> pickAvatarLauncher.launch("image/*"));
        saveButton.setOnClickListener(v -> saveProfileChanges());
    }

    private void loadProfile() {
        setLoading(true);
        repository.getUserRef(currentUid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                setLoading(false);
                UserProfile profile = snapshot.getValue(UserProfile.class);
                if (profile == null) {
                    return;
                }
                nameInput.setText(profile.getDisplayName());
                statusInput.setText(profile.getStatusText());
                existingAvatarUrl = profile.getAvatarUrl() != null ? profile.getAvatarUrl() : "";

                if (ValidationUtils.isNonEmpty(existingAvatarUrl)) {
                    Picasso.get()
                            .load(existingAvatarUrl)
                            .placeholder(R.drawable.ic_default_avatar)
                            .error(R.drawable.ic_default_avatar)
                            .into(avatarView);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                setLoading(false);
                Toast.makeText(ProfileSettingsActivity.this,
                        R.string.error_loading_profile,
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveProfileChanges() {
        String displayName = nameInput.getText().toString().trim();
        String statusText = statusInput.getText().toString().trim();

        if (!ValidationUtils.isNonEmpty(displayName)) {
            nameInput.setError(getString(R.string.error_empty_name));
            nameInput.requestFocus();
            return;
        }
        if (!ValidationUtils.isNonEmpty(statusText)) {
            statusText = FirebaseRepository.DEFAULT_STATUS;
        }

        setLoading(true);
        String finalStatus = statusText;
        if (newAvatarUri != null) {
            StorageReference avatarRef = repository.getAvatarStorageRef(currentUid);
            avatarRef.putFile(newAvatarUri)
                    .addOnSuccessListener(taskSnapshot -> avatarRef.getDownloadUrl()
                            .addOnSuccessListener(uri ->
                                    applyProfileUpdate(displayName, finalStatus, uri.toString()))
                            .addOnFailureListener(e -> onSaveFailure()))
                    .addOnFailureListener(e -> onSaveFailure());
        } else {
            applyProfileUpdate(displayName, finalStatus, existingAvatarUrl);
        }
    }

    private void applyProfileUpdate(String displayName, String statusText, String avatarUrl) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("displayName", displayName);
        updates.put("statusText", statusText);
        updates.put("avatarUrl", avatarUrl != null ? avatarUrl : "");

        repository.getUserRef(currentUid).updateChildren(updates)
                .addOnCompleteListener(task -> {
                    setLoading(false);
                    if (task.isSuccessful()) {
                        Toast.makeText(ProfileSettingsActivity.this,
                                R.string.profile_updated,
                                Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        onSaveFailure();
                    }
                });
    }

    private void onSaveFailure() {
        setLoading(false);
        Toast.makeText(ProfileSettingsActivity.this,
                R.string.error_profile_save,
                Toast.LENGTH_SHORT).show();
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        saveButton.setEnabled(!loading);
    }
}
