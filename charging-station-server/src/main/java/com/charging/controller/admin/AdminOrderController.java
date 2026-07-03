package com.charging.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.charging.common.result.R;
import com.charging.entity.Order;
import com.charging.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Tag(name = "管理端 - 订单管理")
@RestController
@RequestMapping("/admin/order")
@RequiredArgsConstructor
public class AdminOrderController {

    private final OrderService orderService;

    @Operation(summary = "订单列表")
    @GetMapping("/list")
    public R<Page<Order>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status) {
        Page<Order> p = orderService.lambdaQuery()
                .eq(status != null, Order::getStatus, status)
                .orderByDesc(Order::getCreateTime)
                .page(new Page<>(page, size));
        return R.ok(p);
    }

    @Operation(summary = "订单统计")
    @GetMapping("/statistics")
    public R<Map<String, Object>> statistics() {
        Map<String, Object> result = new HashMap<>();
        result.put("totalOrders", orderService.count());

        // 查询所有订单计算总金额
        java.util.List<Order> orders = orderService.list();
        double totalAmount = 0;
        int todayCount = 0;
        double todayAmount = 0;
        java.time.LocalDate today = java.time.LocalDate.now();
        for (Order o : orders) {
            if (o.getAmount() != null) {
                totalAmount += o.getAmount().doubleValue();
            }
            if (o.getCreateTime() != null && o.getCreateTime().toLocalDate().equals(today)) {
                todayCount++;
                if (o.getAmount() != null) {
                    todayAmount += o.getAmount().doubleValue();
                }
            }
        }
        result.put("totalAmount", totalAmount);
        result.put("todayOrders", todayCount);
        result.put("todayAmount", todayAmount);
        return R.ok(result);
    }
}
