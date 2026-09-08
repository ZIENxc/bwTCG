package com.tcg.mall.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.tcg.common.context.UserContext;
import com.tcg.common.enums.UserType;
import com.tcg.common.exception.BusinessException;
import com.tcg.common.result.R;
import com.tcg.common.result.ResultCode;
import com.tcg.mall.dto.ExchangeCreateDTO;
import com.tcg.mall.service.ExchangeService;
import com.tcg.mall.vo.ExchangeProductVO;
import com.tcg.mall.vo.ExchangeRecordVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** 小程序用户积分商城接口。 */
@RestController
@RequestMapping("/api/exchange")
@ConditionalOnProperty(prefix = "tcg.legacy-exchange", name = "enabled", havingValue = "true")
@RequiredArgsConstructor
public class UserExchangeController {

    private final ExchangeService exchangeService;

    @GetMapping("/products")
    public R<IPage<ExchangeProductVO>> products(@RequestParam(defaultValue = "1") int page,
                                                 @RequestParam(defaultValue = "10") int size,
                                                 @RequestParam(required = false) String keyword) {
        requireUser();
        return R.ok(exchangeService.pageProducts(page, size, keyword));
    }

    @GetMapping("/products/{id}")
    public R<ExchangeProductVO> product(@PathVariable Long id) {
        requireUser();
        return R.ok(exchangeService.getProduct(id));
    }

    @PostMapping("/orders")
    public R<Map<String, String>> exchange(@Valid @RequestBody ExchangeCreateDTO request) {
        Long userId = requireUser();
        Long recordId = exchangeService.exchange(userId, request);
        return R.ok(Map.of("recordId", recordId.toString()));
    }

    @GetMapping("/orders")
    public R<IPage<ExchangeRecordVO>> orders(@RequestParam(defaultValue = "1") int page,
                                              @RequestParam(defaultValue = "10") int size,
                                              @RequestParam(required = false) Integer status) {
        return R.ok(exchangeService.pageUserRecords(requireUser(), page, size, status));
    }

    @GetMapping("/orders/{id}")
    public R<ExchangeRecordVO> order(@PathVariable Long id) {
        return R.ok(exchangeService.getUserRecord(requireUser(), id));
    }

    @PutMapping("/orders/{id}/confirm")
    public R<Void> confirm(@PathVariable Long id) {
        exchangeService.confirmReceipt(requireUser(), id);
        return R.ok();
    }

    private Long requireUser() {
        if (UserContext.getUserType() != UserType.USER) {
            throw new BusinessException(ResultCode.FORBIDDEN, "仅普通用户可以使用积分商城");
        }
        return UserContext.getUserId();
    }
}
