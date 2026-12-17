package com.example.mtexpense.ui.budget;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.mtexpense.data.model.Budget;
import com.example.mtexpense.data.model.Category;
import com.example.mtexpense.data.repository.BudgetRepository;
import com.example.mtexpense.data.repository.TransactionRepository;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BudgetViewModel extends AndroidViewModel {

    private final MutableLiveData<Budget> currentBudget = new MutableLiveData<>();
    private final MutableLiveData<Double> currentMonthExpense = new MutableLiveData<>(0.0);
    private final MutableLiveData<Integer> usagePercentage = new MutableLiveData<>(0);

    private final BudgetRepository budgetRepository;
    private final TransactionRepository transactionRepository;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public BudgetViewModel(@NonNull Application application) {
        super(application);
        this.budgetRepository = new BudgetRepository(application);
        this.transactionRepository = new TransactionRepository(application);
    }

    public LiveData<Budget> getCurrentBudget() {
        return currentBudget;
    }

    public LiveData<Double> getCurrentMonthExpense() {
        return currentMonthExpense;
    }

    public LiveData<Integer> getUsagePercentage() {
        return usagePercentage;
    }

    // Lấy hạn mức từ BudgetRepository và tổng chi tiêu trong tháng từ TransactionRepository
    public void loadBudgetData(int userId, String monthYear) {
        executor.execute(() -> {
            Budget budget = budgetRepository.getBudgetByMonth(userId, monthYear);

            // Chuyển "yyyy-MM" (ví dụ "2026-12") thành ngày đầu & cuối tháng
            // Nếu monthYear có dạng "MM/yyyy" (ví dụ "12/2026"), đổi thành:
            // YearMonth ym = YearMonth.parse(monthYear, DateTimeFormatter.ofPattern("MM/yyyy"));
            YearMonth ym = YearMonth.parse(monthYear);
            LocalDate startDate = ym.atDay(1);
            LocalDate endDate = ym.atEndOfMonth();

            double expense = transactionRepository.getTotalAmountByTypeAndRange(
                    userId,
                    Category.Type.EXPENSE.name(),
                    startDate,
                    endDate
            );

            double limit = (budget != null) ? budget.getLimitAmount() : 0.0;
            int percentage = calculateUsagePercentage(expense, limit);

            currentBudget.postValue(budget);
            currentMonthExpense.postValue(expense);
            usagePercentage.postValue(percentage);
        });
    }

    // Tính phần trăm ngân sách đã sử dụng
    private int calculateUsagePercentage(double expense, double limit) {
        if (limit <= 0) {
            return 0;
        }
        return (int) Math.round((expense / limit) * 100.0);
    }

    // Lưu hạn mức mới và tải lại dữ liệu
    public void saveBudgetLimit(int userId, String monthYear, double limitAmount) {
        executor.execute(() -> {
            Budget budget = new Budget(0, userId, monthYear, limitAmount);
            budgetRepository.setOrUpdateBudget(budget);
            loadBudgetData(userId, monthYear);
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executor.shutdown();
    }
}