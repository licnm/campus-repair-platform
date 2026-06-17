package com.repair.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 分配维修员请求 DTO
 */
@Data
public class AssignDto {

    @NotNull(message = "维修员ID不能为空")
    private Long repairerId;
}
