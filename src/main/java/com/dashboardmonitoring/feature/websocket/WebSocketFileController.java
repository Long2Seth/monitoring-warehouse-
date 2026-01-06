package com.dashboardmonitoring.feature.websocket;

import com.dashboardmonitoring.feature.errortable.dto.ErrorTableResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
@RestController
public class WebSocketFileController {

    private final WebSocketFileService webSocketFileService;

    @GetMapping
    public List<ErrorTableResponse> getMessageRealTime() {
        return webSocketFileService.getMessageRealTime();
    }

    @GetMapping("/new")
    public List<ErrorTableResponse> getNewMessageRealTime() {
        return  webSocketFileService.getNewMessageRealTime();
    }

    @GetMapping("/count")
    public Long getNewMessageCount() {
        return webSocketFileService.countMessageUnread();
    }
}