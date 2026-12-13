package com.example.mtexpense.utils;

/// Định dạng và chuyển đổi tiền tệ
public class CurrencyUtils {
    //Định dạng số tiền sang chuỗi có dấu phân cách hàng nghìn và hậu tố VNĐ (hoặc ₫).
    public static String formatVND(double amount) {
        if(amount < 0 ) throw new RuntimeException("Số tiền không hợp lệ");
        StringBuilder sb = new StringBuilder();

        String stringAmount = String.valueOf(Math.round(amount));
        int countChar = 0;
        for(int i = stringAmount.length() - 1; i>=0; i--) {
            if(countChar != 3) {
                ++countChar;
            }
            else {
                countChar = 1;
                sb.append(",");
            }
            sb.append(stringAmount.charAt(i));
        }
        return sb.reverse().append(" VNĐ").toString();
    }
    //Loại bỏ ký tự định dạng để chuyển chuỗi người dùng nhập về kiểu double.

}
