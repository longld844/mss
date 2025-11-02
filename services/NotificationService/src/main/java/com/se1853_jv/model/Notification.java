package com.se1853_jv.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID) // Dùng UUID
    @Column(name = "notification_id")
    private UUID notificationId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "message", nullable = false, length = 1024)
    private String message;

    @Column(name = "link_to", nullable = true)
    private String linkTo; // Link điều hướng

    @Column(name = "is_read", nullable = false)
    private boolean isRead = false;

    @CreationTimestamp // Tự động gán thời gian tạo
    @Column(name = "create_at", nullable = false, updatable = false)
    private Instant createdAt;
}
