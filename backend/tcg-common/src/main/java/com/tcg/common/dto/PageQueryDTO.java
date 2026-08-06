package com.tcg.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 分页查询请求DTO
 * 通用分页查询参数
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Data
@Schema(description = "分页查询请求")
public class PageQueryDTO {

    /**
     * 当前页码
     */
    @Schema(description = "当前页码，默认1")
    private Integer current = 1;

    /**
     * 每页大小
     */
    @Schema(description = "每页大小，默认10")
    private Integer size = 10;

    /**
     * 搜索关键词
     */
    @Schema(description = "搜索关键词")
    private String keyword;

    /**
     * 排序字段
     */
    @Schema(description = "排序字段")
    private String sortField;

    /**
     * 排序方式（asc/desc）
     */
    @Schema(description = "排序方式：asc升序，desc降序")
    private String sortOrder = "desc";
}