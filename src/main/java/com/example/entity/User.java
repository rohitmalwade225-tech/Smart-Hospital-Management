package com.example.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "users_seq")
    @SequenceGenerator(name = "users_seq", sequenceName = "users_seq", allocationSize = 1)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    // Legacy NOT NULL columns from old schema
    @Column(name = "password_hash", nullable = false)
    private String passwordHash = "";

    @Column(name = "name", nullable = false)
    private String name = "";

    // Legacy single-role column on users table (old schema)
    // Named legacyRole in Java to avoid conflict with user_roles collection
    @Column(name = "role", nullable = false)
    private String legacyRole = "ROLE_USER";

    @Column(name = "initial_balance", nullable = false)
    private BigDecimal initialBalance = BigDecimal.ZERO;

    @Column(name = "virtual_balance", nullable = false)
    private BigDecimal virtualBalance = BigDecimal.ZERO;

    @Column(name = "is_verified", nullable = false)
    private Boolean isVerified = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Nullable columns
    @Column(name = "full_name")
    private String fullName;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(name = "profile_picture")
    private String profilePicture;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Role management via user_roles join table
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "role")
    private Set<Role> roles = new HashSet<>();

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
        if (passwordHash == null || passwordHash.isEmpty()) passwordHash = password;
        if (name == null || name.isEmpty()) name = username;
        if (legacyRole == null) legacyRole = "ROLE_USER";
        if (initialBalance == null) initialBalance = BigDecimal.ZERO;
        if (virtualBalance == null) virtualBalance = BigDecimal.ZERO;
        if (isVerified == null) isVerified = false;
        if (isActive == null) isActive = true;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
