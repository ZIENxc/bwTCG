package com.tcg.common.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 分页响应VO
 * 通用分页查询响应
 *
 * @param <T> 数据类型
 * @author TCG Team
 * @version 1.0.0
 */
@Data
@Schema(description = "分页响应")
public class PageVO<T> {

    /**
     * 总记录数
     */
    @Schema(description = "总记录数")
    private Long total;

    /**
     * 当前页码
     */
    @Schema(description = "当前页码")
    private Integer current;

    /**
     * 每页大小
     */
    @Schema(description = "每页大小")
    private Integer size;

    /**
     * 总页数
     */
    @Schema(description = "总页数")
    private Integer pages;

    /**
     * 数据列表
     */
    @Schema(description = "数据列表")
    private List<T> records;

    /**
     * 是否有下一页
     */
    @Schema(description = "是否有下一页")
    private Boolean hasNext;

    /**
     * 创建分页响应
     *
     * @param total   总记录数
     * @param current 当前页码
     * @param size    每页大小
     * @param records 数据列表
     * @param <T>     数据类型
     * @return 分页响应
     */
    public static <T> PageVO<T> of(Long total, Integer current, Integer size, List<T> records) {
        PageVO<T> page = new PageVO<>();
        page.setTotal(total);
        page.setCurrent(current);
        page.setSize(size);
        page.setRecords(records);
        page.setPages((int) ((total + size - 1) / size));
        page.setHasNext(current < page.getPages());
        return page;
    }
}