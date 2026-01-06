package com.dashboardmonitoring.feature.websocket;

import com.dashboardmonitoring.feature.errortable.dto.ErrorTableResponse;
import com.dashboardmonitoring.feature.websocket.dto.WebSocketResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class WebSocketMessageFileService {

    private final SimpMessagingTemplate messagingTemplate;
    private final WebSocketFileService webSocketFileService;

    private final Set<Long> sentMessageIds = Collections.synchronizedSet(new HashSet<>());

    public void sendNewMessages() {
        try {
            List<ErrorTableResponse> allMessages = webSocketFileService.getMessageRealTime();

            // Get current message IDs from file
            Set<Long> currentMessageIds = allMessages.stream()
                    .map(ErrorTableResponse::no)
                    .collect(Collectors.toSet());

            log.info("Current file messages: {}, Previously sent: {}",
                    currentMessageIds.size(), sentMessageIds.size());

            // Find deleted messages (messages that were sent but are no longer in file)
            Set<Long> deletedIds = new HashSet<>(sentMessageIds);
            deletedIds.removeAll(currentMessageIds);

            // Handle deleted messages first
            if (!deletedIds.isEmpty()) {
                log.info("Processing {} deleted messages: {}", deletedIds.size(), deletedIds);
                handleDeletedMessages(deletedIds);
                sentMessageIds.removeAll(deletedIds);
            }

            // Find new messages (messages in file that haven't been sent)
            List<ErrorTableResponse> newMessages = allMessages.stream()
                    .filter(msg -> !sentMessageIds.contains(msg.no()))
                    .collect(Collectors.toList());

            // Send new messages
            if (!newMessages.isEmpty()) {
                log.info("Sending {} new messages", newMessages.size());

                if (newMessages.size() == 1) {
                    sendRealTimeMessage(newMessages.get(0));
                } else {
                    sendBatchMessages(newMessages);
                }

                // Mark messages as sent
                newMessages.forEach(msg -> sentMessageIds.add(msg.no()));
            }

            // Always send current count to ensure consistency
            long currentCount = currentMessageIds.size();
            sendNotificationCount(currentCount);
            log.info("Final state - Current count: {}, Sent messages: {}",
                    currentCount, sentMessageIds.size());

        } catch (Exception e) {
            log.error("Error sending new messages", e);
        }
    }

    public void clearSentMessages() {
        log.info("Clearing all sent message IDs");
        sentMessageIds.clear();
    }

    private void handleDeletedMessages(Set<Long> deletedIds) {
        try {
            List<Long> deletedIdsList = new ArrayList<>(deletedIds);
            WebSocketResponse<List<Long>> response =
                    WebSocketResponse.success("MESSAGES_DELETED", deletedIdsList);
            messagingTemplate.convertAndSend("/topic/real-time-messages", response);
            log.info("Sent deletion message for {} IDs: {}", deletedIdsList.size(), deletedIdsList);
        } catch (Exception e) {
            log.error("Error sending deleted messages", e);
        }
    }

    private void sendRealTimeMessage(ErrorTableResponse message) {
        try {
            WebSocketResponse<ErrorTableResponse> response =
                    WebSocketResponse.success("NEW_MESSAGE", message);
            messagingTemplate.convertAndSend("/topic/real-time-messages", response);
            log.debug("Sent new message: {}", message.no());
        } catch (Exception e) {
            log.error("Error sending real-time message", e);
        }
    }

    private void sendBatchMessages(List<ErrorTableResponse> messages) {
        try {
            WebSocketResponse<List<ErrorTableResponse>> response =
                    WebSocketResponse.success("BATCH_NEW_MESSAGES", messages);
            messagingTemplate.convertAndSend("/topic/real-time-messages", response);
            log.debug("Sent batch messages: {} items", messages.size());
        } catch (Exception e) {
            log.error("Error sending batch messages", e);
        }
    }

    private void sendNotificationCount(Long count) {
        try {
            WebSocketResponse<Long> response =
                    WebSocketResponse.success("NOTIFICATION_COUNT", count);
            messagingTemplate.convertAndSend("/topic/notification-count", response);
            log.debug("Sent notification count: {}", count);
        } catch (Exception e) {
            log.error("Error sending notification count", e);
        }
    }
}