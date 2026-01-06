//package com.dashboardmonitoring.feature.websocket;
//
//import com.dashboardmonitoring.doamin.RealTimeMessage;
//import com.dashboardmonitoring.feature.websocket.dto.WebSocketResponse;
//import com.fasterxml.jackson.databind.JsonNode;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.jms.annotation.JmsListener;
//import org.springframework.messaging.simp.SimpMessagingTemplate;
//import org.springframework.stereotype.Component;
//
//import javax.jms.JMSException;
//import javax.jms.Message;
//import javax.jms.TextMessage;
//import java.time.LocalDateTime;
//import java.time.format.DateTimeFormatter;
//
//@Slf4j
//@Component
//@RequiredArgsConstructor
//public class NotificationQueueListener {
//
//    private final SimpMessagingTemplate messagingTemplate;
//    private final ObjectMapper objectMapper;
//
//    @JmsListener(destination = "NOTIFICATION_QUEUE", containerFactory = "jmsListenerContainerFactory")
//    public void receiveMessage(Message message) {
//        try {
//            if (message instanceof TextMessage) {
//                TextMessage textMessage = (TextMessage) message;
//                String jsonPayload = textMessage.getText();
//
//                log.info("Received message from Oracle AQ: {}", jsonPayload);
//
//                // Parse JSON payload
//                JsonNode jsonNode = objectMapper.readTree(jsonPayload);
//
//                // Check message type
//                String messageType = jsonNode.has("type") ?
//                    jsonNode.get("type").asText() : "NEW_MESSAGE";
//
//                if ("MESSAGE_READ".equals(messageType)) {
//                    handleReadStatusUpdate(jsonNode);
//                } else {
//                    handleNewMessage(jsonNode);
//                }
//
//            }
//        } catch (JMSException e) {
//            log.error("Error processing JMS message", e);
//        } catch (Exception e) {
//            log.error("Error handling notification", e);
//        }
//    }
//
//    private void handleNewMessage(JsonNode jsonNode) {
//        try {
//            RealTimeMessage realTimeMessage = RealTimeMessage.builder()
//                    .id(jsonNode.get("id").asLong())
//                    .title(jsonNode.get("title").asText())
//                    .description(jsonNode.get("description").asText())
//                    .timestamp(parseTimestamp(jsonNode.get("timestamp").asText()))
//                    .category(jsonNode.get("category").asText())
//                    .priority(jsonNode.get("priority").asText())
//                    .isRead("true".equals(jsonNode.get("isRead").asText()))
//                    .build();
//
//            WebSocketResponse<RealTimeMessage> response = WebSocketResponse.success(
//                    "NEW_MESSAGE",
//                    realTimeMessage
//            );
//
//            messagingTemplate.convertAndSend("/topic/real-time-messages", response);
//
//            log.info("WebSocket notification sent - ID: {}, Priority: {}, Category: {}",
//                    realTimeMessage.getId(),
//                    realTimeMessage.getPriority(),
//                    realTimeMessage.getCategory());
//
//        } catch (Exception e) {
//            log.error("Error handling new message", e);
//        }
//    }
//
//    private void handleReadStatusUpdate(JsonNode jsonNode) {
//        try {
//            Long messageId = jsonNode.get("id").asLong();
//
//            WebSocketResponse<Object> response = WebSocketResponse.success(
//                    "MESSAGE_READ",
//                    java.util.Map.of(
//                            "id", messageId,
//                            "isRead", true,
//                            "timestamp", jsonNode.get("timestamp").asText()
//                    )
//            );
//
//            messagingTemplate.convertAndSend("/topic/real-time-messages", response);
//
//            log.info("Read status update sent via WebSocket - ID: {}", messageId);
//
//        } catch (Exception e) {
//            log.error("Error handling read status update", e);
//        }
//    }
//
//    private LocalDateTime parseTimestamp(String timestamp) {
//        try {
//            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
//            return LocalDateTime.parse(timestamp, formatter);
//        } catch (Exception e) {
//            log.warn("Error parsing timestamp: {}, using current time", timestamp);
//            return LocalDateTime.now();
//        }
//    }
//}