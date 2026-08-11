package com.tcg.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tcg.common.entity.ExchangeRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 兑换记录数据访问接口
 * 提供兑换记录表的CRUD操作
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Mapper
public interface ExchangeRecordMapper extends BaseMapper<ExchangeRecord> {

    @Select("SELECT COALESCE(SUM(quantity), 0) FROM exchange_record "
            + "WHERE exchange_product_id = #{productId} AND status <> 0 AND deleted = 0")
    int sumExchangedQuantity(@Param("productId") Long productId);

    @Select("<script>SELECT er.* FROM exchange_record er "
            + "INNER JOIN exchange_product ep ON ep.id = er.exchange_product_id "
            + "WHERE ep.merchant_id = #{merchantId} AND er.deleted = 0 "
            + "<if test='status != null'>AND er.status = #{status} </if>"
            + "ORDER BY er.create_time DESC</script>")
    IPage<ExchangeRecord> selectMerchantPage(Page<ExchangeRecord> page,
                                               @Param("merchantId") Long merchantId,
                                               @Param("status") Integer status);

    @Select("SELECT COUNT(1) FROM exchange_record er "
            + "INNER JOIN exchange_product ep ON ep.id = er.exchange_product_id "
            + "WHERE er.id = #{recordId} AND ep.merchant_id = #{merchantId} AND er.deleted = 0")
    int countMerchantRecord(@Param("recordId") Long recordId,
                            @Param("merchantId") Long merchantId);
}
