package com.dashboardmonitoring.doamin;


import com.dashboardmonitoring.config.jpa.Auditable;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table( name = "error_table")
public class ErrorTable extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long no;


    private String schemaName;


    private String tableName;


    private String errorMessage;


    private String errorTime;


    private String startTime;


}
