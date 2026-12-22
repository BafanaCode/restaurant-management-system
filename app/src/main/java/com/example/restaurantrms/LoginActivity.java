package com.example.restaurantrms;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.restaurantrms.core.common.InputValidator;
import com.example.restaurantrms.databinding.ActivityLoginBinding;
import com.example.restaurantrms.presentation.auth.AuthViewModel;
import com.example.restaurantrms.presentation.common.EdgeToEdgeHelper;
import com.example.restaurantrms.presentation.common.ThemePreferences;

/**
 * Entry authentication screen with session persistence, validation, and password reset.
 */
public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private AuthViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemePreferences.applySavedTheme(this);
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        EdgeToEdgeHelper.setup(this, binding.loginRoot);

        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        if (viewModel.isSignedIn()) {
            navigateToMain();
            return;
        }

        binding.loginButton.setOnClickListener(v -> attemptLogin());
        binding.goToRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
            finish();
        });
        binding.forgotPasswordText.setOnClickListener(v -> sendPasswordReset());
    }

    private void attemptLogin() {
        binding.emailLayout.setError(null);
        binding.passwordLayout.setError(null);

        String email = binding.emailField.getText() != null ? binding.emailField.getText().toString().trim() : "";
        String password = binding.passwordField.getText() != null ? binding.passwordField.getText().toString() : "";

        if (!InputValidator.isValidEmail(email)) {
            binding.emailLayout.setError("Enter a valid email address");
            return;
        }
        if (!InputValidator.isNotBlank(password)) {
            binding.passwordLayout.setError("Enter your password");
            return;
        }

        viewModel.login(email, password).observe(this, result -> {
            switch (result.getStatus()) {
                case LOADING:
                    setLoading(true);
                    break;
                case SUCCESS:
                    setLoading(false);
                    if (result.getData() != null) {
                        Toast.makeText(this, "Welcome back, " + result.getData().getFullName(), Toast.LENGTH_SHORT).show();
                    }
                    navigateToMain();
                    break;
                case ERROR:
                    setLoading(false);
                    Toast.makeText(this, result.getErrorMessage(), Toast.LENGTH_LONG).show();
                    break;
            }
        });
    }

    private void sendPasswordReset() {
        String email = binding.emailField.getText() != null ? binding.emailField.getText().toString().trim() : "";
        if (!InputValidator.isValidEmail(email)) {
            binding.emailLayout.setError("Enter your account email first");
            return;
        }
        binding.emailLayout.setError(null);
        viewModel.sendPasswordReset(email).observe(this, result -> {
            if (result.isLoading()) {
                setLoading(true);
            } else if (result.isSuccess()) {
                setLoading(false);
                Toast.makeText(this, "Password reset email sent to " + email, Toast.LENGTH_LONG).show();
            } else if (result.isError()) {
                setLoading(false);
                Toast.makeText(this, result.getErrorMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setLoading(boolean loading) {
        binding.loginProgress.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.loginButton.setEnabled(!loading);
    }

    private void navigateToMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
