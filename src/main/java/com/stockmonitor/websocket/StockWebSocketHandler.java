package com.stockmonitor.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 股票WebSocket处理器
 *
 * 职责：
 * 1. 管理WebSocket连接（连接/断开/心跳）
 * 2. 向所有在线客户端广播股票价格更新
 * 3. 支持客户端订阅特定股票
 */
@Component
public class StockWebSocketHandler extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(StockWebSocketHandler.class);

    private final ObjectMapper objectMapper;

    /** 在线客户端会话集合 - 线程安全 */
    private static final ConcurrentHashMap<String, WebSocketSession> SESSIONS = new ConcurrentHashMap<>();

    public StockWebSocketHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        SESSIONS.put(session.getId(), session);
        log.info("📡 WebSocket连接建立: {} (当前在线: {})", session.getId(), SESSIONS.size());
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        SESSIONS.remove(session.getId());
        log.info("🔌 WebSocket连接关闭: {} (当前在线: {})", session.getId(), SESSIONS.size());
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        // 客户端可发送订阅/取消订阅指令，这里做简单日志
        log.debug("收到客户端消息: {}", message.getPayload());
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        log.error("WebSocket传输错误: {}", exception.getMessage());
        SESSIONS.remove(session.getId());
    }

    /**
     * 向所有在线客户端广播股票数据
     * @param data 要推送的数据（会被序列化为JSON）
     */
    public void broadcast(Object data) {
        if (SESSIONS.isEmpty()) return;

        try {
            String json = objectMapper.writeValueAsString(data);
            TextMessage message = new TextMessage(json);

            for (Map.Entry<String, WebSocketSession> entry : SESSIONS.entrySet()) {
                WebSocketSession session = entry.getValue();
                if (session.isOpen()) {
                    try {
                        synchronized (session) {
                            session.sendMessage(message);
                        }
                    } catch (IOException e) {
                        log.warn("推送消息失败, 移除会话: {}", session.getId());
                        SESSIONS.remove(entry.getKey());
                    }
                } else {
                    SESSIONS.remove(entry.getKey());
                }
            }
        } catch (Exception e) {
            log.error("广播序列化失败", e);
        }
    }

    /** 获取当前在线客户端数 */
    public int getOnlineCount() {
        return SESSIONS.size();
    }
}
