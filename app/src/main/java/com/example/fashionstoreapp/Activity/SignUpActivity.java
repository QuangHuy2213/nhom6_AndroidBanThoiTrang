package com.example.fashionstoreapp.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.fashionstoreapp.Database.DatabaseHelper;
import com.example.fashionstoreapp.Model.User;
import com.example.fashionstoreapp.R;

public class SignUpActivity extends AppCompatActivity {
    EditText etUserName, etPassword, etEmail, etRePassword, etFullName;
    Button btnSignUp;

    TextView tvLogin;

    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        databaseHelper = new DatabaseHelper(this);
        AnhXa();
        btnSignUpClick();
        tvLoginClick();
    }

    private void tvLoginClick() {
        tvLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(SignUpActivity.this, LoginActivity.class));
            }
        });
    }

    private void btnSignUpClick() {
        btnSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (TextUtils.isEmpty(etUserName.getText().toString())){
                    etUserName.setError("Please enter your username");
                    etUserName.requestFocus();
                    return;
                }

                if (TextUtils.isEmpty(etFullName.getText().toString())){
                    etFullName.setError("Please enter your full name");
                    etFullName.requestFocus();
                    return;
                }

                if (TextUtils.isEmpty(etEmail.getText().toString())){
                    etEmail.setError("Please enter your email");
                    etEmail.requestFocus();
                    return;
                }

                if (TextUtils.isEmpty(etPassword.getText().toString())){
                    etPassword.setError("Please enter your username");
                    etPassword.requestFocus();
                    return;
                }

                if (TextUtils.isEmpty(etRePassword.getText().toString())){
                    etRePassword.setError("Please enter your password");
                    etRePassword.requestFocus();
                    return;
                }

                String username = etUserName.getText().toString().trim();
                String fullname = etFullName.getText().toString().trim();
                String email = etEmail.getText().toString().trim();
                String password = etPassword.getText().toString();
                String repassword = etRePassword.getText().toString();

                // Check if username already exists
                if (databaseHelper.checkUsernameExists(username)) {
                    etUserName.setError("Tài khoản này đã được đăng ký");
                    etUserName.requestFocus();
                    return;
                }

                // Check if email already exists
                if (databaseHelper.checkEmailExists(email)) {
                    etEmail.setError("Email này đã được đăng ký");
                    etEmail.requestFocus();
                    return;
                }

                if (!password.equals(repassword)){
                    etRePassword.setError("Password and RePassword not match");
                    etRePassword.requestFocus();
                    return;
                }
                else {
                    User user = databaseHelper.createUser(username, fullname, email, password);
                    if (user != null) {
                        startActivity(new Intent(SignUpActivity.this, LoginActivity.class));
                    }
                }
            }
        });
    }

    private void AnhXa() {
        etUserName = findViewById(R.id.etUserName);
        etFullName = findViewById(R.id.etFullName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etRePassword = findViewById(R.id.etRePassword);
        btnSignUp = findViewById(R.id.btnSignUp);
        tvLogin = findViewById(R.id.tvLogin1);
    }
}
