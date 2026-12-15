package com.agritrace.vo;

import lombok.Data;

import java.time.LocalDate;

@Data
public class InspectionVO {

    private Long id;
    private String inspectItem;
    private String result;
    private String resultName;
    private Long inspectorId;
    private String inspectorName;
    private LocalDate inspectDate;
    private String reportFile;
    private String remark;
}
