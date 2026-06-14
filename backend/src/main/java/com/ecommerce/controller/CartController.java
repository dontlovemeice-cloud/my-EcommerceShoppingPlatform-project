package com.ecommerce.controller;

import com.ecommerce.common.Result;
import com.ecommerce.dto.CartItemDTO;
import com.ecommerce.service.CartService;
import com.ecommerce.vo.CartItemVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "购物车", description = "购物车管理")
@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController extends BaseController {

    private final CartService cartService;

    @Operation(summary = "添加商品到购物车")
    @PostMapping
    public Result<Void> addItem(HttpServletRequest request, @Valid @RequestBody CartItemDTO dto) {
        cartService.addItem(getCurrentUserId(request), dto);
        return Result.success("添加成功", null);
    }

    @Operation(summary = "修改购物车商品数量")
    @PutMapping("/{productId}")
    public Result<Void> updateQuantity(
            HttpServletRequest request,
            @Parameter(description = "商品ID") @PathVariable Long productId,
            @Parameter(description = "数量") @RequestParam Integer quantity) {
        cartService.updateQuantity(getCurrentUserId(request), productId, quantity);
        return Result.success("修改成功", null);
    }

    @Operation(summary = "删除购物车商品")
    @DeleteMapping("/{productId}")
    public Result<Void> removeItem(
            HttpServletRequest request,
            @Parameter(description = "商品ID") @PathVariable Long productId) {
        cartService.removeItem(getCurrentUserId(request), productId);
        return Result.success("删除成功", null);
    }

    @Operation(summary = "查询购物车列表")
    @GetMapping
    public Result<List<CartItemVO>> listItems(HttpServletRequest request) {
        return Result.success(cartService.listItems(getCurrentUserId(request)));
    }
}
