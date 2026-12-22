package com.wattwise;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.wattwise.data.SettingsRepository;
import com.wattwise.data.UserRepository;
import com.wattwise.exception.AuthException;
import com.wattwise.model.User;
import com.wattwise.util.Constants;

/**
 * Login screen matching Option 03 design.
 * Validates credentials and manages Remember Me session.
 */
public class LoginActivity extends AppCompatActivity {

    private EditText etEmail;
    private EditText etPassword;
    private CheckBox cbRememberMe;
    private Button btnLogin;
    private TextView tvForgot;
    private TextView tvCreateAccount;
    private ImageView ivTogglePassword;

    private UserRepository userRepository;
    private SettingsRepository settingsRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        userRepository = new UserRepository(this);
        settingsRepository = new SettingsRepository(this);

        etEmail = findViewById(R.id.etLoginEmail);
        etPassword = findViewById(R.id.etLoginPassword);
        cbRememberMe = findViewById(R.id.cbRememberMe);
        btnLogin = findViewById(R.id.btnLogin);
        tvForgot = findViewById(R.id.tvForgotPassword);
        tvCreateAccount = findViewById(R.id.tvCreateAccount);
        ivTogglePassword = findViewById(R.id.ivTogglePassword);

        ivTogglePassword.setOnClickListener(v -> togglePasswordVisibility());
        btnLogin.setOnClickListener(v -> attemptLogin());
        tvCreateAccount.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));
        tvForgot.setOnClickListener(v -> showForgotPasswordDialog());

        SharedPreferences prefs = getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE);
        String savedEmail = prefs.getString("last_email", "");
        if (!savedEmail.isEmpty()) {
            etEmail.setText(savedEmail);
            cbRememberMe.setChecked(true);
        }
    }

    private void togglePasswordVisibility() {
        if (etPassword.getInputType() == (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD)) {
            etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
        } else {
            etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        }
        etPassword.setSelection(etPassword.getText().length());
    }

    private void attemptLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter email and password.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            User user = userRepository.login(email, password);

            SharedPreferences prefs = getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();
            editor.putLong(Constants.KEY_USER_ID, user.getId());
            editor.putBoolean(Constants.KEY_LOGGED_IN, true);
            if (cbRememberMe.isChecked()) {
                editor.putBoolean(Constants.KEY_REMEMBER_ME, true);
                editor.putString("last_email", email);
            } else {
                editor.putBoolean(Constants.KEY_REMEMBER_ME, false);
                editor.remove("last_email");
            }
            editor.apply();

            if (!settingsRepository.hasProfile(user.getId())) {
                settingsRepository.saveDefaultSlabsForUser(user.getId());
                settingsRepository.saveDefaultChargeConfig(user.getId());
            }

            startActivity(new Intent(LoginActivity.this, MainActivity.class));
            finish();
        } catch (AuthException e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void showForgotPasswordDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Reset password");

        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        int padding = (int) (16 * getResources().getDisplayMetrics().density);
        layout.setPadding(padding, padding, padding, padding);

        EditText etResetEmail = new EditText(this);
        etResetEmail.setHint("Registered email");
        layout.addView(etResetEmail);

        EditText etNewPassword = new EditText(this);
        etNewPassword.setHint("New password (at least 8 characters)");
        etNewPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        layout.addView(etNewPassword);

        builder.setView(layout);
        builder.setPositiveButton("Reset", null);
        builder.setNegativeButton("Cancel", null);

        AlertDialog dialog = builder.create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String resetEmail = etResetEmail.getText().toString().trim();
            String newPassword = etNewPassword.getText().toString();

            if (resetEmail.isEmpty()) {
                Toast.makeText(this, "Enter your registered email.", Toast.LENGTH_SHORT).show();
                return;
            }
            if (newPassword.length() < 8) {
                Toast.makeText(this, "Password must be at least 8 characters.", Toast.LENGTH_SHORT).show();
                return;
            }
            boolean reset = userRepository.resetPassword(resetEmail, newPassword);
            if (reset) {
                Toast.makeText(this, "Password updated. You can log in now.", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            } else {
                Toast.makeText(this, "No account found for this email.", Toast.LENGTH_SHORT).show();
            }
        }));
        dialog.show();
    }
}