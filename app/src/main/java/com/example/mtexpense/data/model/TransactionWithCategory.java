package com.example.mtexpense.data.model;

import java.time.LocalDate;

public record TransactionWithCategory(int transactionId, int userId, int catagoryId,
                                      String categoryName, Category.Type categoryType, double amount,
                                      String note, LocalDate transactionDate) {
}
