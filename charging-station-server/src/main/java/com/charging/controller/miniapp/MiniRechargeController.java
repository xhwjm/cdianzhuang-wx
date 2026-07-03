package com.charging.controller.miniapp;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.charging.common.result.R;
import com.charging.entity.RechargeRecord;
import com.charging.entity.User;
import com.charging.service.RechargeRecordService;
import com.charging.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Tag(name = "小程序端 - 充值接口")
@RestController
@RequestMapping("/miniapp/recharge")
@RequiredArgsConstructor
public class MiniRechargeController {

    private final RechargeRecordService rechargeRecordService;
    private final UserService userService;

    @Operation(summary = "创建充值记录")
    @PostMapping
    public R<Void> recharge(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        BigDecimal amount = new BigDecimal(params.get("amount").toString());
        String payType = (String) params.get("payType");

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return R.error("充值金额必须大于0");
        }

        // 创建充值记录
        RechargeRecord record = new RechargeRecord();
        record.setUserId(userId);
        record.setAmount(amount);
        record.setPayType(payType);
        record.setTransactionId("TXN" + System.currentTimeMillis());
        record.setStatus(1);
        record.setCreateTime(LocalDateTime.now());
        rechargeRecordService.save(record);

        // 更新用户余额
        User user = userService.getById(userId);
        if (user != null) {
            BigDecimal newBalance = user.getBalance() != null
                    ? user.getBalance().add(amount)
                    : amount;
            user.setBalance(newBalance);
            userService.updateById(user);
        }

        return R.ok();
    }

    @Operation(summary = "获取充值记录列表")
    @GetMapping("/list")
    public R<Page<RechargeRecord>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Page<RechargeRecord> p = rechargeRecordService.lambdaQuery()
                .eq(RechargeRecord::getUserId, userId)
                .orderByDesc(RechargeRecord::getCreateTime)
                .page(new Page<>(page, size));
        return R.ok(p);
    }
}
