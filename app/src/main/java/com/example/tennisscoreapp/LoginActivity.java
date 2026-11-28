package com.example.tennisscoreapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tennisscoreapp.database.DatabaseHelper;
import com.example.tennisscoreapp.models.User;
import com.example.tennisscoreapp.utils.HashUtils;
import com.example.tennisscoreapp.utils.SessionManager;
import com.google.android.material.textfield.TextInputEditText;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etEmail, etPassword;
    private Button btnLogin, btnGoToRegister;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        
        // --- AUTO-FEED TEST ACCOUNT ---
        // I am injecting a default user right here so you don't have to register manually every time!
        if (!dbHelper.checkEmailExists("admin@tennis.com")) {
            User adminUser = new User(0, "Admin", "admin@tennis.com", HashUtils.hashPassword("1234"));
            dbHelper.registerUser(adminUser);
        }

        // If already logged in, go to main activity directly
        if (sessionManager.isLoggedIn()) {
            goToMainActivity();
        }

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnGoToRegister = findViewById(R.id.btnGoToRegister);

        btnLogin.setOnClickListener(v -> loginUser());

        btnGoToRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
            finish();
        });
    }

    private void loginUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, getString(R.string.error_empty_fields), Toast.LENGTH_SHORT).show();
            return;
        }

        String passwordHash = HashUtils.hashPassword(password);
        User user = dbHelper.loginUser(email, passwordHash);

        if (user != null) {
            sessionManager.createLoginSession(user.getId(), user.getFullName(), user.getEmail());
            goToMainActivity();
        } else {
            Toast.makeText(this, getString(R.string.error_login_failed), Toast.LENGTH_SHORT).show();
        }
    }

    private void goToMainActivity() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}
