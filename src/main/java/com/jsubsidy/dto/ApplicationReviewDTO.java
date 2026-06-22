package com.jsubsidy.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ApplicationReviewDTO {
    @NotNull(message = "申报ID不能为空")
    private Long applicationId;

    private String operator;
    private String comment;
    private String rejectReason;
}
