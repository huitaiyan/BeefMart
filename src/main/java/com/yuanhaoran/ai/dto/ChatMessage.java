package com.yuanhaoran.ai.dto;

/**
 * 聊天消息 DTO
 */
public class ChatMessage {

    /** 角色：system / user / assistant */
    private String role;

    /** 消息内容 */
    private String content;

    public ChatMessage() {}

    public ChatMessage(String role, String content) {
        this.role = role;
        this.content = content;
    }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}
