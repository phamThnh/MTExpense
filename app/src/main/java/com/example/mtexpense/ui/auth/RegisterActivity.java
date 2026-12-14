package com.example.mtexpense.ui.auth;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.mtexpense.R;
import com.google.android.material.textfield.TextInputEditText;

public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText etUsername;
    private TextInputEditText etEmail;
    private TextInputEditText etPassword;
    private TextInputEditText etComfirmPassword;
    private Button btnRegister;
    private TextView tvLogin;
    private AuthViewModel authViewModel;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        initView();
        setupObservers();
        handleRegisterClick();
    }
    private void initView() {
        etUsername = findViewById(R.id.etUsername);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etComfirmPassword = findViewById(R.id.etConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);
        tvLogin = findViewById(R.id.tvLogin);
    }
    private void setupObservers() {
        authViewModel.getRegisterSuccess().observe(this, isRegister -> {
            if(Boolean.TRUE.equals(isRegister)) {
                Toast.makeText(this, "Đăng ký thành công", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
        //lắng nghe cho errorMessage
        authViewModel.getErrorMessage().observe(this, message -> {
            Toast.makeText(this,message,Toast.LENGTH_SHORT).show();
        });
    }
    private void handleRegisterClick() {
        //Gắn sự kiện cho nút đăng ký
        btnRegister.setOnClickListener(v -> {
            String username = etUsername.getText() != null ? etUsername.getText().toString() : "";
            String email = etEmail.getText() != null ? etEmail.getText().toString() : "";
            String password = etPassword.getText() != null ? etPassword.getText().toString() : "";
            String comfirmPassword = etComfirmPassword.getText() != null ? etComfirmPassword.getText().toString() : "";
            authViewModel.register(username,email,password,comfirmPassword);
        });
        tvLogin.setOnClickListener(v -> finish());
    }

}
