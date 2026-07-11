package com.yuanhaoran.ai.impl;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.google.gson.Gson;
import com.yuanhaoran.ai.LLMConfig;
import com.yuanhaoran.ai.LLMProvider;
import com.yuanhaoran.ai.dto.ChatCompletionRequest;
import com.yuanhaoran.ai.dto.ChatCompletionResponse;
import com.yuanhaoran.ai.dto.ChatMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 大模型调用实现
 * 支持通义千问、DeepSeek、智谱（均兼容 OpenAI Chat Completions 格式）
 */
@Service
public class LLMServiceImpl {

    private static final Logger log = LoggerFactory.getLogger(LLMServiceImpl.class);

    @Autowired
    private LLMConfig llmConfig;

    private final Gson gson = new Gson();

    /**
     * 调用大模型聊天（无历史）
     * @param systemPrompt 系统提示词
     * @param userMessage 用户消息
     * @return AI 回复文本，失败返回 null
     */
    public String chat(String systemPrompt, String userMessage) {
        return chat(systemPrompt, userMessage, null);
    }

    /**
     * 调用大模型聊天（带对话历史）
     * @param systemPrompt 系统提示词
     * @param userMessage 用户消息
     * @param history 历史消息列表（可为 null）
     * @return AI 回复文本，失败返回 null
     */
    public String chat(String systemPrompt, String userMessage, List<ChatMessage> history) {
        if (!llmConfig.isConfigured()) {
            return null;
        }

        LLMProvider provider = llmConfig.getLLMProvider();
        if (provider == null) {
            return null;
        }

        try {
            // 构建消息列表
            List<ChatMessage> messages = new ArrayList<>();

            // 系统提示词
            if (systemPrompt != null && !systemPrompt.isEmpty()) {
                messages.add(new ChatMessage("system", systemPrompt));
            }

            // 历史消息
            if (history != null) {
                messages.addAll(history);
            }

            // 用户消息
            messages.add(new ChatMessage("user", userMessage));

            // 构建请求
            ChatCompletionRequest request = new ChatCompletionRequest();
            request.setModel(llmConfig.getEffectiveModel());
            request.setMessages(messages);
            request.setTemperature(llmConfig.getTemperature());
            request.setMaxTokens(llmConfig.getMaxTokens());
            request.setStream(false);

            String requestBody = gson.toJson(request);

            // 发送 HTTP 请求（connection timeout + read timeout）
            HttpResponse response = HttpRequest.post(provider.getChatEndpoint())
                    .header("Authorization", "Bearer " + llmConfig.getApiKey())
                    .header("Content-Type", "application/json")
                    .body(requestBody)
                    .timeout(llmConfig.getConnectTimeout())
                    .setReadTimeout(llmConfig.getReadTimeout())
                    .execute();

            if (response.getStatus() == 200) {
                String body = response.body();
                if (body == null || body.isEmpty()) {
                    log.warn("LLM API 返回空响应体");
                    return null;
                }
                ChatCompletionResponse chatResponse = gson.fromJson(body, ChatCompletionResponse.class);
                if (chatResponse != null) {
                    String content = chatResponse.getFirstContent();
                    if (content != null && !content.isEmpty()) {
                        return content.trim();
                    }
                }
                log.warn("LLM 返回内容为空");
                return null;
            }

            // 非 200 响应
            log.warn("LLM API 调用失败: provider={}, status={}, body={}",
                    provider.getCode(), response.getStatus(), response.body());
            return null;

        } catch (Exception e) {
            log.error("LLM API 调用异常: provider={}", provider.getCode(), e);
            return null;
        }
    }
}
