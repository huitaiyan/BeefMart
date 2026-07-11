package com.yuanhaoran.ai.dto;

import java.util.List;

/**
 * 大模型 Chat Completion 请求 DTO
 * 兼容 OpenAI Chat Completions API 格式（通义千问、DeepSeek 均支持）
 */
public class ChatCompletionRequest {

    /** 模型名称，如 qwen-turbo、deepseek-chat */
    private String model;

    /** 消息列表 */
    private List<ChatMessage> messages;

    /** 温度参数，控制随机性 0-2，默认 0.7 */
    private Double temperature;

    /** 最大生成 token 数 */
    private Integer maxTokens;

    /** 是否流式输出（本实现固定 false） */
    private Boolean stream = false;

    public ChatCompletionRequest() {}

    public ChatCompletionRequest(String model, List<ChatMessage> messages, Double temperature, Integer maxTokens) {
        this.model = model;
        this.messages = messages;
        this.temperature = temperature;
        this.maxTokens = maxTokens;
    }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public List<ChatMessage> getMessages() { return messages; }
    public void setMessages(List<ChatMessage> messages) { this.messages = messages; }
    public Double getTemperature() { return temperature; }
    public void setTemperature(Double temperature) { this.temperature = temperature; }
    public Integer getMaxTokens() { return maxTokens; }
    public void setMaxTokens(Integer maxTokens) { this.maxTokens = maxTokens; }
    public Boolean getStream() { return stream; }
    public void setStream(Boolean stream) { this.stream = stream; }
}
