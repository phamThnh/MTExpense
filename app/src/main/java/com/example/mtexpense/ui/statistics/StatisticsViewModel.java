package com.example.mtexpense.ui.statistics;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.mtexpense.data.model.Category;
import com.example.mtexpense.data.model.TransactionWithCategory;
import com.example.mtexpense.data.repository.TransactionRepository;
import com.example.mtexpense.utils.DateUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import android.content.Context;
import com.example.mtexpense.utils.ExportUtils;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class StatisticsViewModel extends AndroidViewModel {

    private final MutableLiveData<Double> periodIncome = new MutableLiveData<>(0.0);
    private final MutableLiveData<Double> periodExpense = new MutableLiveData<>(0.0);
    private final MutableLiveData<Map<String, Double>> expenseByCategory =
            new MutableLiveData<>(new LinkedHashMap<>());

    private final TransactionRepository transactionRepository;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    // Quy ước: null = chưa có thao tác mới, "" = xuất thất bại, chuỗi khác rỗng = đường dẫn tệp
    private final MutableLiveData<String> exportResult = new MutableLiveData<>(null);

    public LiveData<String> getExportResult() {
        return exportResult;
    }

    public void clearExportResult() {
        exportResult.setValue(null);
    }



    public StatisticsViewModel(@NonNull Application application) {
        super(application);
        this.transactionRepository = new TransactionRepository(application);
    }

    public LiveData<Double> getPeriodIncome() {
        return periodIncome;
    }

    public LiveData<Double> getPeriodExpense() {
        return periodExpense;
    }

    public LiveData<Map<String, Double>> getExpenseByCategory() {
        return expenseByCategory;
    }

    // Lấy dữ liệu giao dịch trong tuần theo referenceDate và nhóm tổng chi theo danh mục
    public void loadWeeklyStatistics(int userId, LocalDate referenceDate) {
        LocalDate targetDate = (referenceDate != null) ? referenceDate : LocalDate.now();
        LocalDate[] range = DateUtils.getStartAndEndOfWeek(targetDate);
        if (range == null || range.length < 2) {
            return;
        }
        loadStatisticsByRange(userId, range[0], range[1]);
    }

    // Lấy dữ liệu giao dịch trong tháng và nhóm tổng chi theo danh mục
    public void loadMonthlyStatistics(int userId, int month, int year) {
        LocalDate[] range = DateUtils.getStartAndEndOfMonth(month, year);
        if (range == null || range.length < 2) {
            return;
        }
        loadStatisticsByRange(userId, range[0], range[1]);
    }

    private void loadStatisticsByRange(int userId, LocalDate startDate, LocalDate endDate) {
        executor.execute(() -> {
            List<TransactionWithCategory> list =
                    transactionRepository.getTransactionsByDateRange(userId, startDate, endDate);
            if (list == null) {
                list = new ArrayList<>();
            }

            double income = 0.0;
            double expense = 0.0;
            for (TransactionWithCategory item : list) {
                if (item.categoryType() == Category.Type.INCOME) {
                    income += item.amount();
                } else if (item.categoryType() == Category.Type.EXPENSE) {
                    expense += item.amount();
                }
            }

            Map<String, Double> groupedExpense = groupTransactionsByCategory(list);

            periodIncome.postValue(income);
            periodExpense.postValue(expense);
            expenseByCategory.postValue(groupedExpense);
        });
    }

    // Nhóm tổng chi tiêu theo từng tên danh mục để vẽ biểu đồ
    private Map<String, Double> groupTransactionsByCategory(List<TransactionWithCategory> list) {
        Map<String, Double> grouped = new LinkedHashMap<>();
        if (list == null) {
            return grouped;
        }

        for (TransactionWithCategory item : list) {
            if (item.categoryType() == Category.Type.EXPENSE) {
                String categoryName = (item.categoryName() != null && !item.categoryName().trim().isEmpty())
                        ? item.categoryName()
                        : "Khác";
                grouped.merge(categoryName, item.amount(), Double::sum);
            }
        }
        return grouped;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executor.shutdown();
    }

    // Lấy danh sách giao dịch trong khoảng thời gian và xuất ra CSV hoặc XLSX
    public void exportReport(Context context, int userId,
                             LocalDate startDate, LocalDate endDate, String format) {
        Context appContext = (context != null) ? context.getApplicationContext() : getApplication();

        executor.execute(() -> {
            if (startDate == null || endDate == null || format == null) {
                exportResult.postValue("");
                return;
            }

            List<TransactionWithCategory> list =
                    transactionRepository.getTransactionsByDateRange(userId, startDate, endDate);
            if (list == null) {
                list = new ArrayList<>();
            }

            DateTimeFormatter fileDateFmt = DateTimeFormatter.ofPattern("yyyyMMdd");
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HHmmss"));
            String fileName = "MTExpense_" + startDate.format(fileDateFmt)
                    + "_" + endDate.format(fileDateFmt) + "_" + timestamp;

            String filePath;
            if ("csv".equalsIgnoreCase(format)) {
                filePath = ExportUtils.exportToCsv(appContext, list, fileName);
            } else if ("xlsx".equalsIgnoreCase(format)) {
                filePath = ExportUtils.exportToExcel(appContext, list, fileName);
            } else {
                filePath = null;
            }

            exportResult.postValue(filePath != null ? filePath : "");
        });
    }
}