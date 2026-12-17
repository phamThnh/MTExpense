package com.example.mtexpense.utils;

//Kiểm tra dữ liệu đầu vào
public class ValidationUtils {
   //Kiểm tra định dạng email hợp lệ.
   public static boolean isValidEmail(String email) {
       if (email == null) return false;
       return android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches();
   }
    //Kiểm tra độ dài mật khẩu (tối thiểu 6 ký tự).
    public static boolean isValidPassword(String password) {
        if(password == null || password.trim().isEmpty()) return false;
        return password.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&.#^()_\\-+=])[A-Za-z\\d@$!%*?&.#^()_\\-+=]{8,}$");
    }
    //Kiểm tra số tiền nhập vào có lớn hơn 0 và đúng định dạng số hay không.
    public static boolean isValidAmount(String amountStr) {
        if(amountStr == null || amountStr.trim().isEmpty()) return false;
        return Double.parseDouble(amountStr.trim()) > 0 ? true: false;
    }
}
