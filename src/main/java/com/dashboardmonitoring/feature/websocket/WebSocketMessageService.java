//package com.dashboardmonitoring.feature.websocket;
//
//import com.dashboardmonitoring.doamin.RealTimeMessage;
//import com.dashboardmonitoring.feature.realtimemessage.dto.RealTImeMessageRequest;
//import com.dashboardmonitoring.feature.realtimemessage.dto.RealTimeMessageResponse;
//import com.dashboardmonitoring.mapping.RealTimeMessageMapper;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import oracle.jdbc.OracleTypes;
//import org.springframework.jdbc.core.JdbcTemplate;
//import org.springframework.jdbc.core.RowMapper;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.sql.*;
//import java.util.ArrayList;
//import java.util.List;
//
//@Slf4j
//@Service
//@RequiredArgsConstructor
//public class WebSocketMessageService {
//
//    private final RealTimeMessageMapper realTimeMessageMapper;
//    private final JdbcTemplate jdbcTemplate;
//
//    private final RowMapper<RealTimeMessage> realTimeMessageRowMapper = (rs, rowNum) -> {
//        RealTimeMessage message = new RealTimeMessage();
//        message.setId(rs.getLong("id"));
//        message.setTitle(rs.getString("title"));
//        message.setDescription(rs.getString("description"));
//
//        Timestamp timestamp = rs.getTimestamp("timestamp");
//        if (timestamp != null) {
//            message.setTimestamp(timestamp.toLocalDateTime());
//        }
//
//        message.setCategory(rs.getString("category"));
//        message.setPriority(rs.getString("priority"));
//
//        try {
//            message.setIsRead(rs.getBoolean("is_read"));
//        } catch (SQLException e) {
//            int isReadInt = rs.getInt("is_read");
//            message.setIsRead(isReadInt == 1);
//        }
//
//        return message;
//    };
//
//    @Transactional
//    public RealTimeMessage createRealTimeMessage(RealTImeMessageRequest request) {
//        try {
//            Long newId = jdbcTemplate.execute(
//                    (Connection conn) -> {
//                        CallableStatement cs = conn.prepareCall(
//                                "{ call INSERT_NOTIFICATION_MESSAGE(?, ?, ?, ?, ?) }"
//                        );
//                        cs.setString(1, request.title());
//                        cs.setString(2, request.description());
//                        cs.setString(3, request.category());
//                        cs.setString(4, request.priority());
//                        cs.registerOutParameter(5, Types.NUMERIC);
//                        cs.execute();
//                        long id = cs.getLong(5);
//                        cs.close();
//                        return id;
//                    }
//            );
//
//            log.info("Notification message created with ID: {} - Oracle AQ will handle WebSocket broadcast", newId);
//
//            // Return the created message
//            return RealTimeMessage.builder()
//                    .id(newId)
//                    .title(request.title())
//                    .description(request.description())
//                    .category(request.category())
//                    .priority(request.priority())
//                    .timestamp(java.time.LocalDateTime.now())
//                    .isRead(false)
//                    .build();
//
//        } catch (Exception e) {
//            throw new RuntimeException("Failed to create notification message", e);
//        }
//    }
//
//    public List<RealTimeMessageResponse> getAllRealTimeMessages() {
//        try {
//            List<RealTimeMessage> messages = getAllMessagesFromDB();
//            return messages.stream()
//                    .map(this::mapToResponse)
//                    .toList();
//        } catch (Exception e) {
//            throw new RuntimeException("Failed to retrieve all messages", e);
//        }
//    }
//
//    public List<RealTimeMessageResponse> getUnreadMessages() {
//        try {
//            List<RealTimeMessage> messages = jdbcTemplate.query(
//                    "SELECT * FROM real_time_messages WHERE is_read = 0 ORDER BY timestamp DESC",
//                    realTimeMessageRowMapper
//            );
//
//            return messages.stream()
//                    .map(this::mapToResponse)
//                    .toList();
//        } catch (Exception e) {
//            throw new RuntimeException("Failed to retrieve unread messages", e);
//        }
//    }
//
//    @Transactional
//    public void markAsRead(Long messageId) {
//        try {
//            jdbcTemplate.execute(
//                    (Connection conn) -> {
//                        CallableStatement cs = conn.prepareCall(
//                                "{ call MARK_NOTIFICATION_AS_READ(?) }"
//                        );
//                        cs.setLong(1, messageId);
//                        cs.execute();
//                        cs.close();
//                        return null;
//                    }
//            );
//
//            log.info("Message marked as read - ID: {} - Oracle AQ trigger will broadcast update", messageId);
//
//        } catch (Exception e) {
//            throw new RuntimeException("Failed to mark message as read", e);
//        }
//    }
//
//    public Long getUnreadCount() {
//        try {
//            return jdbcTemplate.execute(
//                    (Connection conn) -> {
//                        CallableStatement cs = conn.prepareCall(
//                                "{ call GET_UNREAD_NOTIFICATION_COUNT(?) }"
//                        );
//                        cs.registerOutParameter(1, Types.NUMERIC);
//                        cs.execute();
//                        long count = cs.getLong(1);
//                        cs.close();
//                        return count;
//                    }
//            );
//        } catch (Exception e) {
//            return 0L;
//        }
//    }
//
//    public List<RealTimeMessageResponse> getMessagesByPriority(String priority) {
//        try {
//            List<RealTimeMessage> messages = getMessagesFromCursor(
//                    "{ call GET_MESSAGES_BY_PRIORITY(?, ?) }",
//                    priority
//            );
//
//            return messages.stream()
//                    .map(this::mapToResponse)
//                    .toList();
//
//        } catch (Exception e) {
//            throw new RuntimeException("Failed to retrieve messages by priority", e);
//        }
//    }
//
//    public List<RealTimeMessageResponse> getMessagesByCategory(String category) {
//        try {
//            List<RealTimeMessage> messages = getMessagesFromCursor(
//                    "{ call GET_MESSAGES_BY_CATEGORY(?, ?) }",
//                    category
//            );
//
//            return messages.stream()
//                    .map(this::mapToResponse)
//                    .toList();
//
//        } catch (Exception e) {
//            throw new RuntimeException("Failed to retrieve messages by category", e);
//        }
//    }
//
//    public RealTimeMessageResponse mapToResponse(RealTimeMessage message) {
//        return realTimeMessageMapper.realTimeMessageToResponse(message);
//    }
//
//    private List<RealTimeMessage> getMessagesFromCursor(String procedureCall, String parameter) {
//        return jdbcTemplate.execute(
//                (Connection conn) -> {
//                    CallableStatement cs = conn.prepareCall(procedureCall);
//                    cs.setString(1, parameter);
//                    cs.registerOutParameter(2, OracleTypes.CURSOR);
//                    cs.execute();
//
//                    ResultSet rs = (ResultSet) cs.getObject(2);
//                    List<RealTimeMessage> messages = extractMessagesFromResultSet(rs);
//
//                    rs.close();
//                    cs.close();
//
//                    return messages;
//                }
//        );
//    }
//
//    private List<RealTimeMessage> extractMessagesFromResultSet(ResultSet rs) throws SQLException {
//        List<RealTimeMessage> messages = new ArrayList<>();
//        int rowNum = 0;
//        while (rs.next()) {
//            messages.add(realTimeMessageRowMapper.mapRow(rs, rowNum++));
//        }
//        return messages;
//    }
//
//    private List<RealTimeMessage> getAllMessagesFromDB() {
//        try {
//            return jdbcTemplate.execute(
//                    (Connection conn) -> {
//                        CallableStatement cs = conn.prepareCall(
//                                "{ call GET_ALL_NOTIFICATION_MESSAGES(?) }"
//                        );
//                        cs.registerOutParameter(1, OracleTypes.CURSOR);
//                        cs.execute();
//
//                        ResultSet rs = (ResultSet) cs.getObject(1);
//                        List<RealTimeMessage> messages = extractMessagesFromResultSet(rs);
//
//                        rs.close();
//                        cs.close();
//
//                        return messages;
//                    }
//            );
//        } catch (Exception e) {
//            throw new RuntimeException("Failed to retrieve all messages from database", e);
//        }
//    }
//}