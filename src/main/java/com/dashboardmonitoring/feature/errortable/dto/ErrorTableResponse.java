package com.dashboardmonitoring.feature.errortable.dto;


import lombok.Builder;

@Builder
public record ErrorTableResponse(
        Long no,
        String schemaName,
        String tableName,
        String errorMessage,
        String errorTime
) {
}
