package com.charging.controller.miniapp;

import com.charging.common.result.R;
import com.charging.entity.AiChatLog;
import com.charging.service.AiChatLogService;
import com.charging.utils.AiUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "小程序端 - AI客服接口")
@RestController
@RequestMapping("/miniapp/ai")
@RequiredArgsConstructor
public class MiniAiController {

    private final AiUtil aiUtil;
    private final AiChatLogService aiChatLogService;

    @Operation(summary = "AI客服对话")
    @PostMapping("/chat")
    public R<Map<String, String>> chat(@RequestBody Map<String, String> request, HttpServletRequest httpRequest) {
        String userMessage = request.get("message");
        String sessionId = request.get("sessionId");
        Long userId = (Long) httpRequest.getAttribute("userId");

        AiChatLog userLog = new AiChatLog();
        userLog.setUserId(userId);
        userLog.setSessionId(sessionId);
        userLog.setRole("user");
        userLog.setContent(userMessage);
        aiChatLogService.save(userLog);

        List<AiChatLog> history = aiChatLogService.lambdaQuery()
                .eq(AiChatLog::getUserId, userId)
                .eq(AiChatLog::getSessionId, sessionId)
                .orderByDesc(AiChatLog::getCreateTime)
                .last("limit 10")
                .list();

        List<Map<String, String>> messages = new ArrayList<>();
        for (AiChatLog log : history) {
            Map<String, String> msg = new HashMap<>();
            msg.put("role", log.getRole());
            msg.put("content", log.getContent());
            messages.add(msg);
        }

        String reply = aiUtil.chat(messages);

        AiChatLog aiLog = new AiChatLog();
        aiLog.setUserId(userId);
        aiLog.setSessionId(sessionId);
        aiLog.setRole("assistant");
        aiLog.setContent(reply);
        aiChatLogService.save(aiLog);

        Map<String, String> result = new HashMap<>();
        result.put("reply", reply);
        return R.ok(result);
    }
}
