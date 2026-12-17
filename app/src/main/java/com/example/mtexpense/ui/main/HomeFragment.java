package com.example.mtexpense.ui.main;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.mtexpense.R;
import com.example.mtexpense.data.model.Budget;
import com.example.mtexpense.ui.auth.LoginActivity;
import com.example.mtexpense.ui.budget.BudgetViewModel;
import com.example.mtexpense.ui.transaction.TransactionViewModel;
import com.example.mtexpense.utils.SessionManager;
import com.google.android.material.card.MaterialCardView;

import java.text.NumberFormat;
import java.time.YearMonth;
import java.util.Locale;

public class HomeFragment extends Fragment {

    private TextView tvBalance;
    private TextView tvTotalIncome;
    private TextView tvTotalExpense;
    private TextView tvBudgetStatus;
    private MaterialCardView cardBudgetWarning;
    private TextView tvBudgetWarning;
    private Button btnLogout;

    private TransactionViewModel transactionViewModel;
    private BudgetViewModel budgetViewModel;
    private SessionManager sessionManager;

    private int currentUserId;
    private String currentMonthYear;

    private double totalIncome = 0.0;
    private double totalExpense = 0.0;
    private double monthlyLimit = 0.0;
    private double monthlyExpense = 0.0;

    private final NumberFormat currencyFormat =
            NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"));

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);

        sessionManager = new SessionManager(requireContext());
        currentUserId = sessionManager.getCurrentUserId();
        currentMonthYear = YearMonth.now().toString(); // Định dạng "yyyy-MM" khớp với BudgetViewModel

        transactionViewModel = new ViewModelProvider(this).get(TransactionViewModel.class);
        budgetViewModel = new ViewModelProvider(this).get(BudgetViewModel.class);

        observeSummaryData();
        btnLogout.setOnClickListener(v -> handleLogoutClick());
    }

    @Override
    public void onResume() {
        super.onResume();
        // Tải lại số liệu tổng hợp và trạng thái ngân sách mỗi khi quay về màn hình Home
        transactionViewModel.loadTransactions(currentUserId);
        budgetViewModel.loadBudgetData(currentUserId, currentMonthYear);
    }

    private void initViews(View view) {
        tvBalance = view.findViewById(R.id.tvBalance);
        tvTotalIncome = view.findViewById(R.id.tvTotalIncome);
        tvTotalExpense = view.findViewById(R.id.tvTotalExpense);
        tvBudgetStatus = view.findViewById(R.id.tvBudgetStatus);
        cardBudgetWarning = view.findViewById(R.id.cardBudgetWarning);
        tvBudgetWarning = view.findViewById(R.id.tvBudgetWarning);
        btnLogout = view.findViewById(R.id.btnLogout);
    }

    // Quan sát tổng thu, tổng chi, số dư hiện tại và trạng thái ngân sách
    private void observeSummaryData() {
        transactionViewModel.getTotalIncome().observe(getViewLifecycleOwner(), income -> {
            totalIncome = (income != null) ? income : 0.0;
            updateBalanceUI();
        });

        transactionViewModel.getTotalExpense().observe(getViewLifecycleOwner(), expense -> {
            totalExpense = (expense != null) ? expense : 0.0;
            updateBalanceUI();
        });

        budgetViewModel.getCurrentBudget().observe(getViewLifecycleOwner(), (Budget budget) -> {
            monthlyLimit = (budget != null) ? budget.getLimitAmount() : 0.0;
            updateBudgetUI();
        });

        budgetViewModel.getCurrentMonthExpense().observe(getViewLifecycleOwner(), expense -> {
            monthlyExpense = (expense != null) ? expense : 0.0;
            updateBudgetUI();
        });
    }

    private void updateBalanceUI() {
        double balance = totalIncome - totalExpense;
        tvTotalIncome.setText("+" + formatCurrency(totalIncome));
        tvTotalExpense.setText("-" + formatCurrency(totalExpense));
        tvBalance.setText(formatCurrency(balance));

        if (balance < 0) {
            tvBalance.setTextColor(Color.parseColor("#C62828"));
        } else {
            tvBalance.setTextColor(Color.parseColor("#212121"));
        }
    }

    private void updateBudgetUI() {
        if (monthlyLimit > 0) {
            int percentage = (int) Math.round((monthlyExpense / monthlyLimit) * 100.0);
            tvBudgetStatus.setText("Ngân sách tháng: đã chi "
                    + formatCurrency(monthlyExpense) + " / "
                    + formatCurrency(monthlyLimit) + " (" + percentage + "%)");
        } else {
            tvBudgetStatus.setText("Chưa thiết lập hạn mức ngân sách tháng này.");
        }

        checkAndShowBudgetWarning(monthlyExpense, monthlyLimit);
    }

    // Hiển thị banner cảnh báo nếu chi tiêu vượt quá 80% hoặc 100% hạn mức tháng
    private void checkAndShowBudgetWarning(double expense, double limit) {
        if (limit <= 0) {
            cardBudgetWarning.setVisibility(View.GONE);
            return;
        }

        double percentage = (expense / limit) * 100.0;

        if (expense > limit) {
            cardBudgetWarning.setVisibility(View.VISIBLE);
            cardBudgetWarning.setCardBackgroundColor(Color.parseColor("#FFEBEE"));
            cardBudgetWarning.setStrokeColor(Color.parseColor("#C62828"));
            tvBudgetWarning.setTextColor(Color.parseColor("#C62828"));
            tvBudgetWarning.setText("Cảnh báo: Chi tiêu tháng này đã vượt quá 100% hạn mức ("
                    + formatCurrency(expense) + " / " + formatCurrency(limit) + ")!");
        } else if (percentage >= 80) {
            cardBudgetWarning.setVisibility(View.VISIBLE);
            cardBudgetWarning.setCardBackgroundColor(Color.parseColor("#FFF8E1"));
            cardBudgetWarning.setStrokeColor(Color.parseColor("#F9A825"));
            tvBudgetWarning.setTextColor(Color.parseColor("#E65100"));
            tvBudgetWarning.setText("Lưu ý: Bạn đã sử dụng " + Math.round(percentage)
                    + "% hạn mức tháng (" + formatCurrency(expense) + " / " + formatCurrency(limit) + ").");
        } else {
            cardBudgetWarning.setVisibility(View.GONE);
        }
    }

    // Gọi SessionManager.clearSession() và chuyển về LoginActivity
    private void handleLogoutClick() {
        sessionManager.clearSession();

        Intent intent = new Intent(requireContext(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        requireActivity().finish();
    }

    private String formatCurrency(double amount) {
        return currencyFormat.format(amount) + " đ";
    }
}