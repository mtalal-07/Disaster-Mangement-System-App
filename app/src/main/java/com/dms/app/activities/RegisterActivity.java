package com.dms.app.activities;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.dms.app.R;
import com.dms.app.api.SupabaseService;
import com.dms.app.databinding.ActivityRegisterBinding;
import com.dms.app.utils.Constants;
import com.dms.app.utils.Validator;

public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
    private SupabaseService supabaseService;
    private static final String TAG = "RegisterActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        try {
            binding = ActivityRegisterBinding.inflate(getLayoutInflater());
            setContentView(binding.getRoot());

            supabaseService = SupabaseService.getInstance();
            setupClickListeners();
        } catch (Exception e) {
            Log.e(TAG, "onCreate Error: " + e.getMessage());
        }
    }

    private void setupClickListeners() {
        if (binding == null) return;

        binding.registerButton.setOnClickListener(v -> attemptRegister());
        binding.loginTextView.setOnClickListener(v -> finish());
    }

    private void attemptRegister() {
        if (binding == null) return;

        String name = binding.nameEditText.getText().toString().trim();
        String email = binding.emailEditText.getText().toString().trim();
        String phone = binding.phoneEditText.getText().toString().trim();
        String password = binding.passwordEditText.getText().toString().trim();
        String confirmPassword = binding.confirmPasswordEditText.getText().toString().trim();

        if (!validateInputs(name, email, phone, password, confirmPassword)) {
            return;
        }

        showProgress(true);

        if (email.equals(Constants.DEMO_EMAIL) && password.equals(Constants.DEMO_PASSWORD)) {
            runOnUiThread(() -> {
                showProgress(false);
                Toast.makeText(RegisterActivity.this, R.string.register_success, Toast.LENGTH_SHORT).show();
                finish();
            });
            return;
        }

        // Use Supabase for registration
        new Thread(() -> {
            try {
                android.util.Log.d(TAG, "Starting registration for email: " + email);
                String error = supabaseService.signUpUserWithError(email, password, name, phone);
                android.util.Log.d(TAG, "Registration error: " + error);
                runOnUiThread(() -> {
                    showProgress(false);
                    if (error == null) {
                        Toast.makeText(RegisterActivity.this, R.string.register_success, Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        android.util.Log.e(TAG, "Registration failed: " + error);
                        Toast.makeText(RegisterActivity.this, "Registration failed: " + error, Toast.LENGTH_LONG).show();
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    showProgress(false);
                    android.util.Log.e(TAG, "Registration exception: " + e.getMessage());
                    e.printStackTrace();
                    Toast.makeText(RegisterActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private boolean validateInputs(String name, String email, String phone, String password, String confirmPassword) {
        boolean isValid = true;
        if (!Validator.isValidName(name)) {
            binding.nameInputLayout.setError(getString(R.string.error_short_name));
            isValid = false;
        } else binding.nameInputLayout.setError(null);

        if (!Validator.isValidEmail(email)) {
            binding.emailInputLayout.setError(getString(R.string.error_invalid_email));
            isValid = false;
        } else binding.emailInputLayout.setError(null);

        if (!Validator.isValidPhone(phone)) {
            binding.phoneInputLayout.setError(getString(R.string.error_invalid_phone));
            isValid = false;
        } else binding.phoneInputLayout.setError(null);

        if (!Validator.isValidPassword(password)) {
            binding.passwordInputLayout.setError(getString(R.string.error_short_password));
            isValid = false;
        } else binding.passwordInputLayout.setError(null);

        if (!password.equals(confirmPassword)) {
            binding.confirmPasswordInputLayout.setError(getString(R.string.passwords_not_match));
            isValid = false;
        } else binding.confirmPasswordInputLayout.setError(null);

        return isValid;
    }

    private void showProgress(boolean show) {
        if (binding == null) return;
        binding.registerButton.setEnabled(!show);
        binding.registerButton.setText(show ? R.string.loading : R.string.register);
    }
}
