package com.example.mtexpense.ui.statistics;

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
import com.example.mtexpense.utils.CurrencyUtils;
import com.example.mtexpense.utils.DateUtils;
import com.example.mtexpense.utils.SessionManager;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.PercentFormatter;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.google.android.material.tabs.TabLayout;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;

public class StatisticsFragment extends Fragment {

    private static final int[] PIE_COLORS = {
            Color.parseColor("#E53935"),
            Color.parseColor("#1E88E5"),
            Color.parseColor("#43A047"),
            Color.parseColor("#FB8C00"),
            Color.parseColor("#8E24AA"),
            Color.parseColor("#00ACC1"),
            Color.parseColor("#F9A825"),
            Color.parseColor("#6D4C41"),
            Color.parseColor("#546E7A"),
            Color.parseColor("#D81B60")
    };

    private TabLayout tabFilter;
    private Button btnPrevPeriod;
    private Button btnNextPeriod;
    private TextView tvPeriodLabel;
    private TextView tvPeriodIncome;
    private TextView tvPeriodExpense;
    private TextView tvPeriodBalance;
    private PieChart pieChartCategory;
    private TextView tvEmptyPieChart;
    private BarChart barChartCompare;

    private StatisticsViewModel viewModel;
    private int currentUserId;

    private boolean isWeeklyMode = true;
    private LocalDate selectedWeekDate = LocalDate.now();
    private YearMonth selectedMonth = YearMonth.now();

    private double currentIncome = 0.0;
    private double currentExpense = 0.0;

    private final DateTimeFormatter shortDateFormatter = DateTimeFormatter.ofPattern("dd/MM");
    private final DateTimeFormatter fullDateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final DateTimeFormatter monthFormatter = DateTimeFormatter.ofPattern("MM/yyyy");

    private Button btnExportReport;

    private final ActivityResultLauncher<String> storagePermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    showExportOptionsDialog();
                } else {
                    Toast.makeText(requireContext(),
                            "Cần cấp quyền ghi bộ nhớ để xuất báo cáo",
                            Toast.LENGTH_SHORT).show();
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_statistics, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);

        SessionManager sessionManager = new SessionManager(requireContext());
        currentUserId = sessionManager.getCurrentUserId();

        viewModel = new ViewModelProvider(this).get(StatisticsViewModel.class);

        setupFilterTabs();
        setupPeriodNavigation();
        observeViewModel();
        btnExportReport.setOnClickListener(v -> {
            if (checkStoragePermission()) {
                showExportOptionsDialog();
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        loadCurrentPeriodStatistics();
    }

    private void initViews(View view) {
        tabFilter = view.findViewById(R.id.tabFilter);
        btnPrevPeriod = view.findViewById(R.id.btnPrevPeriod);
        btnNextPeriod = view.findViewById(R.id.btnNextPeriod);
        tvPeriodLabel = view.findViewById(R.id.tvPeriodLabel);
        tvPeriodIncome = view.findViewById(R.id.tvPeriodIncome);
        tvPeriodExpense = view.findViewById(R.id.tvPeriodExpense);
        tvPeriodBalance = view.findViewById(R.id.tvPeriodBalance);
        pieChartCategory = view.findViewById(R.id.pieChartCategory);
        tvEmptyPieChart = view.findViewById(R.id.tvEmptyPieChart);
        barChartCompare = view.findViewById(R.id.barChartCompare);
        btnExportReport = view.findViewById(R.id.btnExportReport);
    }

    // Tạo nút chuyển đổi giữa chế độ xem "Theo Tuần" và "Theo Tháng"
    private void setupFilterTabs() {
        tabFilter.removeAllTabs();
        tabFilter.addTab(tabFilter.newTab().setText("Theo Tuần"), true);
        tabFilter.addTab(tabFilter.newTab().setText("Theo Tháng"));

        tabFilter.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                isWeeklyMode = (tab.getPosition() == 0);
                loadCurrentPeriodStatistics();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });
    }

    private void setupPeriodNavigation() {
        btnPrevPeriod.setOnClickListener(v -> {
            if (isWeeklyMode) {
                selectedWeekDate = selectedWeekDate.minusWeeks(1);
            } else {
                selectedMonth = selectedMonth.minusMonths(1);
            }
            loadCurrentPeriodStatistics();
        });

        btnNextPeriod.setOnClickListener(v -> {
            if (isWeeklyMode) {
                selectedWeekDate = selectedWeekDate.plusWeeks(1);
            } else {
                selectedMonth = selectedMonth.plusMonths(1);
            }
            loadCurrentPeriodStatistics();
        });
    }

    private void observeViewModel() {
        viewModel.getPeriodIncome().observe(getViewLifecycleOwner(), income -> {
            currentIncome = (income != null) ? income : 0.0;
            updateSummaryCards(currentIncome, currentExpense);
            setupBarChart(currentIncome, currentExpense);
        });

        viewModel.getPeriodExpense().observe(getViewLifecycleOwner(), expense -> {
            currentExpense = (expense != null) ? expense : 0.0;
            updateSummaryCards(currentIncome, currentExpense);
            setupBarChart(currentIncome, currentExpense);
        });

        viewModel.getExpenseByCategory().observe(getViewLifecycleOwner(), this::setupPieChart);
        viewModel.getExportResult().observe(getViewLifecycleOwner(), filePath -> {
            if (filePath == null) {
                return;
            }
            if (filePath.isEmpty()) {
                Toast.makeText(requireContext(),
                        "Xuất báo cáo thất bại, vui lòng thử lại!",
                        Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(requireContext(),
                        "Đã xuất báo cáo thành công:\n" + filePath,
                        Toast.LENGTH_LONG).show();
            }
            viewModel.clearExportResult();
        });
    }

    private void loadCurrentPeriodStatistics() {
        if (isWeeklyMode) {
            LocalDate[] range = DateUtils.getStartAndEndOfWeek(selectedWeekDate);
            if (range != null && range.length >= 2) {
                tvPeriodLabel.setText(
                        range[0].format(shortDateFormatter) + " - " + range[1].format(fullDateFormatter)
                );
            } else {
                tvPeriodLabel.setText("Tuần " + selectedWeekDate.format(fullDateFormatter));
            }
            viewModel.loadWeeklyStatistics(currentUserId, selectedWeekDate);
        } else {
            tvPeriodLabel.setText("Tháng " + selectedMonth.format(monthFormatter));
            viewModel.loadMonthlyStatistics(
                    currentUserId,
                    selectedMonth.getMonthValue(),
                    selectedMonth.getYear()
            );
        }
    }

    // Hiển thị số liệu Tổng Thu, Tổng Chi và Chênh lệch bằng CurrencyUtils.formatVND()
    private void updateSummaryCards(double income, double expense) {
        tvPeriodIncome.setText("+" + CurrencyUtils.formatVND(income));
        tvPeriodExpense.setText("-" + CurrencyUtils.formatVND(expense));

        double balance = income - expense;
        if (balance > 0) {
            tvPeriodBalance.setText("+" + CurrencyUtils.formatVND(balance));
            tvPeriodBalance.setTextColor(Color.parseColor("#2E7D32"));
        } else if (balance < 0) {
            tvPeriodBalance.setText("-" + CurrencyUtils.formatVND(Math.abs(balance)));
            tvPeriodBalance.setTextColor(Color.parseColor("#C62828"));
        } else {
            tvPeriodBalance.setText(CurrencyUtils.formatVND(0));
            tvPeriodBalance.setTextColor(Color.parseColor("#212121"));
        }
    }

    // Đổ dữ liệu phân bổ chi tiêu theo danh mục vào biểu đồ tròn (PieChart)
    private void setupPieChart(Map<String, Double> categoryData) {
        if (categoryData == null || categoryData.isEmpty()) {
            showEmptyPieChart();
            return;
        }

        List<Map.Entry<String, Double>> sortedEntries = new ArrayList<>();
        double total = 0.0;
        for (Map.Entry<String, Double> entry : categoryData.entrySet()) {
            double amount = (entry.getValue() != null) ? entry.getValue() : 0.0;
            if (amount > 0) {
                sortedEntries.add(entry);
                total += amount;
            }
        }

        if (sortedEntries.isEmpty() || total <= 0) {
            showEmptyPieChart();
            return;
        }

        sortedEntries.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));

        List<PieEntry> entries = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();
        for (int i = 0; i < sortedEntries.size(); i++) {
            Map.Entry<String, Double> item = sortedEntries.get(i);
            entries.add(new PieEntry(item.getValue().floatValue(), item.getKey()));
            colors.add(PIE_COLORS[i % PIE_COLORS.length]);
        }

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(colors);
        dataSet.setSliceSpace(2f);
        dataSet.setSelectionShift(6f);
        dataSet.setValueTextSize(12f);
        dataSet.setValueTextColor(Color.WHITE);

        PieData pieData = new PieData(dataSet);
        pieData.setValueFormatter(new PercentFormatter(pieChartCategory));

        pieChartCategory.setVisibility(View.VISIBLE);
        tvEmptyPieChart.setVisibility(View.GONE);

        pieChartCategory.setUsePercentValues(true);
        pieChartCategory.getDescription().setEnabled(false);
        pieChartCategory.setDrawEntryLabels(false); // Ẩn nhãn trên lát cắt để tránh đè chữ, xem ở Legend
        pieChartCategory.setDrawHoleEnabled(true);
        pieChartCategory.setHoleRadius(48f);
        pieChartCategory.setTransparentCircleRadius(53f);
        pieChartCategory.setHoleColor(Color.WHITE);
        pieChartCategory.setCenterText("Tổng chi\n" + CurrencyUtils.formatVND(total));
        pieChartCategory.setCenterTextSize(12f);
        pieChartCategory.setCenterTextColor(Color.parseColor("#212121"));
        pieChartCategory.setExtraOffsets(5f, 10f, 5f, 10f);

        Legend legend = pieChartCategory.getLegend();
        legend.setEnabled(true);
        legend.setVerticalAlignment(Legend.LegendVerticalAlignment.BOTTOM);
        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
        legend.setOrientation(Legend.LegendOrientation.HORIZONTAL);
        legend.setDrawInside(false);
        legend.setWordWrapEnabled(true);
        legend.setTextSize(12f);
        legend.setTextColor(Color.parseColor("#424242"));

        pieChartCategory.setData(pieData);
        pieChartCategory.highlightValues(null);
        pieChartCategory.animateY(600);
        pieChartCategory.invalidate();
    }

    private void showEmptyPieChart() {
        pieChartCategory.clear();
        pieChartCategory.setVisibility(View.GONE);
        tvEmptyPieChart.setVisibility(View.VISIBLE);
    }

    // Hiển thị biểu đồ cột so sánh Tổng Thu và Tổng Chi trong kỳ
    private void setupBarChart(double income, double expense) {
        double safeIncome = Math.max(income, 0.0);
        double safeExpense = Math.max(expense, 0.0);

        List<BarEntry> entries = new ArrayList<>();
        entries.add(new BarEntry(0f, (float) safeIncome));
        entries.add(new BarEntry(1f, (float) safeExpense));

        BarDataSet dataSet = new BarDataSet(entries, "Thu - Chi");
        dataSet.setColors(
                Color.parseColor("#2E7D32"), // Tổng Thu - Xanh lá
                Color.parseColor("#C62828")  // Tổng Chi - Đỏ
        );
        dataSet.setValueTextSize(12f);
        dataSet.setValueTextColor(Color.parseColor("#212121"));
        dataSet.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return CurrencyUtils.formatVND(value);
            }
        });

        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.5f);

        barChartCompare.getDescription().setEnabled(false);
        barChartCompare.getLegend().setEnabled(false);
        barChartCompare.setDrawGridBackground(false);
        barChartCompare.setPinchZoom(false);
        barChartCompare.setScaleEnabled(false);
        barChartCompare.setExtraTopOffset(10f);
        barChartCompare.setExtraBottomOffset(8f);

        XAxis xAxis = barChartCompare.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1f);
        xAxis.setGranularityEnabled(true);
        xAxis.setAxisMinimum(-0.5f);
        xAxis.setAxisMaximum(1.5f);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(new String[]{"Tổng thu", "Tổng chi"}));
        xAxis.setTextColor(Color.parseColor("#424242"));
        xAxis.setTextSize(13f);

        YAxis leftAxis = barChartCompare.getAxisLeft();
        leftAxis.setAxisMinimum(0f);
        leftAxis.setDrawGridLines(true);
        leftAxis.setGridColor(Color.parseColor("#EEEEEE"));
        leftAxis.setTextColor(Color.parseColor("#757575"));
        leftAxis.setSpaceTop(20f);
        if (safeIncome == 0 && safeExpense == 0) {
            leftAxis.setAxisMaximum(100000f);
        } else {
            leftAxis.resetAxisMaximum();
        }
        leftAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return formatCompactVND(value);
            }
        });

        barChartCompare.getAxisRight().setEnabled(false);

        barChartCompare.setData(barData);
        barChartCompare.animateY(600);
        barChartCompare.invalidate();
    }

    // Rút gọn nhãn trục Y trên BarChart để không bị tràn lề (ví dụ: 1.5tr, 500k)
    private String formatCompactVND(float value) {
        if (value >= 1_000_000f) {
            return String.format(Locale.US, "%.1ftr", value / 1_000_000f);
        } else if (value >= 1_000f) {
            return Math.round(value / 1_000f) + "k";
        }
        return String.valueOf(Math.round(value));
    }
    // Kiểm tra và xin quyền ghi bộ nhớ (Android nhỏ hơn 10) hoặc bỏ qua khi dùng MediaStore (Android 10+)
    private boolean checkStoragePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            return true;
        }

        if (ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.WRITE_EXTERNAL_STORAGE
        ) == PackageManager.PERMISSION_GRANTED) {
            return true;
        }

        storagePermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE);
        return false;
    }

    // Hộp thoại cho phép chọn xuất tệp .csv hoặc .xlsx
    private void showExportOptionsDialog() {
        String[] options = {"Xuất tệp CSV (.csv)", "Xuất tệp Excel (.xlsx)"};

        new AlertDialog.Builder(requireContext())
                .setTitle("Xuất báo cáo (" + tvPeriodLabel.getText() + ")")
                .setItems(options, (dialog, which) -> {
                    String format = (which == 0) ? "csv" : "xlsx";
                    performExport(format);
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void performExport(String format) {
        LocalDate[] range = isWeeklyMode
                ? DateUtils.getStartAndEndOfWeek(selectedWeekDate)
                : DateUtils.getStartAndEndOfMonth(selectedMonth.getMonthValue(), selectedMonth.getYear());

        if (range == null || range.length < 2) {
            Toast.makeText(requireContext(),
                    "Không xác định được khoảng thời gian xuất báo cáo",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(requireContext(), "Đang xuất báo cáo...", Toast.LENGTH_SHORT).show();
        viewModel.exportReport(requireContext(), currentUserId, range[0], range[1], format);
    }
}