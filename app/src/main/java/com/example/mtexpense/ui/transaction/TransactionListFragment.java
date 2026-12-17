package com.example.mtexpense.ui.transaction;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mtexpense.R;
import com.example.mtexpense.data.model.TransactionWithCategory;
import com.example.mtexpense.utils.SessionManager;

public class TransactionListFragment extends Fragment {

    private RecyclerView rvTransactions;
    private TextView tvEmpty;
    private TransactionAdapter adapter;
    private TransactionViewModel viewModel;
    private int currentUserId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_transaction_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvTransactions = view.findViewById(R.id.rvTransactions);
        tvEmpty = view.findViewById(R.id.tvEmpty);

        SessionManager sessionManager = new SessionManager(requireContext());
        currentUserId = sessionManager.getCurrentUserId();

        viewModel = new ViewModelProvider(this).get(TransactionViewModel.class);

        setupRecyclerView();
        observeViewModel();
    }

    @Override
    public void onResume() {
        super.onResume();
        // Tự động tải lại danh sách mỗi khi quay lại Fragment (ví dụ sau khi thêm/sửa giao dịch)
        viewModel.loadTransactions(currentUserId);
    }

    private void setupRecyclerView() {
        adapter = new TransactionAdapter(new TransactionAdapter.OnTransactionClickListener() {
            @Override
            public void onItemClick(TransactionWithCategory transaction) {
                // TODO: Mở màn hình sửa giao dịch (AddEditTransactionActivity)
                Toast.makeText(requireContext(), "Đã chọn: " + transaction.categoryName(), Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onDeleteClick(TransactionWithCategory transaction) {
                showDeleteConfirmDialog(transaction);
            }
        });

        rvTransactions.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvTransactions.setAdapter(adapter);
    }

    private void observeViewModel() {
        viewModel.getTransactionList().observe(getViewLifecycleOwner(), transactions -> {
            adapter.setTransactions(transactions);

            boolean isEmpty = (transactions == null || transactions.isEmpty());
            tvEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            rvTransactions.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        });
    }

    private void showDeleteConfirmDialog(TransactionWithCategory transaction) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Xóa giao dịch")
                .setMessage("Bạn có chắc muốn xóa giao dịch \"" + transaction.categoryName() + "\" không?")
                .setPositiveButton("Xóa", (dialog, which) ->
                        viewModel.deleteTransaction(transaction.transactionId(), currentUserId))
                .setNegativeButton("Hủy", null)
                .show();
    }
}