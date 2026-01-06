package com.dashboardmonitoring.feature.websocket.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WebSocketResponse<T> {

    private String type;
    private T data;
    private LocalDateTime timestamp;
    private String status;

    public static <T> WebSocketResponse<T> success(String type, T data) {
        return WebSocketResponse.<T>builder()
                .type(type)
                .data(data)
                .timestamp(LocalDateTime.now())
                .status("success")
                .build();
    }

}