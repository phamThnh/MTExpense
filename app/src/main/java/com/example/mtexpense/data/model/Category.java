package com.example.mtexpense.data.model;

import androidx.annotation.NonNull;

public class Category {
    public enum Type {
        INCOME, EXPENSE
    }
    private int categoryId;
    private String name;
    private Type type;
    private String iconName;

    public Category() {
    }

    public Category(int cateegoryId, String name, Type type,String iconName) {
        this.iconName = iconName;
        this.type = type;
        this.name = name;
        this.categoryId = categoryId;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        this.type = type;
    }

    public String getIconName() {
        return iconName;
    }

    public void setIconName(String iconName) {
        this.iconName = iconName;
    }

    @NonNull
    @Override
    public String toString() {
        return name;
    }
}
