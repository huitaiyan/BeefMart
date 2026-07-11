package com.yuanhaoran.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 大模型配置，从 application.properties 读取
 */
@Component
public class LLMConfig {

    /** 提供商：qwen / deepseek */
    @Value("${llm.provider:}")
    private String provider;

    /** API Key */
    @Value("${llm.api-key:}")
    private String apiKey;

    /** 模型名称，为空时使用 Provider 默认模型 */
    @Value("${llm.model:}")
    private String model;

    /** 温度参数 0-2 */
    @Value("${llm.temperature:0.7}")
    private Double temperature;

    /** 最大生成 token 数 */
    @Value("${llm.max-tokens:1000}")
    private Integer maxTokens;

    /** RAG 检索的最大商品数量 */
    @Value("${llm.max-products:10}")
    private Integer maxProducts;

    /** 连接超时（毫秒） */
    @Value("${llm.connect-timeout:10000}")
    private Integer connectTimeout;

    /** 读取超时（毫秒） */
    @Value("${llm.read-timeout:30000}")
    private Integer readTimeout;

    /**
     * 是否已配置（apiKey 不为空且 provider 有效）
     */
    public boolean isConfigured() {
        return apiKey != null && !apiKey.isEmpty()
                && LLMProvider.fromCode(provider) != null;
    }

    /**
     * 获取 Provider 枚举
     */
    public LLMProvider getLLMProvider() {
        return LLMProvider.fromCode(provider);
    }

    /**
     * 获取模型名称，未配置则返回 Provider 默认模型
     */
    public String getEffectiveModel() {
        if (model != null && !model.isEmpty()) {
            return model;
        }
        LLMProvider p = getLLMProvider();
        return p != null ? p.getDefaultModel() : "qwen-turbo";
    }

    // ---- getters ----
    public String getProvider() { return provider; }
    public String getApiKey() { return apiKey; }
    public String getModel() { return model; }
    public Double getTemperature() { return temperature; }
    public Integer getMaxTokens() { return maxTokens; }
    public Integer getMaxProducts() { return maxProducts; }
    public Integer getConnectTimeout() { return connectTimeout; }
    public Integer getReadTimeout() { return readTimeout; }
}
