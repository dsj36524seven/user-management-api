package com.portfolio.usermanagement.websocket;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private static final String NOTIFICATIONS_TOPIC = "/topic/notifications";

    private final SimpMessagingTemplate messagingTemplate;

    /**
     * Broadcast a notification event to all connected WebSocket clients.
     * SimpMessagingTemplate handles serialisation to JSON automatically.
     */
    public void broadcast(NotificationEvent event) {
        log.info("Broadcasting notification: type={}, message={}", event.getType(), event.getMessage());
        messagingTemplate.convertAndSend(NOTIFICATIONS_TOPIC, event);
    }
}
