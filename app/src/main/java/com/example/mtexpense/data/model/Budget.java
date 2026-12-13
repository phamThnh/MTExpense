package com.example.mtexpense.data.model;

public record Budget(int budgetId, int userId, String monthYear, double limitAmount) {
}
