package com.dashboardmonitoring.feature.errortable.dto;

public record ErrorTableRequest(
        String schemaName,
        String tableName,
        String errorMessage,
        String errorTime,
        String startTime
) {
}
