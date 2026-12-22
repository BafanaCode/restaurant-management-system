package com.example.restaurantrms;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.restaurantrms.core.common.InputValidator;
import com.example.restaurantrms.databinding.ActivityRegisterBinding;
import com.example.restaurantrms.presentation.auth.AuthViewModel;
import com.example.restaurantrms.presentation.common.EdgeToEdgeHelper;

/**
 * Customer self-registration screen with strict input validation.
 */
public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
    private AuthViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        EdgeToEdgeHelper.setup(this, binding.registerRoot);

        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        binding.registerButton.setOnClickListener(v -> attemptRegister());
        binding.goToLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void attemptRegister() {
        binding.fullNameLayout.setError(null);
        binding.emailLayout.setError(null);
        binding.passwordLayout.setError(null);
        binding.confirmPasswordLayout.setError(null);

        String name = binding.fullNameField.getText() != null ? binding.fullNameField.getText().toString().trim() : "";
        String email = binding.emailField.getText() != null ? binding.emailField.getText().toString().trim() : "";
        String password = binding.passwordField.getText() != null ? binding.passwordField.getText().toString() : "";
        String confirm = binding.confirmPasswordField.getText() != null ? binding.confirmPasswordField.getText().toString() : "";

        if (!InputValidator.isNotBlank(name)) {
            binding.fullNameLayout.setError("Enter your full name");
            return;
        }
        if (!InputValidator.isValidEmail(email)) {
            binding.emailLayout.setError("Enter a valid email address");
            return;
        }
        if (!InputValidator.isValidPassword(password)) {
            binding.passwordLayout.setError("Use 6+ characters with at least 1 uppercase letter and 1 digit");
            return;
        }
        if (!password.equals(confirm)) {
            binding.confirmPasswordLayout.setError("Passwords do not match");
            return;
        }

        viewModel.registerCustomer(name, email, password).observe(this, result -> {
            switch (result.getStatus()) {
                case LOADING:
                    setLoading(true);
                    break;
                case SUCCESS:
                    setLoading(false);
                    Toast.makeText(this, "Account created! Welcome to RestaurantRMS.", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(this, MainActivity.class));
                    finish();
                    break;
                case ERROR:
                    setLoading(false);
                    Toast.makeText(this, result.getErrorMessage(), Toast.LENGTH_LONG).show();
                    break;
            }
        });
    }

    private void setLoading(boolean loading) {
        binding.registerProgress.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.registerButton.setEnabled(!loading);
    }
}
