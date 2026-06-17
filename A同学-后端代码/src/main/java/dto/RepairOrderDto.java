package com.repair.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 创建报修单请求 DTO
 */
@Data
public class RepairOrderDto {

    @NotBlank(message = "标题不能为空")
    private String title;

    @NotBlank(message = "描述不能为空")
    private String description;

    @NotBlank(message = "位置不能为空")
    private String location;

    private String imageUrl;
}
