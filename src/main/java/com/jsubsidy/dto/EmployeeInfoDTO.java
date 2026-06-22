package com.jsubsidy.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class EmployeeInfoDTO {
    @NotBlank(message = "员工姓名不能为空")
    private String employeeName;

    @NotBlank(message = "身份证号不能为空")
    private String idCard;

    private Long jobCategoryId;

    @NotNull(message = "参保月数不能为空")
    private Integer insuredMonths;

    @NotNull(message = "在岗月数不能为空")
    private Integer onJobMonths;

    private Boolean isNewHire = false;
}
