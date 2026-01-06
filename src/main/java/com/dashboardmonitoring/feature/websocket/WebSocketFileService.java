package com.dashboardmonitoring.feature.websocket;

import com.dashboardmonitoring.feature.errortable.dto.ErrorTableResponse;

import java.util.List;

public interface WebSocketFileService {

    List<ErrorTableResponse> getMessageRealTime();

    List<ErrorTableResponse> getNewMessageRealTime();

    Long countMessageUnread();

}