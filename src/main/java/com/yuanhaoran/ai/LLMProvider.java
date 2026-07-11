package com.yuanhaoran.ai;

/**
 * 支持的大模型提供商
 */
public enum LLMProvider {

    /** 通义千问（阿里云） */
    QWEN("qwen", "https://dashscope.aliyuncs.com/compatible-mode/v1", "qwen-turbo"),

    /** DeepSeek */
    DEEPSEEK("deepseek", "https://api.deepseek.com", "deepseek-chat"),

    /** 智谱 GLM */
    ZHIPU("zhipu", "https://open.bigmodel.cn/api/paas/v4", "glm-4-flash");

    private final String code;
    private final String baseUrl;
    private final String defaultModel;

    LLMProvider(String code, String baseUrl, String defaultModel) {
        this.code = code;
        this.baseUrl = baseUrl;
        this.defaultModel = defaultModel;
    }

    public String getCode() { return code; }
    public String getBaseUrl() { return baseUrl; }
    public String getDefaultModel() { return defaultModel; }

    /** 获取 Chat Completions 完整 URL */
    public String getChatEndpoint() {
        return this.baseUrl + "/chat/completions";
    }

    /**
     * 根据 code 查找 Provider，找不到返回 null
     */
    public static LLMProvider fromCode(String code) {
        for (LLMProvider p : values()) {
            if (p.code.equalsIgnoreCase(code)) {
                return p;
            }
        }
        return null;
    }
}
