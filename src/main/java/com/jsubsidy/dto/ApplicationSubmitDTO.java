package com.jsubsidy.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class ApplicationSubmitDTO {
    @NotNull(message = "用人单位ID不能为空")
    private Long employerId;

    @NotNull(message = "政策ID不能为空")
    private Long policyId;

    @NotBlank(message = "申报周期不能为空")
    private String period;

    @NotNull(message = "用工名单不能为空")
    private List<EmployeeInfoDTO> employees;
}
