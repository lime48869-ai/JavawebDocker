package com.agritrace.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StageStatVO {

    private String stage;
    private String stageName;
    private long count;
}
