package com.example.mtexpense.ui.transaction;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.mtexpense.data.model.Category;
import com.example.mtexpense.data.model.Transaction;
import com.example.mtexpense.data.model.TransactionWithCategory;
import com.example.mtexpense.data.repository.CategoryRepository;
import com.example.mtexpense.data.repository.TransactionRepository;
import com.example.mtexpense.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TransactionViewModel extends AndroidViewModel {
    private final MutableLiveData<List<TransactionWithCategory>>transactionList = new MutableLiveData<>();
    private final MutableLiveData<Double> totalIncome = new MutableLiveData<>(0.0);
    private final MutableLiveData<Double> totalExpense = new MutableLiveData<>(0.0);
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final TransactionRepository transactionRepository;
    private final SessionManager sessionManager;

    private final CategoryRepository categoryRepository;
    private final MutableLiveData<List<Category>> categoryList = new MutableLiveData<>();
    private final MutableLiveData<Boolean> saveSuccess = new MutableLiveData<>();

    public LiveData<Double> getTotalExpense() {
        return totalExpense;
    }

    public LiveData<Double> getTotalIncome() {
        return totalIncome;
    }

    public LiveData<List<TransactionWithCategory>> getTransactionList() {
        return transactionList;
    }

    public TransactionViewModel(@NonNull Application application) {
        super(application);
        this.transactionRepository = new TransactionRepository(application);
        this.sessionManager = new SessionManager(application);
        this.categoryRepository = new CategoryRepository(application);
    }

    public LiveData<List<Category>> getCategoryList() {
        return categoryList;
    }

    public LiveData<Boolean> getSaveSuccess() {
        return saveSuccess;
    }

    // 4. Thêm hàm tải danh mục theo loại (INCOME / EXPENSE)
    public void loadCategoriesByType(String type) {
        executor.execute(() -> {
            List<Category> categories = categoryRepository.getCategoriesByType(type);
            categoryList.postValue(categories);
        });
    }

    // 5. Thêm hàm lưu (tự phân biệt Thêm mới hay Cập nhật)
    public void saveTransaction(Transaction transaction) {
        executor.execute(() -> {
            boolean success;
            if (transaction.getTransactionId() > 0) {
                success = transactionRepository.updateTransaction(transaction) > 0;
            } else {
                success = transactionRepository.insertTransaction(transaction) > 0;
            }
            saveSuccess.postValue(success);
        });
    }
    //Lấy danh sách giao dịch từ `TransactionRepository` và tính toán
    // tổng thu/chi.
    public void loadTransactions(int userId) {
        executor.execute(() -> {
            List<TransactionWithCategory> transaction = transactionRepository.getTransactionsByUser(userId);
            //tính tổng thu và tổng chi
            if(transaction == null) {
                transaction = new ArrayList<>();
            }
           transactionList.postValue(transaction);
            double income = transaction.stream().filter(t -> t.categoryType().equals(Category.Type.INCOME))
                    .mapToDouble(t->t.amount()).sum();
            double expense = transaction.stream().filter(t->t.categoryType().equals(Category.Type.EXPENSE))
                    .mapToDouble(t->t.amount()).sum();

            totalIncome.postValue(income);
            totalExpense.postValue(expense);
        });
    }
    //xóa giao dịch và gọi lại `loadTransactions()` để làm mới UI.
    public void deleteTransaction(int transactionId, int userId) {
        executor.execute(() -> {
            transactionRepository.deleteTransaction(transactionId);
            loadTransactions(userId);
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executor.shutdown();
    }
}
