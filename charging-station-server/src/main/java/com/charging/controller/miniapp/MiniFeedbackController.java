package com.charging.controller.miniapp;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.charging.common.result.R;
import com.charging.entity.Feedback;
import com.charging.service.FeedbackService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@Tag(name = "小程序端 - 反馈接口")
@RestController
@RequestMapping("/miniapp/feedback")
@RequiredArgsConstructor
public class MiniFeedbackController {

    private final FeedbackService feedbackService;

    @Operation(summary = "提交故障反馈")
    @PostMapping
    public R<Void> submit(@RequestBody Map<String, String> params, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");

        Feedback feedback = new Feedback();
        feedback.setUserId(userId);
        feedback.setType(params.get("type"));
        String content = params.get("content");
        if (content == null || content.isEmpty()) {
            content = params.get("description");
        }
        feedback.setContent(content);
        feedback.setImages(params.get("images"));
        feedback.setContact(params.get("contact"));
        feedback.setStatus(0);
        feedback.setCreateTime(LocalDateTime.now());
        feedback.setUpdateTime(LocalDateTime.now());
        feedback.setDeleted(0);
        feedbackService.save(feedback);

        return R.ok();
    }

    @Operation(summary = "获取我的反馈列表")
    @GetMapping("/list")
    public R<Page<Feedback>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Page<Feedback> p = feedbackService.lambdaQuery()
                .eq(Feedback::getUserId, userId)
                .eq(Feedback::getDeleted, 0)
                .orderByDesc(Feedback::getCreateTime)
                .page(new Page<>(page, size));
        return R.ok(p);
    }
}
