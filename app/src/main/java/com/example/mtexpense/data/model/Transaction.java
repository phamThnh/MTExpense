package com.example.mtexpense.data.model;

import java.time.LocalDate;

public record Transaction(int transactionId, int userId, int categoryId,double amount, String note, LocalDate transactionDate) {

}
