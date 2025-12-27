package com.example.fashionstoreapp.Activity;

import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.example.fashionstoreapp.Database.DatabaseHelper;
import com.example.fashionstoreapp.R;
import com.fraggjkee.smsconfirmationview.SmsConfirmationView;

public class ForgotPasswordActivity extends AppCompatActivity {

    EditText etUserName, etNewPass, etReNewPass;
    Button btnSubmit, btnSubmitPassword;
    ConstraintLayout clForgotPassword, clVerification, clSetNewPassword;
    SmsConfirmationView smsConfirmationView;
    TextView tvLogin1, tvLogin2, tvLogin3,
            tvUserNameNotCorrect, tvCodeNotCorrect, tvPasswordNotMatch;
    ImageView ivBack;

    private DatabaseHelper databaseHelper;

    private static final String TEMP_OTP = "123456";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        databaseHelper = new DatabaseHelper(this);
        AnhXa();
        btnSubmitClick();
        tvLoginClick();
    }

    private void tvLoginClick() {
        tvLogin1.setOnClickListener(v ->
                startActivity(new Intent(this, LoginActivity.class)));
        tvLogin2.setOnClickListener(v ->
                startActivity(new Intent(this, LoginActivity.class)));
        tvLogin3.setOnClickListener(v ->
                startActivity(new Intent(this, LoginActivity.class)));
    }

    private void btnSubmitClick() {

        btnSubmit.setOnClickListener(view -> {
            String userName = etUserName.getText().toString().trim();

            if (userName.isEmpty()) {
                Toast.makeText(this, "Please enter your username!", Toast.LENGTH_SHORT).show();
                etUserName.requestFocus();
                return;
            }

            ProgressDialog dialog = new ProgressDialog(this);
            dialog.setMessage("Checking...");
            dialog.setCancelable(false);
            dialog.show();

            if (databaseHelper.getUserById(userName) != null) {
                dialog.dismiss();

                clForgotPassword.setVisibility(View.GONE);
                clVerification.setVisibility(View.VISIBLE);


                Toast.makeText(this, "OTP demo: 123456", Toast.LENGTH_LONG).show();


                smsConfirmationView.setOnChangeListener((code, isComplete) -> {
                    if (isComplete) {
                        if (code.equals(TEMP_OTP)) {
                            clVerification.setVisibility(View.GONE);
                            clSetNewPassword.setVisibility(View.VISIBLE);
                        } else {
                            tvCodeNotCorrect.setVisibility(View.VISIBLE);
                            Toast.makeText(this, "OTP is incorrect!", Toast.LENGTH_SHORT).show();
                        }
                    }
                });

                ivBack.setOnClickListener(v -> {
                    tvUserNameNotCorrect.setVisibility(View.GONE);
                    etUserName.setText("");
                    clVerification.setVisibility(View.GONE);
                    clForgotPassword.setVisibility(View.VISIBLE);
                });

            } else {
                dialog.dismiss();
                tvUserNameNotCorrect.setVisibility(View.VISIBLE);
                Toast.makeText(this, "Username does not exist!", Toast.LENGTH_SHORT).show();
            }
        });

        btnSubmitPassword.setOnClickListener(v -> {
            String newPass = etNewPass.getText().toString();
            String reNewPass = etReNewPass.getText().toString();
            String userName = etUserName.getText().toString();

            if (newPass.isEmpty() || reNewPass.isEmpty()) {
                Toast.makeText(this, "Please enter password!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!newPass.equals(reNewPass)) {
                tvPasswordNotMatch.setVisibility(View.VISIBLE);
                Toast.makeText(this, "Password does not match!", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean success = databaseHelper.changePassword(userName, newPass);
            if (success) {
                showSuccessDialog();
            }
        });
    }

    private void showSuccessDialog() {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_forgot_password_success);
        dialog.getWindow().setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.getWindow().getAttributes().windowAnimations = R.style.animation;
        dialog.getWindow().setGravity(Gravity.BOTTOM);
        dialog.setCancelable(false);
        dialog.show();

        Button btnLogin = dialog.findViewById(R.id.btnChangePassword);
        btnLogin.setOnClickListener(v ->
                startActivity(new Intent(this, LoginActivity.class)));
    }

    private void AnhXa() {
        etUserName = findViewById(R.id.etUserName);
        etNewPass = findViewById(R.id.etNewPass);
        etReNewPass = findViewById(R.id.etReNewPass);

        btnSubmit = findViewById(R.id.btnSubmit);
        btnSubmitPassword = findViewById(R.id.btnSubmitPassword);

        clForgotPassword = findViewById(R.id.clForgotPassword);
        clVerification = findViewById(R.id.clVerification);
        clSetNewPassword = findViewById(R.id.clSetNewPassword);

        smsConfirmationView = findViewById(R.id.smsCodeView);

        tvLogin1 = findViewById(R.id.tvLogin1);
        tvLogin2 = findViewById(R.id.tvLogin2);
        tvLogin3 = findViewById(R.id.tvLogin3);

        tvUserNameNotCorrect = findViewById(R.id.tvUserNameNotCorrect);
        tvCodeNotCorrect = findViewById(R.id.tvCodeNotCorrect);
        tvPasswordNotMatch = findViewById(R.id.tvPasswordNotMatch);

        ivBack = findViewById(R.id.ivBack);
    }
}
