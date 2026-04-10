package com.example.tfg_hija.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputLayout;

import com.example.tfg_hija.R;
import com.example.tfg_hija.utils.ValidationUtils;

public class RegisterActivity extends AppCompatActivity {

    private EditText editTextUsername, editTextEmail, editTextPassword, editTextConfirmPassword;
    private TextInputLayout usernameLayout, emailLayout, passwordLayout, confirmPasswordLayout;
    private Button btnRegister;
    private TextView tvLoginLink;

    private SharedPreferences sharedPreferences;
    private static final String PREFS_NAME = "UserSession";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_PASSWORD = "password";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_LOGGED_IN = "isLoggedIn";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        initializeViews();
        setupListeners();
        setupPasswordValidation();
        setupCustomBackPressed();
    }

    private void initializeViews() {
        editTextUsername = findViewById(R.id.edit_text_username);
        editTextEmail = findViewById(R.id.edit_text_email);
        editTextPassword = findViewById(R.id.edit_text_password);
        editTextConfirmPassword = findViewById(R.id.edit_text_confirm_password);

        usernameLayout = findViewById(R.id.username_layout);
        emailLayout = findViewById(R.id.email_layout);
        passwordLayout = findViewById(R.id.password_layout);
        confirmPasswordLayout = findViewById(R.id.confirm_password_layout);

        btnRegister = findViewById(R.id.btn_register);
        tvLoginLink = findViewById(R.id.tv_login_link);
    }

    private void setupListeners() {
        btnRegister.setOnClickListener(v -> attemptRegister());
        tvLoginLink.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
    }

    /**
     * VALIDACIÓN REACTIVA (TextWatcher)
     * No esperamos a que el usuario pulse "Registrar" para decirle que se ha equivocado.
     * Escuchamos cada tecla que pulsa y validamos en tiempo real la seguridad de la contraseña.
     */
    private void setupPasswordValidation() {
        editTextPassword.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                validatePassword(s.toString());
            }
        });

        editTextConfirmPassword.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                validatePasswordConfirmation();
            }
        });
    }

    private void attemptRegister() {
        // Limpiamos los errores visuales previos
        usernameLayout.setError(null);
        emailLayout.setError(null);
        passwordLayout.setError(null);
        confirmPasswordLayout.setError(null);

        String username = editTextUsername.getText().toString().trim();
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();
        String confirmPassword = editTextConfirmPassword.getText().toString().trim();
        boolean hasError = false;

        // Evaluamos campos requeridos delegando la lógica compleja a ValidationUtils
        if (TextUtils.isEmpty(username)) {
            usernameLayout.setError("El nombre de usuario es obligatorio");
            hasError = true;
        } else if (username.length() < 3) {
            usernameLayout.setError("Mínimo 3 caracteres");
            hasError = true;
        }

        if (TextUtils.isEmpty(email)) {
            emailLayout.setError("El email es obligatorio");
            hasError = true;
        } else if (!ValidationUtils.isValidEmail(email)) {
            emailLayout.setError("Email no válido");
            hasError = true;
        }

        String passwordError = ValidationUtils.getPasswordError(password);
        if (passwordError != null) {
            passwordLayout.setError(passwordError);
            hasError = true;
        }

        if (TextUtils.isEmpty(confirmPassword)) {
            confirmPasswordLayout.setError("Confirma tu contraseña");
            hasError = true;
        } else if (!password.equals(confirmPassword)) {
            confirmPasswordLayout.setError("Las contraseñas no coinciden");
            hasError = true;
        }

        if (hasError) return; // Rompemos el flujo si algo falla

        // 3. Si todo es correcto, registramos localmente
        if (registerUser(username, email, password)) {
            saveUserData(username, email, password);
            goToMainActivity();
        } else {
            Toast.makeText(this, "Error al registrar. Intenta con otro email.", Toast.LENGTH_SHORT).show();
        }
    }

    private void validatePassword(String password) {
        String error = ValidationUtils.getPasswordError(password);
        if (error != null) {
            passwordLayout.setError(error);
        } else {
            passwordLayout.setError(null);
            passwordLayout.setHelperText("✓ Contraseña válida");
        }
    }

    private void validatePasswordConfirmation() {
        String password = editTextPassword.getText().toString().trim();
        String confirmPassword = editTextConfirmPassword.getText().toString().trim();

        if (!TextUtils.isEmpty(confirmPassword) && !password.equals(confirmPassword)) {
            confirmPasswordLayout.setError("Las contraseñas no coinciden");
        } else {
            confirmPasswordLayout.setError(null);
            if (!TextUtils.isEmpty(confirmPassword) && password.equals(confirmPassword)) {
                confirmPasswordLayout.setHelperText("✓ Contraseñas coinciden");
            }
        }
    }

    private boolean registerUser(String username, String email, String password) {
        // Simulamos que el email no puede existir previamente
        return !sharedPreferences.getString(KEY_EMAIL, "").equals(email);
    }

    private void saveUserData(String username, String email, String password) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_USERNAME, username);
        editor.putString(KEY_EMAIL, email);
        editor.putString(KEY_PASSWORD, password);
        editor.putBoolean(KEY_LOGGED_IN, true);
        editor.apply();
    }

    private void goToMainActivity() {
        Toast.makeText(this, "¡Registro exitoso!", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(RegisterActivity.this, MainActivity.class));
        finish();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    private void setupCustomBackPressed() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finish();
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            }
        });
    }
}