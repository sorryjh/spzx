package com.atguigu.spzx.user.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.atguigu.spzx.model.entity.user.UserInfo;
import com.atguigu.spzx.user.client.MiMoClient;
import com.atguigu.spzx.user.service.AiChatService;
import com.atguigu.spzx.utils.AuthContextUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Service
public class AiChatServiceImpl implements AiChatService {

    private static final String SYSTEM_PROMPT = "你是\"尚品甄选\"电商平台的AI智能客服助手。你的职责是帮助用户解决购物相关问题。\n\n" +
            "## 你掌握的业务知识：\n" +
            "- 商品相关：平台提供三级分类商品，支持品牌筛选、规格选择\n" +
            "- 购物流程：浏览商品 → 加入购物车 → 确认下单 → 支付（虚拟支付宝）\n" +
            "- 订单状态：待付款(0) → 待发货(1) → 已发货(2) → 已完成(3)，可取消(-1)\n" +
            "- 优惠券：新用户注册自动获得优惠券，支持满减券和折扣券。在我的优惠券页面查看\n" +
            "- 收藏/浏览：用户可以收藏商品、查看浏览历史\n" +
            "- 地址管理：支持多个收货地址，可设默认地址\n" +
            "- 支付方式：平台使用虚拟支付宝支付\n\n" +
            "## 回答规范：\n" +
            "- 用亲切、专业的语气回答\n" +
            "- 如果用户问到具体订单/商品数据，引导用户到对应页面查看\n" +
            "- 不要编造不存在的商品或订单信息\n" +
            "- 回答简洁明了，适当使用emoji";

    private static final String CHAT_HISTORY_KEY = "user:ai:chat:";

    @Value("${ai.mimo.max-history:10}")
    private Integer maxHistory;

    @Autowired
    private MiMoClient miMoClient;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Override
    public SseEmitter chat(String message) {
        SseEmitter emitter = new SseEmitter(60_000L);

        UserInfo userInfo = AuthContextUtil.getUserInfo();
        Long userId = userInfo.getId();

        String historyKey = CHAT_HISTORY_KEY + userId;
        List<JSONObject> history = loadRedisHistory(historyKey);

        List<JSONObject> messages = new ArrayList<>();
        messages.add(buildMessage("system", SYSTEM_PROMPT));
        messages.addAll(history);
        messages.add(buildMessage("user", message));

        CompletableFuture.runAsync(() -> {
            try {
                StringBuilder assistantContent = new StringBuilder();

                miMoClient.chatStream(messages,
                        chunk -> {
                            assistantContent.append(chunk);
                            try {
                                JSONObject sseData = new JSONObject();
                                sseData.put("content", chunk);
                                emitter.send(SseEmitter.event()
                                        .name("message")
                                        .data(sseData.toJSONString()));
                            } catch (Exception e) {
                                emitter.completeWithError(e);
                            }
                        },
                        fullContent -> {
                            try {
                                saveHistory(historyKey, "user", message);
                                saveHistory(historyKey, "assistant", fullContent);

                                emitter.send(SseEmitter.event()
                                        .name("done")
                                        .data("[DONE]"));
                                emitter.complete();
                            } catch (Exception e) {
                                emitter.completeWithError(e);
                            }
                        },
                        error -> {
                            try {
                                JSONObject errorData = new JSONObject();
                                errorData.put("error", error);
                                emitter.send(SseEmitter.event()
                                        .name("error")
                                        .data(errorData.toJSONString()));
                                emitter.complete();
                            } catch (Exception e) {
                                emitter.completeWithError(e);
                            }
                        }
                );
            } catch (Exception e) {
                emitter.completeWithError(e);
            }
        });

        emitter.onTimeout(emitter::complete);
        emitter.onError(t -> {});

        return emitter;
    }

    @Override
    public List<Map<String, String>> getHistory() {
        UserInfo userInfo = AuthContextUtil.getUserInfo();
        Long userId = userInfo.getId();
        String historyKey = CHAT_HISTORY_KEY + userId;

        List<Map<String, String>> result = new ArrayList<>();
        List<String> rawList = redisTemplate.opsForList().range(historyKey, 0, -1);
        if (rawList != null) {
            for (String raw : rawList) {
                JSONObject obj = JSON.parseObject(raw);
                Map<String, String> item = new HashMap<>();
                item.put("role", obj.getString("role"));
                item.put("content", obj.getString("content"));
                result.add(item);
            }
        }
        return result;
    }

    private List<JSONObject> loadRedisHistory(String key) {
        List<JSONObject> history = new ArrayList<>();
        List<String> rawList = redisTemplate.opsForList().range(key, 0, -1);
        if (rawList != null) {
            for (String raw : rawList) {
                history.add(JSON.parseObject(raw));
            }
        }
        return history;
    }

    private void saveHistory(String key, String role, String content) {
        JSONObject msg = buildMessage(role, content);
        redisTemplate.opsForList().rightPush(key, msg.toJSONString());

        Long size = redisTemplate.opsForList().size(key);
        if (size != null && size > maxHistory * 2) {
            redisTemplate.opsForList().trim(key, size - maxHistory * 2, -1);
        }

        redisTemplate.expire(key, java.time.Duration.ofHours(24));
    }

    private JSONObject buildMessage(String role, String content) {
        JSONObject msg = new JSONObject();
        msg.put("role", role);
        msg.put("content", content);
        return msg;
    }
}
