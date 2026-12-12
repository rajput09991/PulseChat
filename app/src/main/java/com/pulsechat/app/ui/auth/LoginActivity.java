package com.pulsechat.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.pulsechat.app.R;
import com.pulsechat.app.data.FirebaseRepository;
import com.pulsechat.app.ui.main.HomeActivity;
import com.pulsechat.app.util.ValidationUtils;

/**
 * Handles user sign-in via Firebase Authentication email/password credentials.
 */
public class LoginActivity extends AppCompatActivity {
    private EditText emailInput;
    private EditText passwordInput;
    private Button signInButton;
    private ProgressBar progressBar;
    private FirebaseRepository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        repository = new FirebaseRepository();
        emailInput = findViewById(R.id.loginEmailInput);
        passwordInput = findViewById(R.id.loginPasswordInput);
        signInButton = findViewById(R.id.loginButton);
        progressBar = findViewById(R.id.loginProgressBar);
        TextView registerLink = findViewById(R.id.goToRegisterText);

        registerLink.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
            finish();
        });

        signInButton.setOnClickListener(v -> attemptLogin());
    }

    private void attemptLogin() {
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString();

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

        setLoading(true);
        repository.getAuth().signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    setLoading(false);
                    if (task.isSuccessful()) {
                        startActivity(new Intent(LoginActivity.this, HomeActivity.class));
                        finish();
                    } else {
                        String message = task.getException() != null
                                ? task.getException().getMessage()
                                : getString(R.string.error_auth_failed);
                        Toast.makeText(LoginActivity.this, message, Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        signInButton.setEnabled(!loading);
    }
}
