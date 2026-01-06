package com.dashboardmonitoring.feature.errortable;


import com.dashboardmonitoring.doamin.ErrorTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ErrorTableRepository extends JpaRepository<ErrorTable, Long> {


}
