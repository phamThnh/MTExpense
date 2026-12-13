package com.example.mtexpense.data.model;

import androidx.annotation.NonNull;

public record Category(int catagoryId, String name, Type type, String iconName ) {
    public enum Type {
        INCOME, EXPENSE
    }

    @NonNull
    @Override
    public String toString() {
        return name;
    }
}
