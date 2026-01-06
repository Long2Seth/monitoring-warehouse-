package com.dashboardmonitoring.feature.errortable;


import com.dashboardmonitoring.doamin.ErrorTable;
import com.dashboardmonitoring.feature.errortable.dto.ErrorTableRequest;
import com.dashboardmonitoring.feature.errortable.dto.ErrorTableResponse;
import com.dashboardmonitoring.mapping.ErrorTableMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ErrorTableServiceImpl implements ErrorTableService{

    private final ErrorTableRepository errorTableRepository;
    private final ErrorTableMapper errorTableMapper;

    @Override
    public void createErrorTable(ErrorTableRequest errorTableRequest) {

        ErrorTable errorTable = errorTableMapper.requestToErrorTable(errorTableRequest);

        errorTableRepository.save(errorTable);

    }

    @Override
    public Page<ErrorTableResponse> getErrorTable(int pageNumber, int pageSize) {

        Sort sortByNo = Sort.by(Sort.Direction.DESC, "no");

        Pageable pageable = PageRequest.of(pageNumber, pageSize, sortByNo);

        Page<ErrorTable> errorTablePage = errorTableRepository.findAll(pageable);

        return errorTablePage.map(errorTableMapper::errorTableToResponse);
    }
}
