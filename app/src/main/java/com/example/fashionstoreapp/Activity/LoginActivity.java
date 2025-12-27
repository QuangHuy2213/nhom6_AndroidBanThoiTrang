package com.example.fashionstoreapp.Activity;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

import androidx.appcompat.app.AppCompatActivity;

import com.example.fashionstoreapp.Database.DatabaseHelper;
import com.example.fashionstoreapp.Model.Address;
import com.example.fashionstoreapp.Model.User;
import com.example.fashionstoreapp.R;
import com.example.fashionstoreapp.Somethings.ObjectSharedPreferences;

public class LoginActivity extends AppCompatActivity {

    EditText etPassword, etUserName;
    Button btnLogin;
    TextView tvRegister, tvForgotPassword;
    User user = new User();
    ProgressBar progressBar;

    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        databaseHelper = new DatabaseHelper(this);
        anhXa();
        btnLoginClick();
        tvRegisterClick();
        tvForgotPasswordClick();
    }

    private void tvForgotPasswordClick() {
        tvForgotPassword.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, ForgotPasswordActivity.class));
        });

    }

    private void tvRegisterClick() {
        tvRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(LoginActivity.this, SignUpActivity.class));
            }
        });
    }

    private void btnLoginClick() {
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Login();
            }
        });
    }

    private void Login() {
        etPassword = findViewById(R.id.etPassword);
        etUserName = findViewById(R.id.etUserName);
        if (TextUtils.isEmpty(etUserName.getText().toString())){
            etUserName.setError("Please enter your username");
            etUserName.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(etPassword.getText().toString())){
            etPassword.setError("Please enter your password");
            etPassword.requestFocus();
            return;
        }
        String username = etUserName.getText().toString();
        String password = etPassword.getText().toString();

        // Debug: Check if admin user exists
        boolean adminExists = databaseHelper.checkAdminUserExists();
        Log.d("LoginDebug", "Admin user exists: " + adminExists);
        
        // Debug: Get all usernames
        List<String> allUsers = databaseHelper.getAllUsernames();
        Log.d("LoginDebug", "All users: " + allUsers.toString());

        User localUser = databaseHelper.loginWithUsernamePassword(username, password);
        if (localUser != null){
            Log.d("LoginDebug", "Login successful for user: " + localUser.getUser_Name() + ", role: " + localUser.getRole());
            Toast.makeText(LoginActivity.this,"Login Successfully", Toast.LENGTH_LONG).show();
            ObjectSharedPreferences.saveObjectToSharedPreference(LoginActivity.this, "User", "MODE_PRIVATE", localUser);
            if(localUser.getAddress()!=null && localUser.getPhone_Number()!=null){
                Address address = new Address(localUser.getUser_Name(), localUser.getPhone_Number(), localUser.getAddress());
                ObjectSharedPreferences.saveObjectToSharedPreference(LoginActivity.this, "address", "MODE_PRIVATE", address);
            }

            Class<?> next = ("admin".equalsIgnoreCase(localUser.getRole())) ? AdminActivity.class : MainActivity.class;
            Intent intent= new Intent(LoginActivity.this, next);
            intent.putExtra("object", localUser);
            startActivity(intent);
            finish();
        }
        else{
            Log.d("LoginDebug", "Login failed for username: " + username);
            Toast.makeText(LoginActivity.this,"Incorrect UserName or Password", Toast.LENGTH_LONG).show();
        }
    }

    private void anhXa() {
        btnLogin = findViewById(R.id.btnSignUp);
        tvRegister = findViewById(R.id.tvRegister);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        progressBar = findViewById(R.id.progressBar);
    }
}
