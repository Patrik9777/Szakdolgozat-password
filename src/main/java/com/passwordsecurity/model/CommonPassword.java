package com.passwordsecurity.model;

import jakarta.persistence.*;

@Entity
@Table(name = "common_password")
public class CommonPassword {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "password_value", nullable = false, unique = true)
    private String passwordValue;

    public CommonPassword() {}

    public CommonPassword(String value) {
        this.passwordValue = value;
    }

    public Long getId() {
        return id;
    }

    public String getPasswordValue() {
        return passwordValue;
    }
}

