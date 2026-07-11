package com.yuanhaoran.ai;

import cn.hutool.core.io.IoUtil;
import cn.hutool.core.io.resource.ResourceUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Prompt 模板加载器，从 resources/prompts/ 目录加载模板文件
 */
@Component
public class PromptLoader {

    private static final Logger log = LoggerFactory.getLogger(PromptLoader.class);
    private static final String PROMPTS_DIR = "prompts/";

    /**
     * 加载 prompt 模板文件
     * @param fileName 文件名，如 "customer-service-system.txt"
     * @return 模板内容，文件不存在返回空字符串
     */
    public String loadTemplate(String fileName) {
        try (InputStream in = ResourceUtil.getStream(PROMPTS_DIR + fileName)) {
            if (in == null) {
                log.warn("Prompt 模板文件未找到: {}", fileName);
                return "";
            }
            return IoUtil.read(in, StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.warn("Prompt 模板文件读取失败: {}", fileName, e);
            return "";
        }
    }

    /**
     * 加载知识库 JSON 文件
     * @return 知识库 JSON 字符串
     */
    public String loadKnowledgeBase() {
        return loadTemplate("platform-knowledge.json");
    }

    /**
     * 加载客服系统提示词
     */
    public String loadCustomerServicePrompt() {
        return loadTemplate("customer-service-system.txt");
    }

    /**
     * 加载商品上下文模板
     */
    public String loadProductContextTemplate() {
        return loadTemplate("product-context.txt");
    }
}
