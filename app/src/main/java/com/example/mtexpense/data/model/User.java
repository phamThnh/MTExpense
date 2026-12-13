package com.example.mtexpense.data.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record User(int userId, String username, String email, String passwordHash, LocalDateTime createAt) {
    public User() {
        this(0,"","","",LocalDateTime.now());
    }
}
