package com.atguigu.spzx.user.controller;

import com.atguigu.spzx.user.service.AiChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.Map;

@Tag(name = "AI智能客服接口")
@RestController
@RequestMapping("api/user/ai")
public class AiChatController {

    @Autowired
    private AiChatService aiChatService;

    @Operation(summary = "AI对话（SSE流式）")
    @GetMapping(value = "auth/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter chat(@RequestParam String message) {
        return aiChatService.chat(message);
    }

    @Operation(summary = "获取对话历史")
    @GetMapping("auth/history")
    public List<Map<String, String>> getHistory() {
        return aiChatService.getHistory();
    }
}
