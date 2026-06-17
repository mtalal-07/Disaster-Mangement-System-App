package com.dms.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.dms.app.R;
import com.dms.app.api.SupabaseService;
import com.dms.app.databinding.ActivityLoginBinding;
import com.dms.app.models.User;
import com.dms.app.utils.Constants;
import com.dms.app.utils.SessionManager;
import com.dms.app.utils.Validator;

/**
 * Login Activity - Handles user authentication with Supabase
 */
public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private SupabaseService supabaseService;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // 1. Initialize session manager
        sessionManager = new SessionManager(this);

        // 2. Check if user is already logged in
        if (sessionManager.isLoggedIn()) {
            navigateToMainActivity();
            finish();
            return;
        }

        // 3. Initialize View Binding
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // 4. Initialize Supabase Service
        supabaseService = SupabaseService.getInstance();

        // 5. Setup listeners
        setupClickListeners();
    }

    private void setupClickListeners() {
        if (binding == null) return;

        // Login Button
        binding.loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                attemptLogin();
            }
        });

        // Register TextView
        binding.registerTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
            }
        });

        // Forgot Password
        binding.forgotPasswordTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(LoginActivity.this, 
                    "Contact admin to reset password", 
                    Toast.LENGTH_LONG).show();
            }
        });
    }

    private void attemptLogin() {
        String email = binding.emailEditText.getText().toString().trim();
        String password = binding.passwordEditText.getText().toString().trim();

        if (!validateInputs(email, password)) {
            return;
        }

        showProgress(true);

        // Check for admin credentials
        if (email.equals(Constants.ADMIN_EMAIL) && password.equals(Constants.ADMIN_PASSWORD)) {
            User adminUser = new User();
            adminUser.setId("admin-user-id");
            adminUser.setName(Constants.ADMIN_NAME);
            adminUser.setEmail(Constants.ADMIN_EMAIL);
            adminUser.setPhone(Constants.ADMIN_PHONE);

            sessionManager.saveLoginSession(adminUser, "admin");
            showProgress(false);
            Toast.makeText(LoginActivity.this, "Admin Login Successful", Toast.LENGTH_SHORT).show();
            navigateToAdminPanel();
            finish();
            return;
        }

        // Check for demo credentials
        if (email.equals(Constants.DEMO_EMAIL) && password.equals(Constants.DEMO_PASSWORD)) {
            User demoUser = new User();
            demoUser.setId("demo-user-id");
            demoUser.setName(Constants.DEMO_NAME);
            demoUser.setEmail(Constants.DEMO_EMAIL);
            demoUser.setPhone(Constants.DEMO_PHONE);

            sessionManager.saveLoginSession(demoUser, "user");
            showProgress(false);
            Toast.makeText(LoginActivity.this, R.string.login_success, Toast.LENGTH_SHORT).show();
            navigateToMainActivity();
            finish();
            return;
        }

        // Use Supabase for login
        new Thread(() -> {
            try {
                User user = supabaseService.signInUser(email, password);
                runOnUiThread(() -> {
                    showProgress(false);
                    if (user != null) {
                        sessionManager.saveLoginSession(user, "user");
                        Toast.makeText(LoginActivity.this, R.string.login_success, Toast.LENGTH_SHORT).show();
                        navigateToMainActivity();
                        finish();
                    } else {
                        Toast.makeText(LoginActivity.this, getString(R.string.invalid_credentials), Toast.LENGTH_SHORT).show();
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    showProgress(false);
                    Toast.makeText(LoginActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private boolean validateInputs(String email, String password) {
        boolean isValid = true;

        if (!Validator.isValidEmail(email)) {
            binding.emailInputLayout.setError(getString(R.string.error_invalid_email));
            isValid = false;
        } else {
            binding.emailInputLayout.setError(null);
        }

        if (!Validator.isRequiredFieldFilled(password)) {
            binding.passwordInputLayout.setError(getString(R.string.error_empty_field));
            isValid = false;
        } else {
            binding.passwordInputLayout.setError(null);
        }

        return isValid;
    }

    private void showProgress(boolean show) {
        if (binding == null) return;
        if (show) {
            binding.loginButton.setEnabled(false);
            binding.loginButton.setText(R.string.loading);
        } else {
            binding.loginButton.setEnabled(true);
            binding.loginButton.setText(R.string.login);
        }
    }

    private void navigateToMainActivity() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    private void navigateToAdminPanel() {
        Intent intent = new Intent(LoginActivity.this, AdminDashboardActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}
