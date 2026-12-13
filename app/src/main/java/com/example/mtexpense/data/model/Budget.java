package com.example.mtexpense.data.model;

public class Budget {
    private int budgetId;
    private int userId;
    private String monthYear;
    private double limitAmount;

    public Budget() {
    }

    public int getBudgetId() {
        return budgetId;
    }

    public void setBudgetId(int budgetId) {
        this.budgetId = budgetId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getMonthYear() {
        return monthYear;
    }

    public void setMonthYear(String monthYear) {
        this.monthYear = monthYear;
    }

    public double getLimitAmount() {
        return limitAmount;
    }

    public void setLimitAmount(double limitAmount) {
        this.limitAmount = limitAmount;
    }

    public Budget(int budgetId, int userId, String monthYear, double limitAmount) {
        this.budgetId = budgetId;
        this.userId = userId;
        this.monthYear = monthYear;
        this.limitAmount = limitAmount;
    }
}
