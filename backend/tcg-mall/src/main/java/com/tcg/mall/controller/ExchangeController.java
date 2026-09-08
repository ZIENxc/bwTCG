package com.tcg.mall.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.tcg.common.context.UserContext;
import com.tcg.common.entity.ExchangeProduct;
import com.tcg.common.exception.BusinessException;
import com.tcg.common.result.R;
import com.tcg.common.result.ResultCode;
import com.tcg.mall.dto.ExchangeProductSaveDTO;
import com.tcg.mall.mapper.ExchangeProductMapper;
import com.tcg.mall.service.ExchangeService;
import com.tcg.mall.vo.ExchangeProductVO;
import com.tcg.mall.vo.ExchangeRecordVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** 商户积分商品及兑换订单管理接口。 */
@RestController
@RequestMapping("/api/merchant/exchange")
@ConditionalOnProperty(prefix = "tcg.legacy-exchange", name = "enabled", havingValue = "true")
@RequiredArgsConstructor
public class ExchangeController {

    private final ExchangeProductMapper productMapper;
    private final ExchangeService exchangeService;

    @GetMapping("/list")
    public R<IPage<ExchangeProductVO>> list(@RequestParam(defaultValue = "1") int page,
                                             @RequestParam(defaultValue = "10") int size,
                                             @RequestParam(required = false) String keyword) {
        return R.ok(exchangeService.pageMerchantProducts(
                UserContext.getUserId(), page, size, keyword));
    }

    @PostMapping
    public R<String> create(@Valid @RequestBody ExchangeProductSaveDTO request) {
        ExchangeProduct product = convert(request);
        product.setMerchantId(UserContext.getUserId());
        product.setStatus(1);
        productMapper.insert(product);
        return R.ok(product.getId().toString());
    }

    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id,
                          @Valid @RequestBody ExchangeProductSaveDTO request) {
        requireProduct(id);
        ExchangeProduct product = convert(request);
        product.setId(id);
        productMapper.updateById(product);
        return R.ok();
    }

    @PutMapping("/{id}/status")
    public R<Void> toggleStatus(@PathVariable Long id,
                                @RequestBody Map<String, Object> body) {
        requireProduct(id);
        Object value = body.get("status");
        if (value == null || !("0".equals(value.toString()) || "1".equals(value.toString()))) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "商品状态只能为0或1");
        }
        ExchangeProduct product = new ExchangeProduct();
        product.setId(id);
        product.setStatus(Integer.valueOf(value.toString()));
        productMapper.updateById(product);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        requireProduct(id);
        productMapper.deleteById(id);
        return R.ok();
    }

    @GetMapping("/orders")
    public R<IPage<ExchangeRecordVO>> orders(@RequestParam(defaultValue = "1") int page,
                                              @RequestParam(defaultValue = "10") int size,
                                              @RequestParam(required = false) Integer status) {
        return R.ok(exchangeService.pageMerchantRecords(
                UserContext.getUserId(), page, size, status));
    }

    @PutMapping("/orders/{id}/ship")
    public R<Void> ship(@PathVariable Long id) {
        exchangeService.ship(UserContext.getUserId(), id);
        return R.ok();
    }

    private ExchangeProduct convert(ExchangeProductSaveDTO request) {
        ExchangeProduct product = new ExchangeProduct();
        product.setName(request.getName());
        product.setImage(request.getCoverImage());
        product.setDescription(request.getDescription());
        product.setPointsRequired(request.getPointsCost());
        product.setStock(request.getStock());
        return product;
    }

    private ExchangeProduct requireProduct(Long id) {
        ExchangeProduct product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException(ResultCode.EXCHANGE_PRODUCT_NOT_EXIST);
        }
        return product;
    }
}
