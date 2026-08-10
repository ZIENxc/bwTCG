package com.tcg.mall.controller;

import com.tcg.common.context.UserContext;
import com.tcg.common.result.R;
import com.tcg.mall.dto.CartItemDTO;
import com.tcg.mall.service.CartService;
import com.tcg.mall.vo.CartItemVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 小程序购物车接口。 */
@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping("/list")
    public R<List<CartItemVO>> list() {
        return R.ok(cartService.list(UserContext.getUserId()));
    }

    @PostMapping("/add")
    public R<Void> add(@RequestBody CartItemDTO request) {
        cartService.add(UserContext.getUserId(), request);
        return R.ok();
    }

    @PutMapping("/update")
    public R<Void> update(@RequestBody CartItemDTO request) {
        cartService.update(UserContext.getUserId(), request);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        cartService.delete(UserContext.getUserId(), id);
        return R.ok();
    }
}
