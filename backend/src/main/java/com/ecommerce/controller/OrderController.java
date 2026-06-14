package com.ecommerce.controller;

import com.ecommerce.common.Result;
import com.ecommerce.dto.OrderQueryDTO;
import com.ecommerce.service.OrderService;
import com.ecommerce.vo.OrderVO;
import com.ecommerce.vo.PageVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "订单管理", description = "订单创建、查询、支付、取消")
@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController extends BaseController {

    private final OrderService orderService;

    @Operation(summary = "创建订单")
    @PostMapping
    public Result<OrderVO> createOrder(HttpServletRequest request) {
        return Result.success(orderService.createOrder(getCurrentUserId(request)));
    }

    @Operation(summary = "查询订单详情")
    @GetMapping("/{id}")
    public Result<OrderVO> getById(HttpServletRequest request, @Parameter(description = "订单ID") @PathVariable Long id) {
        return Result.success(orderService.getById(getCurrentUserId(request), id));
    }

    @Operation(summary = "订单分页查询")
    @GetMapping("/page")
    public Result<PageVO<OrderVO>> page(HttpServletRequest request, OrderQueryDTO query) {
        return Result.success(orderService.page(getCurrentUserId(request), query));
    }

    @Operation(summary = "取消订单")
    @PutMapping("/{id}/cancel")
    public Result<Void> cancelOrder(HttpServletRequest request, @Parameter(description = "订单ID") @PathVariable Long id) {
        orderService.cancelOrder(getCurrentUserId(request), id);
        return Result.success("取消成功", null);
    }

    @Operation(summary = "模拟支付成功")
    @PutMapping("/{id}/pay")
    public Result<Void> payOrder(HttpServletRequest request, @Parameter(description = "订单ID") @PathVariable Long id) {
        orderService.payOrder(getCurrentUserId(request), id);
        return Result.success("支付成功", null);
    }
}
