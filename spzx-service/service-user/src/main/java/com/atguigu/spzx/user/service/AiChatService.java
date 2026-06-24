package com.atguigu.spzx.user.service;

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.Map;

public interface AiChatService {

    SseEmitter chat(String message);

    List<Map<String, String>> getHistory();
}
