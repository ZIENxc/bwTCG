package com.tcg.common.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 趋势数据项VO
 * 用于返回按日期聚合的趋势数据，每项包含日期和对应数值
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Data
public class TrendItemVO implements Serializable {

    /**
     * 日期（格式：yyyy-MM-dd）
     */
    private String date;

    /**
     * 数值（报名趋势为数量，销售趋势为金额合计）
     */
    private BigDecimal value;
}
