package com.example.mtexpense.ui.budget;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.mtexpense.R;
import com.example.mtexpense.data.model.Budget;
import com.example.mtexpense.utils.SessionManager;
import com.example.mtexpense.utils.ValidationUtils;

import java.text.NumberFormat;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class BudgetFragment extends Fragment {

    private TextView tvMonthYear;
    private TextView tvPercentage;
    private TextView tvStatus;
    private TextView tvSpent;
    private TextView tvLimit;
    private TextView tvRemaining;
    private ProgressBar pbBudget;
    private Button btnSetBudget;

    private BudgetViewModel viewModel;
    private int currentUserId;
    private String currentMonthYear;

    private double currentLimit = 0.0;
    private double currentExpense = 0.0;

    private final NumberFormat currencyFormat =
            NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"));

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_budget, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);

        SessionManager sessionManager = new SessionManager(requireContext());
        currentUserId = sessionManager.getCurrentUserId();

        // Định dạng "yyyy-MM" khớp với YearMonth.parse() trong BudgetViewModel
        YearMonth now = YearMonth.now();
        currentMonthYear = now.toString();
        tvMonthYear.setText("Tháng " + now.format(DateTimeFormatter.ofPattern("MM/yyyy")));

        viewModel = new ViewModelProvider(this).get(BudgetViewModel.class);

        observeViewModel();
        btnSetBudget.setOnClickListener(v -> showSetBudgetDialog());
    }

    @Override
    public void onResume() {
        super.onResume();
        // Tải lại dữ liệu mỗi khi chuyển về tab Ngân sách (đề phòng vừa thêm/sửa/xóa giao dịch)
        viewModel.loadBudgetData(currentUserId, currentMonthYear);
    }

    private void initViews(View view) {
        tvMonthYear = view.findViewById(R.id.tvMonthYear);
        tvPercentage = view.findViewById(R.id.tvPercentage);
        tvStatus = view.findViewById(R.id.tvStatus);
        tvSpent = view.findViewById(R.id.tvSpent);
        tvLimit = view.findViewById(R.id.tvLimit);
        tvRemaining = view.findViewById(R.id.tvRemaining);
        pbBudget = view.findViewById(R.id.pbBudget);
        btnSetBudget = view.findViewById(R.id.btnSetBudget);
    }

    private void observeViewModel() {
        viewModel.getCurrentBudget().observe(getViewLifecycleOwner(), (Budget budget) -> {
            currentLimit = (budget != null) ? budget.getLimitAmount() : 0.0;
            updateSummaryUI();
        });

        viewModel.getCurrentMonthExpense().observe(getViewLifecycleOwner(), expense -> {
            currentExpense = (expense != null) ? expense : 0.0;
            updateSummaryUI();
        });

        viewModel.getUsagePercentage().observe(getViewLifecycleOwner(), percentage ->
                updateProgressBar(percentage != null ? percentage : 0));
    }

    private void updateSummaryUI() {
        tvSpent.setText(formatCurrency(currentExpense));

        if (currentLimit > 0) {
            tvLimit.setText(formatCurrency(currentLimit));
            btnSetBudget.setText("Cập nhật hạn mức");

            double remaining = currentLimit - currentExpense;
            if (remaining >= 0) {
                tvRemaining.setText(formatCurrency(remaining));
                tvRemaining.setTextColor(Color.parseColor("#2E7D32"));
            } else {
                tvRemaining.setText("Vượt " + formatCurrency(Math.abs(remaining)));
                tvRemaining.setTextColor(Color.parseColor("#C62828"));
            }
        } else {
            tvLimit.setText("Chưa thiết lập");
            tvRemaining.setText("0 đ");
            tvRemaining.setTextColor(Color.parseColor("#757575"));
            btnSetBudget.setText("Thiết lập hạn mức");
        }
    }

    // Cập nhật thanh tiến trình (ProgressBar) và đổi màu (Xanh dưới 70%, Vàng 70-90%, Đỏ trên 90%)
    private void updateProgressBar(int percentage) {
        if (currentLimit <= 0) {
            pbBudget.setProgress(0);
            pbBudget.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#9E9E9E")));
            tvPercentage.setText("0%");
            tvPercentage.setTextColor(Color.parseColor("#757575"));
            tvStatus.setText("Bạn chưa thiết lập hạn mức cho tháng này.");
            tvStatus.setTextColor(Color.parseColor("#757575"));
            return;
        }

        // ProgressBar chỉ hiển thị tối đa 100, còn tvPercentage hiển thị phần trăm thực tế
        pbBudget.setProgress(Math.min(Math.max(percentage, 0), 100));
        tvPercentage.setText(percentage + "%");

        int color;
        String statusText;

        if (percentage < 70) {
            color = Color.parseColor("#2E7D32"); // Xanh lá
            statusText = "Chi tiêu đang trong tầm kiểm soát.";
        } else if (percentage <= 90) {
            color = Color.parseColor("#F9A825"); // Vàng
            statusText = "Sắp chạm hạn mức tháng, hãy cân nhắc chi tiêu.";
        } else {
            color = Color.parseColor("#C62828"); // Đỏ
            statusText = (percentage > 100)
                    ? "Cảnh báo: Đã vượt quá hạn mức tháng!"
                    : "Cảnh báo: Đã dùng gần hết hạn mức tháng!";
        }

        pbBudget.setProgressTintList(ColorStateList.valueOf(color));
        tvPercentage.setTextColor(color);
        tvStatus.setText(statusText);
        tvStatus.setTextColor(color);
    }

    // Mở hộp thoại cho phép người dùng nhập số tiền hạn mức tháng
    private void showSetBudgetDialog() {
        EditText etLimit = new EditText(requireContext());
        etLimit.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        etLimit.setHint("Nhập hạn mức (VNĐ)");

        if (currentLimit > 0) {
            etLimit.setText(String.valueOf((long) currentLimit));
            etLimit.setSelection(etLimit.getText().length());
        }

        // Bọc EditText trong FrameLayout để tạo lề gọn bên trong hộp thoại
        FrameLayout container = new FrameLayout(requireContext());
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        int marginPx = (int) (20 * getResources().getDisplayMetrics().density);
        params.setMargins(marginPx, marginPx / 2, marginPx, 0);
        etLimit.setLayoutParams(params);
        container.addView(etLimit);

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle("Thiết lập hạn mức tháng")
                .setMessage("Áp dụng cho " + tvMonthYear.getText())
                .setView(container)
                .setPositiveButton("Lưu", null)
                .setNegativeButton("Hủy", null)
                .create();

        // Ghi đè sự kiện nút Lưu để kiểm tra hợp lệ mà không tự đóng hộp thoại khi nhập sai
        dialog.setOnShowListener(d ->
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                    String limitStr = etLimit.getText().toString().trim();
                    if (!ValidationUtils.isValidAmount(limitStr)) {
                        etLimit.setError("Vui lòng nhập số tiền hợp lệ lớn hơn 0");
                        etLimit.requestFocus();
                        return;
                    }

                    double limitAmount = Double.parseDouble(limitStr);
                    viewModel.saveBudgetLimit(currentUserId, currentMonthYear, limitAmount);
                    Toast.makeText(requireContext(), "Đã lưu hạn mức tháng", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                })
        );

        dialog.show();
    }

    private String formatCurrency(double amount) {
        return currencyFormat.format(amount) + " đ";
    }
}