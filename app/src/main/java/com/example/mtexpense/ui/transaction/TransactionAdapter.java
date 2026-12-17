package com.example.mtexpense.ui.transaction;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mtexpense.R;
import com.example.mtexpense.data.model.Category;
import com.example.mtexpense.data.model.TransactionWithCategory;
import com.example.mtexpense.utils.CurrencyUtils;
import com.example.mtexpense.utils.DateUtils;

import java.util.ArrayList;
import java.util.List;
public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder> {

    private List<TransactionWithCategory> transactions = new ArrayList<>();
    private final OnTransactionClickListener listener;

    public interface OnTransactionClickListener {
        void onItemClick(TransactionWithCategory transaction);
        void onDeleteClick(TransactionWithCategory transaction);
    }

    public TransactionAdapter(OnTransactionClickListener listener) {
        this.listener = listener;
    }

    // Cập nhật dữ liệu cho RecyclerView
    public void setTransactions(List<TransactionWithCategory> list) {
        this.transactions = (list != null) ? list : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_transaction, parent, false);
        return new TransactionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        TransactionWithCategory item = transactions.get(position);
        holder.bind(item);
    }

    @Override
    public int getItemCount() {
        return transactions.size();
    }

    class TransactionViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvCategoryName;
        private final TextView tvNote;
        private final TextView tvDate;
        private final TextView tvAmount;
        private final ImageButton btnDelete;

        public TransactionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategoryName = itemView.findViewById(R.id.tvCategoryName);
            tvNote = itemView.findViewById(R.id.tvNote);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }

        public void bind(TransactionWithCategory item) {
            tvCategoryName.setText(item.categoryName());
            String date = DateUtils.formatDateForDb(item.transactionDate());
            tvDate.setText(DateUtils.formatDateForDisplay(date));

            if (item.note() != null && !item.note().isBlank()) {
                tvNote.setText(item.note());
                tvNote.setVisibility(View.VISIBLE);
            } else {
                tvNote.setVisibility(View.GONE);
            }

            String formattedAmount = CurrencyUtils.formatVND(item.amount());
            if (item.categoryType() == Category.Type.INCOME) {
                tvAmount.setText("+" + formattedAmount);
                tvAmount.setTextColor(Color.parseColor("#2E7D32")); // Xanh lá (Thu)
            } else {
                tvAmount.setText("-" + formattedAmount);
                tvAmount.setTextColor(Color.parseColor("#C62828")); // Đỏ (Chi)
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(item);
                }
            });

            btnDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDeleteClick(item);
                }
            });
        }
    }
}