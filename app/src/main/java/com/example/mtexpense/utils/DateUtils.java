package com.example.mtexpense.utils;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;

/// Định dạng và tính toán ngày/tuần/tháng
public class DateUtils {
    private static final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
    private static final DateTimeFormatter monthYear = DateTimeFormatter.ofPattern("yyyy-MM");
     //Chuyển chuỗi ngày từ DB (yyyy-MM-dd) sang định dạng hiển thị (dd/MM/yyyy).
    public static String formatDateForDisplay(String dbDate) {
        if(dbDate == null || dbDate.trim().isEmpty()) throw new RuntimeException("Ngày rỗng");
        String[] part = dbDate.split("-");
        if(part.length != 3) throw new RuntimeException("Định dạng ngày không hợp lệ");
        StringBuilder sb = new StringBuilder();
        return sb.append(part[2]).append("/").append(part[1]).append("/").append(part[0]).toString();
    }
    //Chuyển chuỗi ngày từ DB (yyyy-MM-dd) ngược lại thành LocalDate
    public static LocalDate parseDateFromDb(String dbDate) {
        if(dbDate == null || dbDate.trim().isEmpty()) throw new RuntimeException("Ngày không hợp lệ");
        return LocalDate.parse(dbDate, dateFormatter);
    }

    //Chuyển đối tượng LocalDate sang chuỗi chuẩn DB (yyyy-MM-dd).
    public static String formatDateForDb(LocalDate date) {
        if(date == null) throw new RuntimeException("Ngày không hợp lệ");

        return date.format(dateFormatter);
    }

    public static String formatDateTimeForDB(LocalDateTime date) {
        if(date == null) throw new RuntimeException("Ngày không hợp lệ");
        return date.format(dateTimeFormatter);
    }
    //Lấy ngày hiện tại theo chuẩn yyyy-MM-dd.
    public static String getCurrentDateForDb() {
        return LocalDate.now().format(dateFormatter);
    }
    //Lấy tháng và năm hiện tại (yyyy-MM) để truy vấn ngân sách.
    public static String getCurrentMonthYear() {
        return LocalDate.now().format(monthYear);
    }

    //Trả về mảng 2 chuỗi ngày (ngày đầu tuần và ngày cuối tuần) để phục vụ thống kê tuần.
    public static LocalDate[] getStartAndEndOfWeek(LocalDate date) {
        if(date == null) throw new RuntimeException("Ngày không hợp lệ");
        LocalDate start = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate end = date.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
        return new LocalDate[] {start, end};
    }

    //Trả về ngày đầu tháng và cuối tháng để phục vụ thống kê tháng.
    public static LocalDate[] getStartAndEndOfMonth(int month, int year) {
        LocalDate start = LocalDate.of(year,month,1);
        LocalDate end = LocalDate.of(year,month,maxOfMonth(month,year));
        return new LocalDate[] {start,end};
    }

    //hàm kiểm tra năm nhuận
    private static boolean isNamNhuan(int year) {
        if(year % 4 == 0 && year % 100 != 0) return true;
        if(year % 400 == 0) return true;
        return false;
    }
    //hàm trả về ngày tối đa của tháng
    private static int maxOfMonth(int month, int year) {
        return switch(month) {
            case 1,3,5,7,8,10,12 -> 31;
            case 4,6,9,11 -> 30;
            case 2 -> isNamNhuan(year) ? 29 : 28;
            default -> throw new RuntimeException("Tháng không hợp lệ");
        };
    }
}
