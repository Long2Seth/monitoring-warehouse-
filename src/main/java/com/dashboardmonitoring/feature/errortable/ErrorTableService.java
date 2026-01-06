package com.dashboardmonitoring.feature.errortable;

import com.dashboardmonitoring.feature.errortable.dto.ErrorTableRequest;
import com.dashboardmonitoring.feature.errortable.dto.ErrorTableResponse;
import org.springframework.data.domain.Page;

public interface ErrorTableService {

    void createErrorTable(ErrorTableRequest errorTableRequest);

    Page<ErrorTableResponse> getErrorTable(int pageNumber, int pageSize);


}
