//package com.dashboardmonitoring.feature.websocket;
//
//import com.dashboardmonitoring.doamin.RealTimeMessage;
//import com.dashboardmonitoring.feature.realtimemessage.dto.RealTImeMessageRequest;
//import com.dashboardmonitoring.feature.realtimemessage.dto.RealTimeMessageResponse;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import java.time.LocalDateTime;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
//@Slf4j
//@RestController
//@RequiredArgsConstructor
//@RequestMapping("/api/v1/notifications")
//public class WebSocketController {
//
//    private final WebSocketMessageService webSocketMessageService;
//
//    @ResponseStatus(HttpStatus.CREATED)
//    @PostMapping
//    public ResponseEntity<Map<String, Object>> createNotification(
//            @RequestBody RealTImeMessageRequest request) {
//
//        RealTimeMessage created = webSocketMessageService.createRealTimeMessage(request);
//
//        Map<String, Object> response = new HashMap<>();
//        response.put("status", "success");
//        response.put("message", "Notification created - Oracle AQ will broadcast to all WebSocket clients");
//        response.put("id", created.getId());
//
//        return ResponseEntity.status(HttpStatus.CREATED).body(response);
//    }
//
//    @GetMapping
//    public ResponseEntity<List<RealTimeMessageResponse>> getAllNotifications() {
//        log.info("Fetching all notifications");
//        List<RealTimeMessageResponse> notifications = webSocketMessageService.getAllRealTimeMessages();
//        return ResponseEntity.ok(notifications);
//    }
//
//    @GetMapping("/unread")
//    public ResponseEntity<List<RealTimeMessageResponse>> getUnreadNotifications() {
//        log.info("Fetching unread notifications");
//        List<RealTimeMessageResponse> unreadNotifications = webSocketMessageService.getUnreadMessages();
//        log.info("Retrieved {} unread notifications", unreadNotifications.size());
//        return ResponseEntity.ok(unreadNotifications);
//    }
//
//    @GetMapping("/unread/count")
//    public ResponseEntity<Map<String, Long>> getUnreadCount() {
//        log.info("Fetching unread notification count");
//        Long count = webSocketMessageService.getUnreadCount();
//
//        Map<String, Long> response = new HashMap<>();
//        response.put("unreadCount", count);
//
//        return ResponseEntity.ok(response);
//    }
//
//    @PutMapping("/{messageId}/read")
//    public ResponseEntity<Map<String, String>> markAsRead(@PathVariable Long messageId) {
//        webSocketMessageService.markAsRead(messageId);
//
//        Map<String, String> response = new HashMap<>();
//        response.put("status", "success");
//        response.put("message", "Notification marked as read - Oracle AQ will broadcast update");
//
//        return ResponseEntity.ok(response);
//    }
//
//    @GetMapping("/priority/{priority}")
//    public ResponseEntity<List<RealTimeMessageResponse>> getNotificationsByPriority(
//            @PathVariable String priority) {
//
//        log.info("Fetching notifications by priority: {}", priority);
//        List<RealTimeMessageResponse> notifications =
//                webSocketMessageService.getMessagesByPriority(priority.toUpperCase());
//
//        log.info("Retrieved {} notifications with priority {}", notifications.size(), priority);
//        return ResponseEntity.ok(notifications);
//    }
//
//    @GetMapping("/category/{category}")
//    public ResponseEntity<List<RealTimeMessageResponse>> getNotificationsByCategory(
//            @PathVariable String category) {
//
//        log.info("Fetching notifications by category: {}", category);
//        List<RealTimeMessageResponse> notifications =
//                webSocketMessageService.getMessagesByCategory(category.toUpperCase());
//
//        log.info("Retrieved {} notifications with category {}", notifications.size(), category);
//        return ResponseEntity.ok(notifications);
//    }
//
//    @GetMapping("/health")
//    public ResponseEntity<Map<String, String>> healthCheck() {
//        Map<String, String> health = new HashMap<>();
//        health.put("status", "UP");
//        health.put("service", "Oracle AQ WebSocket Notification Service");
//        health.put("timestamp", LocalDateTime.now().toString());
//
//        return ResponseEntity.ok(health);
//    }
//
//    @PutMapping("/bulk/mark-read")
//    public ResponseEntity<Map<String, Object>> markMultipleAsRead(
//            @RequestBody List<Long> messageIds) {
//
//        log.info("Marking {} notifications as read", messageIds.size());
//
//        int successCount = 0;
//        int failCount = 0;
//
//        for (Long messageId : messageIds) {
//            try {
//                webSocketMessageService.markAsRead(messageId);
//                successCount++;
//            } catch (Exception e) {
//                log.error("Failed to mark message as read - ID: {}", messageId, e);
//                failCount++;
//            }
//        }
//
//        Map<String, Object> response = new HashMap<>();
//        response.put("status", "completed");
//        response.put("successCount", successCount);
//        response.put("failCount", failCount);
//        response.put("totalProcessed", messageIds.size());
//
//        return ResponseEntity.ok(response);
//    }
//}