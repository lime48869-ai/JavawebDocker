package com.agritrace.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RecallDTO {

    @NotBlank(message = "请填写召回原因")
    private String reason;
}
