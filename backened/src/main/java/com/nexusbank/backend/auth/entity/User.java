package com.nexusbank.backend.auth.entity;

import com.nexusbank.backend.auth.enums.UserStatus;

import jakarta.persistence.*;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
            name = "email",
            nullable = false,
            unique = true,
            length = 255
    )
    private String email;

    @Column(
            name = "password_hash",
            nullable = false,
            length = 255
    )
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(
            name = "status",
            nullable = false,
            length = 30
    )
    private UserStatus status =
            UserStatus.PENDING_VERIFICATION;

    @Column(
            name = "email_verified",
            nullable = false
    )
    private boolean emailVerified = false;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "user_roles",

            joinColumns =
            @JoinColumn(name = "user_id"),

            inverseJoinColumns =
            @JoinColumn(name = "role_id")
    )
    private Set<Role> roles = new HashSet<>();

    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    private Instant createdAt;

    @Column(
            name = "updated_at",
            nullable = false
    )
    private Instant updatedAt;

    public User(String email, String passwordHash) {

        this.email = Objects.requireNonNull(email);

        this.passwordHash =
                Objects.requireNonNull(passwordHash);
    }

    public void addRole(Role role) {

        roles.add(Objects.requireNonNull(role));
    }

    @PrePersist
    protected void onCreate() {

        Instant now = Instant.now();

        createdAt = now;

        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {

        updatedAt = Instant.now();
    }

}