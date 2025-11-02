package com.se1853_jv.listener;

import com.se1853_jv.dto.NotificationRequestEvent;
import com.se1853_jv.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationEventListener {

    private final NotificationService notificationService;

    // Lắng nghe message từ queue đã định nghĩa trong config
    @RabbitListener(queues = "${rabbitmq.queue.name}")
    public void handleNotificationEvent(NotificationRequestEvent event) {
        try {
            log.info("Received notification event for user: {}", event.getTargetUserId());
            notificationService.processNewNotification(event);
        } catch (Exception e) {
            log.error("Error processing notification event: {}", e.getMessage());
        }
    }
}