package com.example.mtexpense.utils;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import com.example.mtexpense.data.model.Category;
import com.example.mtexpense.data.model.TransactionWithCategory;
import com.opencsv.CSVWriter;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormat;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class ExportUtils {

    private static final String EXPORT_FOLDER = "MTExpense";
    private static final String[] HEADERS = {"Ngày", "Danh mục", "Loại", "Số tiền", "Ghi chú"};
    private static final DateTimeFormatter DISPLAY_DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static final String MIME_CSV = "text/csv";
    private static final String MIME_XLSX =
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    @FunctionalInterface
    private interface StreamWriter {
        void write(OutputStream outputStream) throws IOException;
    }

    private ExportUtils() {
    }

    // Xuất danh sách giao dịch ra tệp .csv bằng OpenCSV
    public static String exportToCsv(Context context, List<TransactionWithCategory> list, String fileName) {
        String fullFileName = ensureExtension(fileName, ".csv");

        return saveToDownloads(context, fullFileName, MIME_CSV, outputStream -> {
            // Ghi UTF-8 BOM để Microsoft Excel hiển thị đúng dấu tiếng Việt
            outputStream.write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});

            try (CSVWriter csvWriter = new CSVWriter(
                    new OutputStreamWriter(outputStream, StandardCharsets.UTF_8))) {
                csvWriter.writeNext(HEADERS);

                if (list != null) {
                    for (TransactionWithCategory item : list) {
                        String dateStr = (item.transactionDate() != null)
                                ? item.transactionDate().format(DISPLAY_DATE_FORMAT)
                                : "";
                        String categoryName = (item.categoryName() != null && !item.categoryName().trim().isEmpty())
                                ? item.categoryName()
                                : "Khác";
                        String typeStr = formatType(item.categoryType());
                        String amountStr = formatPlainNumber(item.amount());
                        String noteStr = (item.note() != null) ? item.note() : "";

                        csvWriter.writeNext(new String[]{
                                dateStr, categoryName, typeStr, amountStr, noteStr
                        });
                    }
                }
                csvWriter.flush();
            }
        });
    }

    // Xuất danh sách giao dịch ra tệp .xlsx bằng Apache POI
    public static String exportToExcel(Context context, List<TransactionWithCategory> list, String fileName) {
        String fullFileName = ensureExtension(fileName, ".xlsx");

        return saveToDownloads(context, fullFileName, MIME_XLSX, outputStream -> {
            try (Workbook workbook = new XSSFWorkbook()) {
                Sheet sheet = workbook.createSheet("Giao dịch");

                // Kiểu chữ cho dòng tiêu đề
                Font headerFont = workbook.createFont();
                headerFont.setBold(true);
                CellStyle headerStyle = workbook.createCellStyle();
                headerStyle.setFont(headerFont);
                headerStyle.setAlignment(HorizontalAlignment.CENTER);
                headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
                headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

                // Định dạng số có dấu phân cách hàng nghìn để Excel tính tổng trực tiếp
                DataFormat dataFormat = workbook.createDataFormat();
                CellStyle amountStyle = workbook.createCellStyle();
                amountStyle.setDataFormat(dataFormat.getFormat("#,##0"));

                // Dòng tiêu đề
                Row headerRow = sheet.createRow(0);
                for (int i = 0; i < HEADERS.length; i++) {
                    Cell cell = headerRow.createCell(i);
                    cell.setCellValue(HEADERS[i]);
                    cell.setCellStyle(headerStyle);
                }

                // Dòng dữ liệu
                int rowIndex = 1;
                if (list != null) {
                    for (TransactionWithCategory item : list) {
                        Row row = sheet.createRow(rowIndex++);

                        String dateStr = (item.transactionDate() != null)
                                ? item.transactionDate().format(DISPLAY_DATE_FORMAT)
                                : "";
                        String categoryName = (item.categoryName() != null && !item.categoryName().trim().isEmpty())
                                ? item.categoryName()
                                : "Khác";
                        String typeStr = formatType(item.categoryType());
                        String noteStr = (item.note() != null) ? item.note() : "";

                        row.createCell(0).setCellValue(dateStr);
                        row.createCell(1).setCellValue(categoryName);
                        row.createCell(2).setCellValue(typeStr);

                        Cell amountCell = row.createCell(3);
                        amountCell.setCellValue(item.amount());
                        amountCell.setCellStyle(amountStyle);

                        row.createCell(4).setCellValue(noteStr);
                    }
                }

                // Đặt độ rộng cột thủ công (không dùng autoSizeColumn vì java.awt gây crash trên Android)
                sheet.setColumnWidth(0, 14 * 256); // Ngày
                sheet.setColumnWidth(1, 22 * 256); // Danh mục
                sheet.setColumnWidth(2, 10 * 256); // Loại
                sheet.setColumnWidth(3, 18 * 256); // Số tiền
                sheet.setColumnWidth(4, 32 * 256); // Ghi chú

                workbook.write(outputStream);
            }
        });
    }

    // Lưu tệp vào Downloads/MTExpense (Android 10+ dùng MediaStore, Android 9 trở xuống ghi trực tiếp)
    private static String saveToDownloads(Context context, String fullFileName,
                                          String mimeType, StreamWriter writer) {
        if (context == null) {
            return null;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContentResolver resolver = context.getContentResolver();
            ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.DISPLAY_NAME, fullFileName);
            values.put(MediaStore.MediaColumns.MIME_TYPE, mimeType);
            values.put(MediaStore.MediaColumns.RELATIVE_PATH,
                    Environment.DIRECTORY_DOWNLOADS + "/" + EXPORT_FOLDER);
            values.put(MediaStore.MediaColumns.IS_PENDING, 1);

            Uri fileUri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
            if (fileUri == null) {
                return null;
            }

            try (OutputStream outputStream = resolver.openOutputStream(fileUri)) {
                if (outputStream == null) {
                    resolver.delete(fileUri, null, null);
                    return null;
                }
                writer.write(outputStream);

                values.clear();
                values.put(MediaStore.MediaColumns.IS_PENDING, 0);
                resolver.update(fileUri, values, null, null);

                return Environment.DIRECTORY_DOWNLOADS + "/" + EXPORT_FOLDER + "/" + fullFileName;
            } catch (Exception e) {
                resolver.delete(fileUri, null, null);
                e.printStackTrace();
                return null;
            }
        } else {
            try {
                File downloadsDir = Environment.getExternalStoragePublicDirectory(
                        Environment.DIRECTORY_DOWNLOADS);
                File exportDir = new File(downloadsDir, EXPORT_FOLDER);

                // Nếu không tạo được thư mục Downloads chung thì lưu dự phòng vào thư mục riêng của app
                if (!exportDir.exists() && !exportDir.mkdirs()) {
                    exportDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
                }
                if (exportDir == null) {
                    return null;
                }

                File outFile = new File(exportDir, fullFileName);
                try (OutputStream outputStream = new FileOutputStream(outFile)) {
                    writer.write(outputStream);
                }
                return outFile.getAbsolutePath();
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }
    }

    private static String ensureExtension(String fileName, String ext) {
        String cleanName = (fileName != null && !fileName.trim().isEmpty())
                ? fileName.trim().replaceAll("[\\\\/:*?\"<>|]", "_")
                : "MTExpense_Report_" + System.currentTimeMillis();
        return cleanName.toLowerCase(Locale.ROOT).endsWith(ext) ? cleanName : cleanName + ext;
    }

    private static String formatType(Category.Type type) {
        if (type == Category.Type.INCOME) {
            return "Thu";
        } else if (type == Category.Type.EXPENSE) {
            return "Chi";
        }
        return "";
    }

    private static String formatPlainNumber(double amount) {
        return BigDecimal.valueOf(amount).stripTrailingZeros().toPlainString();
    }
}