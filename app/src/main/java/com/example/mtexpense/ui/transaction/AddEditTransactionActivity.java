package com.example.mtexpense.ui.transaction;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.mtexpense.R;
import com.example.mtexpense.data.model.Category;
import com.example.mtexpense.data.model.Transaction;
import com.example.mtexpense.utils.DateUtils;
import com.example.mtexpense.utils.SessionManager;
import com.example.mtexpense.utils.ValidationUtils;
import com.google.android.material.textfield.TextInputEditText;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AddEditTransactionActivity extends AppCompatActivity {

    public static final String EXTRA_TRANSACTION_ID = "extra_transaction_id";
    public static final String EXTRA_CATEGORY_ID = "extra_category_id";
    public static final String EXTRA_CATEGORY_TYPE = "extra_category_type";
    public static final String EXTRA_AMOUNT = "extra_amount";
    public static final String EXTRA_DATE = "extra_date";
    public static final String EXTRA_NOTE = "extra_note";

    private TextView tvHeaderTitle;
    private RadioGroup rgType;
    private RadioButton rbExpense;
    private RadioButton rbIncome;
    private Spinner spCategory;
    private TextInputEditText etAmount;
    private TextInputEditText etDate;
    private TextInputEditText etNote;
    private Button btnSave;

    private TransactionViewModel viewModel;
    private SessionManager sessionManager;

    private final List<Category> categoryList = new ArrayList<>();
    private ArrayAdapter<String> categoryAdapter;

    private int editTransactionId = -1;
    private int pendingCategoryId = -1;
    private LocalDate selectedDate = LocalDate.now();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_transaction);

        viewModel = new ViewModelProvider(this).get(TransactionViewModel.class);
        sessionManager = new SessionManager(this);

        initViews();
        setupSpinnerAdapter();
        observeViewModel();
        setupListeners();
        checkEditMode();
    }

    private void initViews() {
        tvHeaderTitle = findViewById(R.id.tvHeaderTitle);
        rgType = findViewById(R.id.rgType);
        rbExpense = findViewById(R.id.rbExpense);
        rbIncome = findViewById(R.id.rbIncome);
        spCategory = findViewById(R.id.spCategory);
        etAmount = findViewById(R.id.etAmount);
        etDate = findViewById(R.id.etDate);
        etNote = findViewById(R.id.etNote);
        btnSave = findViewById(R.id.btnSave);
    }

    private void setupSpinnerAdapter() {
        categoryAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                new ArrayList<>()
        );
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(categoryAdapter);
    }

    private void observeViewModel() {
        viewModel.getCategoryList().observe(this, categories -> {
            categoryList.clear();
            List<String> categoryNames = new ArrayList<>();

            if (categories != null) {
                categoryList.addAll(categories);
                for (Category category : categories) {
                    categoryNames.add(category.getName());
                }
            }

            categoryAdapter.clear();
            categoryAdapter.addAll(categoryNames);
            categoryAdapter.notifyDataSetChanged();

            // Khôi phục đúng danh mục cũ nếu đang ở chế độ Sửa
            if (pendingCategoryId != -1) {
                for (int i = 0; i < categoryList.size(); i++) {
                    if (categoryList.get(i).getCategoryId() == pendingCategoryId) {
                        spCategory.setSelection(i);
                        break;
                    }
                }
                pendingCategoryId = -1;
            }
        });

        viewModel.getSaveSuccess().observe(this, isSaved -> {
            if (Boolean.TRUE.equals(isSaved)) {
                Toast.makeText(this, "Lưu giao dịch thành công", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void setupListeners() {
        rgType.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbIncome) {
                setupCategorySpinner(Category.Type.INCOME.name());
            } else {
                setupCategorySpinner(Category.Type.EXPENSE.name());
            }
        });

        etDate.setOnClickListener(v -> showDatePickerDialog());
        btnSave.setOnClickListener(v -> handleSaveTransaction());
    }

    // Kiểm tra Intent xem đang ở chế độ Thêm mới hay Sửa giao dịch
    private void checkEditMode() {
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra(EXTRA_TRANSACTION_ID)) {
            editTransactionId = intent.getIntExtra(EXTRA_TRANSACTION_ID, -1);
        }

        if (editTransactionId != -1) {
            tvHeaderTitle.setText("Sửa giao dịch");
            btnSave.setText("Cập nhật");

            double amount = intent.getDoubleExtra(EXTRA_AMOUNT, 0);
            String note = intent.getStringExtra(EXTRA_NOTE);
            String dateStr = intent.getStringExtra(EXTRA_DATE);
            String type = intent.getStringExtra(EXTRA_CATEGORY_TYPE);
            pendingCategoryId = intent.getIntExtra(EXTRA_CATEGORY_ID, -1);

            etAmount.setText(String.valueOf((long) amount));
            etNote.setText(note != null ? note : "");

            if (dateStr != null && !dateStr.isEmpty()) {
                selectedDate = LocalDate.parse(dateStr);
            }
            updateDateDisplay();

            if (Category.Type.INCOME.name().equals(type)) {
                rbIncome.setChecked(true);
                setupCategorySpinner(Category.Type.INCOME.name());
            } else {
                rbExpense.setChecked(true);
                setupCategorySpinner(Category.Type.EXPENSE.name());
            }
        } else {
            tvHeaderTitle.setText("Thêm giao dịch");
            btnSave.setText("Lưu giao dịch");
            updateDateDisplay();
            rbExpense.setChecked(true);
            setupCategorySpinner(Category.Type.EXPENSE.name());
        }
    }

    // Tải danh sách danh mục tương ứng khi người dùng chọn RadioButton Thu hoặc Chi
    private void setupCategorySpinner(String type) {
        viewModel.loadCategoriesByType(type);
    }

    // Mở lịch chọn ngày, tạo đối tượng LocalDate và hiển thị theo định dạng dd/MM/yyyy
    private void showDatePickerDialog() {
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    selectedDate = LocalDate.of(year, month + 1, dayOfMonth);
                    updateDateDisplay();
                },
                selectedDate.getYear(),
                selectedDate.getMonthValue() - 1,
                selectedDate.getDayOfMonth()
        );
        dialog.show();
    }

    private void updateDateDisplay() {
        String dbDate = DateUtils.formatDateForDb(selectedDate);
        etDate.setText(DateUtils.formatDateForDisplay(dbDate));
    }

    // Kiểm tra dữ liệu bằng ValidationUtils, tạo Transaction và gọi ViewModel.saveTransaction()
    private void handleSaveTransaction() {
        String amountStr = etAmount.getText() != null ? etAmount.getText().toString().trim() : "";
        String note = etNote.getText() != null ? etNote.getText().toString().trim() : "";

        if (!ValidationUtils.isValidAmount(amountStr)) {
            etAmount.setError("Vui lòng nhập số tiền hợp lệ lớn hơn 0");
            etAmount.requestFocus();
            return;
        }

        if (categoryList.isEmpty() || spCategory.getSelectedItemPosition() < 0) {
            Toast.makeText(this, "Vui lòng chọn danh mục", Toast.LENGTH_SHORT).show();
            return;
        }

        double amount = Double.parseDouble(amountStr);
        Category selectedCategory = categoryList.get(spCategory.getSelectedItemPosition());
        int userId = sessionManager.getCurrentUserId();

        int id = (editTransactionId != -1) ? editTransactionId : 0;
        Transaction transaction = new Transaction(
                id,
                userId,
                selectedCategory.getCategoryId(),
                amount,
                note,
                selectedDate
        );

        viewModel.saveTransaction(transaction);
    }
}