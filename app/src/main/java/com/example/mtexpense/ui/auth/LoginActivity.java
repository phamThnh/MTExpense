package com.example.mtexpense.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.mtexpense.ui.main.MainActivity;
import com.example.mtexpense.R;
import com.google.android.material.textfield.TextInputEditText;

public class LoginActivity extends AppCompatActivity {
    private TextInputEditText etEmail;
    private TextInputEditText etPassword;
    private Button btnLogin;
    private TextView tvRegister;
    private AuthViewModel authViewModel;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        initViews();
        setupObservers();
        handleLoginClick();
    }

    //Ánh xạ các thành phần giao diện.
    private void initViews() {
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);
    }
    //Lắng nghe LiveData từ AuthViewModel để chuyển sang MainActivity
    // hoặc hiện thông báo lỗi.
    private void setupObservers() {
        //lắng nghe trạng thái đăng nhập thành công
        authViewModel.getLoginSuccess().observe(this,isSuccess -> {
            if(Boolean.TRUE.equals(isSuccess)) {
                Toast.makeText(this,"Đăng nập thành công", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(this, MainActivity.class);
                startActivity(intent);
                finish();
            }
        });
        //lắng nghe trạng thái Lỗi
        authViewModel.getErrorMessage().observe(this, errorMessage -> {
            Toast.makeText(this,errorMessage,Toast.LENGTH_SHORT).show();
        });
    }
    //Lấy dữ liệu từ EditText và gọi authViewModel.login().
    private void handleLoginClick() {
        //bắt sự kiện bấm nút đăng nhập
        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText() != null ? etEmail.getText().toString() : "";
            String password = etPassword.getText() != null ? etPassword.getText().toString() : "";
            authViewModel.login(email,password);
        });

        //Bắt sự kiện bấm vào chữ đăng ký
        tvRegister.setOnClickListener(v -> {
            //chuyển sang màn hình đăng ký
            Intent intent = new Intent(this, RegisterActivity.class);
            startActivity(intent);
        });
    }

}
