package com.charging.controller.miniapp;

import com.charging.common.result.R;
import com.charging.entity.Order;
import com.charging.entity.Station;
import com.charging.service.OrderService;
import com.charging.service.StationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "小程序端 - 订单接口")
@RestController
@RequestMapping("/miniapp/order")
@RequiredArgsConstructor
public class MiniOrderController {

    private final OrderService orderService;
    private final StationService stationService;

    @Operation(summary = "开始充电")
    @PostMapping("/start")
    public R<Map<String, Object>> start(@RequestBody Map<String, Long> params, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Order order = new Order();
        order.setOrderNo("ORD" + System.currentTimeMillis());
        order.setUserId(userId);
        order.setChargerId(params.get("chargerId"));
        order.setGunId(params.get("gunId"));
        order.setStatus(1);
        order.setStartTime(LocalDateTime.now());
        orderService.save(order);

        Map<String, Object> result = new HashMap<>();
        result.put("orderId", order.getId());
        return R.ok(result);
    }

    @Operation(summary = "停止充电")
    @PostMapping("/stop")
    public R<Void> stop(@RequestBody Map<String, Long> params) {
        Order order = orderService.getById(params.get("orderId"));
        if (order != null) {
            LocalDateTime now = LocalDateTime.now();
            order.setStatus(2);
            order.setEndTime(now);

            // 计算真实充电时长（分钟）
            if (order.getStartTime() != null) {
                long durationMinutes = java.time.Duration.between(order.getStartTime(), now).toMinutes();
                order.setDuration((int) durationMinutes);

                // 根据时长计算电量和金额（示例：每分钟0.5度电，每度电1.2元）
                BigDecimal electricity = BigDecimal.valueOf(durationMinutes).multiply(new BigDecimal("0.5"));
                BigDecimal amount = electricity.multiply(new BigDecimal("1.2"));
                order.setElectricity(electricity.setScale(2, java.math.RoundingMode.HALF_UP));
                order.setAmount(amount.setScale(2, java.math.RoundingMode.HALF_UP));
            }
            orderService.updateById(order);
        }
        return R.ok();
    }

    @Operation(summary = "充电状态")
    @GetMapping("/charging-status")
    public R<Map<String, Object>> status(@RequestParam Long orderId) {
        Order order = orderService.getById(orderId);
        if (order == null) {
            return R.error("订单不存在");
        }

        Map<String, Object> result = new HashMap<>();
        if (order.getStartTime() != null && order.getStatus() == 1) {
            long durationMinutes = java.time.Duration.between(order.getStartTime(), LocalDateTime.now()).toMinutes();
            BigDecimal electricity = BigDecimal.valueOf(durationMinutes).multiply(new BigDecimal("0.5"));
            BigDecimal amount = electricity.multiply(new BigDecimal("1.2"));
            result.put("electricity", electricity.setScale(2, java.math.RoundingMode.HALF_UP));
            result.put("amount", amount.setScale(2, java.math.RoundingMode.HALF_UP));
            result.put("duration", (int) durationMinutes);
        } else {
            result.put("electricity", order.getElectricity() != null ? order.getElectricity() : BigDecimal.ZERO);
            result.put("amount", order.getAmount() != null ? order.getAmount() : BigDecimal.ZERO);
            result.put("duration", order.getDuration() != null ? order.getDuration() : 0);
        }
        result.put("status", order.getStatus());
        return R.ok(result);
    }

    @Operation(summary = "我的订单")
    @GetMapping("/list")
    public R<Map<String, Object>> list(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<Order> list = orderService.lambdaQuery()
                .eq(Order::getUserId, userId)
                .orderByDesc(Order::getCreateTime)
                .list();

        // 补充站点名称
        List<Map<String, Object>> records = new ArrayList<>();
        for (Order order : list) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", order.getId());
            item.put("orderNo", order.getOrderNo());
            item.put("stationId", order.getStationId());
            item.put("chargerId", order.getChargerId());
            item.put("gunId", order.getGunId());
            item.put("status", order.getStatus());
            item.put("electricity", order.getElectricity());
            item.put("amount", order.getAmount());
            item.put("duration", order.getDuration());
            item.put("startTime", order.getStartTime());
            item.put("endTime", order.getEndTime());
            item.put("createTime", order.getCreateTime());

            // 查询站点名称
            if (order.getStationId() != null) {
                Station station = stationService.getById(order.getStationId());
                item.put("stationName", station != null ? station.getName() : "未知站点");
            } else {
                item.put("stationName", "未知站点");
            }
            records.add(item);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("records", records);
        result.put("total", records.size());
        return R.ok(result);
    }

    @Operation(summary = "订单详情")
    @GetMapping("/{id}")
    public R<Order> detail(@PathVariable Long id) {
        Order order = orderService.getById(id);
        if (order == null) {
            return R.error("订单不存在");
        }
        return R.ok(order);
    }
}
