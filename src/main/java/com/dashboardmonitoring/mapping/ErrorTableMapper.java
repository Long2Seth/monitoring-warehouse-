package com.dashboardmonitoring.mapping;


import com.dashboardmonitoring.doamin.ErrorTable;
import com.dashboardmonitoring.feature.errortable.dto.ErrorTableRequest;
import com.dashboardmonitoring.feature.errortable.dto.ErrorTableResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ErrorTableMapper {

    ErrorTable requestToErrorTable(ErrorTableRequest request);

    ErrorTableResponse errorTableToResponse(ErrorTable response);
}
