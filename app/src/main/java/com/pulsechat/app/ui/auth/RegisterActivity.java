package com.pulsechat.app.ui.auth;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.storage.StorageReference;
import com.pulsechat.app.R;
import com.pulsechat.app.data.FirebaseRepository;
import com.pulsechat.app.model.UserProfile;
import com.pulsechat.app.ui.main.HomeActivity;
import com.pulsechat.app.util.ValidationUtils;

import de.hdodenhof.circleimageview.CircleImageView;

/**
 * Registers a new user account, uploads an optional avatar, and saves the profile to Firebase.
 */
public class RegisterActivity extends AppCompatActivity {
    private CircleImageView avatarView;
    private EditText nameInput;
    private EditText emailInput;
    private EditText passwordInput;
    private EditText confirmPasswordInput;
    private Button registerButton;
    private ProgressBar progressBar;

    private Uri selectedAvatarUri;
    private FirebaseRepository repository;

    private final ActivityResultLauncher<String> pickAvatarLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    selectedAvatarUri = uri;
                    avatarView.setImageURI(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        repository = new FirebaseRepository();
        avatarView = findViewById(R.id.registerAvatarImage);
        nameInput = findViewById(R.id.registerNameInput);
        emailInput = findViewById(R.id.registerEmailInput);
        passwordInput = findViewById(R.id.registerPasswordInput);
        confirmPasswordInput = findViewById(R.id.registerConfirmPasswordInput);
        registerButton = findViewById(R.id.registerButton);
        progressBar = findViewById(R.id.registerProgressBar);
        TextView loginLink = findViewById(R.id.goToLoginText);

        avatarView.setOnClickListener(v -> pickAvatarLauncher.launch("image/*"));
        loginLink.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });
        registerButton.setOnClickListener(v -> attemptRegistration());
    }

    private void attemptRegistration() {
        String displayName = nameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString();
        String confirmPassword = confirmPasswordInput.getText().toString();

        if (!ValidationUtils.isNonEmpty(displayName)) {
            nameInput.setError(getString(R.string.error_empty_name));
            nameInput.requestFocus();
            return;
        }
        if (!ValidationUtils.isValidEmail(email)) {
            emailInput.setError(getString(R.string.error_invalid_email));
            emailInput.requestFocus();
            return;
        }
        if (!ValidationUtils.isValidPassword(password)) {
            passwordInput.setError(getString(R.string.error_short_password));
            passwordInput.requestFocus();
            return;
        }
        if (!ValidationUtils.doPasswordsMatch(password, confirmPassword)) {
            confirmPasswordInput.setError(getString(R.string.error_password_mismatch));
            confirmPasswordInput.requestFocus();
            return;
        }

        setLoading(true);
        repository.getAuth().createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful() || task.getResult().getUser() == null) {
                        setLoading(false);
                        String message = task.getException() != null
                                ? task.getException().getMessage()
                                : getString(R.string.error_registration_failed);
                        Toast.makeText(RegisterActivity.this, message, Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String uid = task.getResult().getUser().getUid();
                    if (selectedAvatarUri != null) {
                        uploadAvatarAndSaveProfile(uid, displayName, email);
                    } else {
                        saveUserProfile(uid, displayName, email, "");
                    }
                });
    }

    private void uploadAvatarAndSaveProfile(String uid, String displayName, String email) {
        StorageReference avatarRef = repository.getAvatarStorageRef(uid);
        avatarRef.putFile(selectedAvatarUri)
                .addOnSuccessListener(taskSnapshot -> avatarRef.getDownloadUrl()
                        .addOnSuccessListener(uri ->
                                saveUserProfile(uid, displayName, email, uri.toString()))
                        .addOnFailureListener(e ->
                                saveUserProfile(uid, displayName, email, "")))
                .addOnFailureListener(e -> {
                    Toast.makeText(RegisterActivity.this,
                            getString(R.string.error_avatar_upload_fallback),
                            Toast.LENGTH_SHORT).show();
                    saveUserProfile(uid, displayName, email, "");
                });
    }

    private void saveUserProfile(String uid, String displayName, String email, String avatarUrl) {
        UserProfile profile = new UserProfile(
                uid,
                displayName,
                email,
                avatarUrl,
                FirebaseRepository.DEFAULT_STATUS
        );
        repository.getUserRef(uid).setValue(profile)
                .addOnCompleteListener(task -> {
                    setLoading(false);
                    if (task.isSuccessful()) {
                        startActivity(new Intent(RegisterActivity.this, HomeActivity.class));
                        finish();
                    } else {
                        Toast.makeText(RegisterActivity.this,
                                getString(R.string.error_profile_save),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        registerButton.setEnabled(!loading);
    }
}
