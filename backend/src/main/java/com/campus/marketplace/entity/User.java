package com.campus.marketplace.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(nullable = false, length = 80)
    private String nickname;

    @Column(name = "avatar_url")
    private String avatarUrl;

    @Column(name = "contact_info", length = 100)
    private String contactInfo;

    @Column(nullable = false, length = 20)
    private String role; // USER or ADMIN

    @Column(nullable = false, length = 20)
    private String status; // ACTIVE or BANNED

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;
}