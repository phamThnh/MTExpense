package com.example.mtexpense.ui.auth;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.mtexpense.data.model.User;
import com.example.mtexpense.data.repository.UserRepository;
import com.example.mtexpense.utils.SessionManager;
import com.example.mtexpense.utils.ValidationUtils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AuthViewModel extends AndroidViewModel {
    private final MutableLiveData<Boolean> loginSuccess = new MutableLiveData<>();
    private final MutableLiveData<Boolean> registerSuccess = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    private final UserRepository userRepository;
    private final SessionManager sessionManager;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public AuthViewModel(@NonNull Application application) {
        super(application);
        this.userRepository = new UserRepository(application);
        this.sessionManager = new SessionManager(application);
    }

    public LiveData<Boolean> getLoginSuccess() {
        return loginSuccess;
    }

    public LiveData<Boolean> getRegisterSuccess() {
        return registerSuccess;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public void login(String email, String password) {
        String cleanEmail = (email != null) ? email.trim() : "";

        if (!ValidationUtils.isValidEmail(cleanEmail)) {
            errorMessage.setValue("Email không hợp lệ");
            return;
        }
        if (!ValidationUtils.isValidPassword(password)) {
            errorMessage.setValue("Mật khẩu không hợp lệ");
            return;
        }

        // băm mật khẩu
        String passwordHash = hashPassword(password);
        executor.execute(() -> {
            User user = userRepository.loginUser(cleanEmail, passwordHash);
            if (user != null) {
                // lưu phiên đăng nhập
                sessionManager.saveUserSession(user.getUserId(), user.getUsername());
                // cập nhật biến loginSuccess
                loginSuccess.postValue(true);
            } else {
                // dùng postValue() vì đang ở luồng nền
                errorMessage.postValue("Email hoặc mật khẩu không chính xác");
            }
        });
    }

    public void register(String username, String email, String password, String confirmPassword) {
        String cleanUsername = (username != null) ? username.trim() : "";
        String cleanEmail = (email != null) ? email.trim() : "";

        // kiểm tra dữ liệu đầu vào
        if (cleanUsername.isEmpty()) {
            errorMessage.setValue("Username không hợp lệ");
            return;
        }
        if (!ValidationUtils.isValidEmail(cleanEmail)) {
            errorMessage.setValue("Email sai: [" + cleanEmail + "] (len=" + cleanEmail.length() + ")");
            return;
        }
        if (!ValidationUtils.isValidPassword(password)) {
            errorMessage.setValue("Mật khẩu phải ít nhất 8 kí tự, ít nhất 1 kí tự thường, ít nhất 1 kí tự hoa, ít nhất 1 kí tự đặc biệt, ít nhất 1 kí tự số");
            return;
        }
        if (!password.equals(confirmPassword)) {
            errorMessage.setValue("Mật khẩu xác nhận không chính xác");
            return;
        }

        String passwordHash = hashPassword(password);
        executor.execute(() -> {
            if (userRepository.isEmailExists(cleanEmail)) {
                errorMessage.postValue("Email đã tồn tại");
                return;
            }
            User user = new User();
            user.setUsername(cleanUsername);
            user.setEmail(cleanEmail);
            user.setPasswordHash(passwordHash);
            // Bổ sung user.setCreatedAt(LocalDateTime.now()) đúng kiểu dữ liệu khai báo trong User.java nếu có
            userRepository.registerUser(user);
            // cập nhật registerSuccess
            registerSuccess.postValue(true);
        });
    }

    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedHash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : encodedHash) {
                hexString.append(String.format("%02x", b));
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Không hỗ trợ thuật toán SHA-256", e);
        }
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executor.shutdown();
    }
}