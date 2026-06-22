package com.jsubsidy.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConditionCheckResultDTO {
    private String conditionType;
    private String conditionName;
    private BigDecimal thresholdValue;
    private BigDecimal actualValue;
    private Boolean passed;
    private String remark;
}
