package com.agritrace.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 环节推进请求：目标环节由状态机自动计算，前端只提交本环节的业务信息
 */
@Data
public class AdvanceDTO {

    @NotBlank(message = "请填写环节标题")
    private String title;

    private String content;
    private String location;
    /** 逗号分隔的图片地址 */
    private String imageUrls;
    /** 不传则取服务器当前时间 */
    private LocalDateTime recordTime;
}
