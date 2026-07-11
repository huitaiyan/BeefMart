package com.yuanhaoran.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yuanhaoran.utils.JWTUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 通知 WebSocket 处理器
 * 连接地址：/ws/notification?token=xxx
 * 通过 token 识别用户，支持按用户推送
 */
@Slf4j
@Component
public class NotificationWebSocketHandler extends TextWebSocketHandler {

    /** userId -> WebSocketSession 映射 */
    private final Map<Long, WebSocketSession> userSessions = new ConcurrentHashMap<>();

    /** sessionId -> userId 映射，用于断开时清理 */
    private final Map<String, Long> sessionUserMap = new ConcurrentHashMap<>();

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private JWTUtil jwtUtil;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        Long userId = extractUserId(session);
        if (userId == null) {
            session.close(CloseStatus.NOT_ACCEPTABLE);
            return;
        }

        // 如果该用户已有旧连接，关闭旧的
        WebSocketSession oldSession = userSessions.get(userId);
        if (oldSession != null && oldSession.isOpen()) {
            oldSession.close(CloseStatus.SESSION_NOT_RELIABLE);
        }

        userSessions.put(userId, session);
        sessionUserMap.put(session.getId(), userId);
        log.info("WebSocket 连接建立: userId={}, sessionId={}", userId, session.getId());

        // 发送连接成功消息
        sendMessage(session, createMessage("connected", "连接成功", null));
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        // 客户端发送心跳或消息，回复 pong
        String payload = message.getPayload();
        if ("ping".equals(payload)) {
            session.sendMessage(new TextMessage("pong"));
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        Long userId = sessionUserMap.remove(session.getId());
        if (userId != null) {
            userSessions.remove(userId);
        }
        log.info("WebSocket 连接关闭: userId={}, sessionId={}, status={}", userId, session.getId(), status);
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        log.error("WebSocket 传输错误: sessionId={}, error={}", session.getId(), exception.getMessage());
        if (session.isOpen()) {
            session.close(CloseStatus.SERVER_ERROR);
        }
    }

    /**
     * 向指定用户推送消息
     */
    public void sendToUser(Long userId, String type, String title, Object data) {
        WebSocketSession session = userSessions.get(userId);
        if (session != null && session.isOpen()) {
            try {
                String msg = createMessage(type, title, data);
                sendMessage(session, msg);
            } catch (Exception e) {
                log.error("推送消息给用户失败: userId={}, error={}", userId, e.getMessage());
            }
        }
    }

    /**
     * 向所有在线用户广播消息
     */
    public void broadcast(String type, String title, Object data) {
        String msg = createMessage(type, title, data);
        for (Map.Entry<Long, WebSocketSession> entry : userSessions.entrySet()) {
            WebSocketSession session = entry.getValue();
            if (session.isOpen()) {
                try {
                    sendMessage(session, msg);
                } catch (Exception e) {
                    log.error("广播消息失败: userId={}, error={}", entry.getKey(), e.getMessage());
                }
            }
        }
    }

    /**
     * 获取当前在线用户数
     */
    public int getOnlineCount() {
        return userSessions.size();
    }

    private void sendMessage(WebSocketSession session, String message) throws IOException {
        synchronized (session) {
            if (session.isOpen()) {
                session.sendMessage(new TextMessage(message));
            }
        }
    }

    private String createMessage(String type, String title, Object data) {
        try {
            Map<String, Object> msg = new ConcurrentHashMap<>();
            msg.put("type", type);
            msg.put("title", title);
            msg.put("data", data);
            msg.put("timestamp", System.currentTimeMillis());
            return objectMapper.writeValueAsString(msg);
        } catch (Exception e) {
            return "{\"type\":\"" + type + "\",\"title\":\"" + title + "\",\"timestamp\":" + System.currentTimeMillis() + "}";
        }
    }

    /**
     * 从 WebSocket 连接参数中提取 userId
     * 连接地址格式：/ws/notification?token=xxx
     * 通过 JWT token 解析出 userId
     */
    private Long extractUserId(WebSocketSession session) {
        try {
            String query = session.getUri().getQuery();
            if (query == null) return null;

            String token = null;
            for (String param : query.split("&")) {
                String[] kv = param.split("=", 2);
                if ("token".equals(kv[0]) && kv.length == 2) {
                    token = kv[1];
                    break;
                }
            }

            if (token == null || token.isEmpty()) return null;

            // 使用 JWT 工具类解析 token
            return jwtUtil.getUserIdFromToken(token);
        } catch (Exception e) {
            log.warn("从 WebSocket 连接提取 userId 失败: {}", e.getMessage());
            return null;
        }
    }
}
