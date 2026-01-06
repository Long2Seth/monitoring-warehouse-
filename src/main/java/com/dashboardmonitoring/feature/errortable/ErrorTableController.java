package com.dashboardmonitoring.feature.errortable;


import com.dashboardmonitoring.feature.errortable.dto.ErrorTableRequest;
import com.dashboardmonitoring.feature.errortable.dto.ErrorTableResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/error-tables")
public class ErrorTableController {

    private final ErrorTableService errorTableService;

    @PostMapping
    public void createErrorTable(@RequestBody ErrorTableRequest errorTableRequest)
    {
        errorTableService.createErrorTable(errorTableRequest);
    }

    @GetMapping
    public Page<ErrorTableResponse> getErrorTable(@RequestParam(defaultValue = "0") int pageNumber, @RequestParam(defaultValue = "10") int pageSize) {
        return errorTableService.getErrorTable( pageNumber, pageSize);
    }
}
