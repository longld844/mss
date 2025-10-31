package com.se1853_jv.controller;

import com.se1853_jv.dto.NotificationResponse;
import com.se1853_jv.dto.RegisterDeviceRequest;
import com.se1853_jv.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication; // Sẽ cần Spring Security
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    //Đăng ký device token
    @PostMapping("/devices")
    public ResponseEntity<Void> registerDevice(
            @RequestBody RegisterDeviceRequest request,
            Authentication authentication // Spring Security sẽ inject cái này
    ) {
        // Bạn cần 1 hàm helper để lấy UUID từ JWT
        UUID userId = getUserIdFromAuthentication(authentication);
        notificationService.registerDevice(userId, request);
        return ResponseEntity.ok().build();
    }

    //Lấy lịch sử thông báo
    @GetMapping
    public ResponseEntity<List<NotificationResponse>> getNotifications(
            Authentication authentication
    ) {
        UUID userId = getUserIdFromAuthentication(authentication);
        List<NotificationResponse> notifications = notificationService.getNotificationsForUser(userId);
        return ResponseEntity.ok(notifications);
    }

    //Đánh dấu đã đọc
    @PutMapping("/{id}/read")
    public ResponseEntity<Void> markAsRead(
            @PathVariable("id") UUID notificationId,
            Authentication authentication
    ) {
        UUID userId = getUserIdFromAuthentication(authentication);
        notificationService.markAsRead(userId, notificationId);
        return ResponseEntity.ok().build();
    }


    // --- HÀM HELPER (Giả lập) ---
    // Bạn cần cài đặt. Spring Security & JWT để hàm này hoạt động
    // Tạm thời, nó sẽ lấy 'name' (thường là email) và parse
    // Hoặc nếu bạn lưu UUID trong 'name' của JWT thì chỉ cần parse
    private UUID getUserIdFromAuthentication(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new SecurityException("User not authenticated");
        }
        try {
            // Đây là giả định rằng 'name' trong JWT Token chính là UUID
            return UUID.fromString(authentication.getName());
        } catch (Exception e) {
            // Nếu 'name' là email, bạn sẽ cần gọi AccountService để lấy UUID
            // Nhưng trong microservice, lưu UUID trong token sẽ tốt hơn
            throw new SecurityException("Invalid user ID in token");
        }
    }
}