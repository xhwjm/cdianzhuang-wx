package com.charging.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.charging.common.result.R;
import com.charging.entity.Feedback;
import com.charging.service.FeedbackService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "管理端 - 故障反馈")
@RestController
@RequestMapping("/admin/feedback")
@RequiredArgsConstructor
public class AdminFeedbackController {

    private final FeedbackService feedbackService;

    @Operation(summary = "反馈列表")
    @GetMapping("/list")
    public R<Page<Feedback>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status) {
        Page<Feedback> p = feedbackService.lambdaQuery()
                .eq(status != null, Feedback::getStatus, status)
                .orderByDesc(Feedback::getCreateTime)
                .page(new Page<>(page, size));
        return R.ok(p);
    }

    @Operation(summary = "回复反馈")
    @PutMapping("/{id}")
    public R<Void> reply(@PathVariable Long id, @RequestBody Map<String, String> params) {
        Feedback feedback = new Feedback();
        feedback.setId(id);
        feedback.setReply(params.get("reply"));
        feedback.setStatus(1);
        feedbackService.updateById(feedback);
        return R.ok();
    }
}
