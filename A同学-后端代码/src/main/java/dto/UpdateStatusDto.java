package com.repair.dto;

import lombok.Data;

/**
 * 更新状态请求 DTO（维修员完成维修时附带日志内容）
 */
@Data
public class UpdateStatusDto {

    private String content;
}
