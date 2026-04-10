package com.example.tfg_hija.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowInsetsController;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.tfg_hija.R;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // UX/UI: Ajuste de contraste para la barra de estado superior
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            getWindow().getInsetsController().setSystemBarsAppearance(
                    WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS,
                    WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS);
        } else {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        }

        // Si ya hay una sesión activa, saltamos directamente a MainActivity
        checkSession();

        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);

        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (validateLogin(email, password)) {
                saveSession(email);
                goToMain();
            } else {
                Toast.makeText(this, "Credenciales incorrectas", Toast.LENGTH_SHORT).show();
            }
        });

        findViewById(R.id.tv_register_link).setOnClickListener(v -> {
            Toast.makeText(this, "Contacta con jefatura para obtener acceso", Toast.LENGTH_LONG).show();
        });
    }

    /**
     * PATRÓN DE DISEÑO: Mocking
     * Al ser una prueba de concepto para el TFG, no disponemos
     * de un Backend con JWT (JSON Web Tokens) ni base de datos externa. Se realiza un
     * "Mock" (simulación) de los credenciales de acceso para evaluar la lógica de la app.
     */
    private boolean validateLogin(String email, String password) {
        if (email.equals("admin@gmail.com") && password.equals("12345678")) return true;
        if (email.equals("alumno@gmail.com") && password.equals("12345678")) return true;
        return false;
    }

    /**
     * ALMACENAMIENTO LIGERO (SharedPreferences)
     * Guarda pares "Clave-Valor" en un archivo XML privado de la app.
     * Ideal para guardar estados simples como "¿Está logueado?" sin usar base de datos.
     */
    private void saveSession(String email) {
        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        editor.putBoolean("isLoggedIn", true);
        editor.putString("email", email);

        if (email.contains("admin")) {
            editor.putString("username", "Profesor Admin");
            editor.putString("role", "teacher");
        } else {
            editor.putString("username", "Alumno Curioso");
            editor.putString("role", "student");
        }

        editor.apply(); // apply() es asíncrono y más seguro/rápido que commit()
    }

    private void checkSession() {
        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        if (prefs.getBoolean("isLoggedIn", false)) {
            goToMain();
        }
    }

    private void goToMain() {
        startActivity(new Intent(LoginActivity.this, MainActivity.class));
        finish(); // Destruye LoginActivity para que no se pueda volver atrás con el botón físico
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }
}