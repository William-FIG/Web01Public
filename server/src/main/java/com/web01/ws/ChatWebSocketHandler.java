package com.web01.ws;

import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ChatWebSocketHandler extends TextWebSocketHandler {
    // 按论坛ID分组管理会话和消息历史
    private static final Map<String, CopyOnWriteArraySet<WebSocketSession>> forumSessions = new ConcurrentHashMap<>();
    private static final Map<String, List<String>> forumHistoryMessages = new ConcurrentHashMap<>();
    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        // 从路径中提取论坛ID
        String forumId = extractForumId(session);
        System.out.println("=== WebSocket连接建立 ===");
        System.out.println("新用户连接，论坛ID: " + forumId);
        System.out.println("会话ID: " + session.getId());
        System.out.println("远程地址: " + session.getRemoteAddress());
        System.out.println("本地地址: " + session.getLocalAddress());
        //System.out.println("协议: " + session.getProtocol());
        System.out.println("握手请求URI: " + session.getUri());
        
        if (forumId == null) {
            System.err.println("无法提取论坛ID，关闭连接");
            session.close();
            return;
        }
        
        // 为论坛创建会话集合（如果不存在）
        forumSessions.computeIfAbsent(forumId, k -> new CopyOnWriteArraySet<>()).add(session);
        System.out.println("论坛 " + forumId + " 当前连接数: " + forumSessions.get(forumId).size());
        
        // 获取该论坛的历史消息
        List<String> historyMessages = forumHistoryMessages.computeIfAbsent(forumId, k -> new CopyOnWriteArrayList<>());
        System.out.println("论坛 " + forumId + " 历史消息数: " + historyMessages.size());
        
        // 新用户连接时，推送历史消息
        for (String msg : historyMessages) {
            session.sendMessage(new TextMessage(msg));
        }
        
        System.out.println("=== WebSocket连接建立完成 ===");
    }

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String forumId = extractForumId(session);
        if (forumId == null) {
            System.err.println("处理消息时无法提取论坛ID");
            return;
        }
        
        String payload = message.getPayload();
        System.out.println("收到论坛 " + forumId + " 的消息: " + payload);
        
        try {
            Map<String, Object> msgMap = objectMapper.readValue(payload, Map.class);
            // 检查是否为清空指令
            if ("clear".equals(msgMap.get("type")) && "admin".equals(msgMap.get("username"))) {
                // 清空该论坛的历史消息
                forumHistoryMessages.get(forumId).clear();
                System.out.println("管理员清空论坛 " + forumId + " 的消息");
                
                // 广播清空指令到该论坛的所有用户
                Map<String, Object> clearMap = new java.util.HashMap<>();
                clearMap.put("type", "clear");
                String clearMsg = objectMapper.writeValueAsString(clearMap);
                
                CopyOnWriteArraySet<WebSocketSession> sessions = forumSessions.get(forumId);
                if (sessions != null) {
                    for (WebSocketSession s : sessions) {
                        if (s.isOpen()) {
                            s.sendMessage(new TextMessage(clearMsg));
                        }
                    }
                }
                return;
            }
        } catch (Exception ignore) {}
        
        // 普通消息
        List<String> historyMessages = forumHistoryMessages.get(forumId);
        historyMessages.add(payload);
        if (historyMessages.size() > 100) {
            historyMessages.remove(0);
        }
        System.out.println("论坛 " + forumId + " 保存消息，当前历史消息数: " + historyMessages.size());
        
        // 广播消息到该论坛的所有用户
        CopyOnWriteArraySet<WebSocketSession> sessions = forumSessions.get(forumId);
        if (sessions != null) {
            System.out.println("广播消息到论坛 " + forumId + " 的 " + sessions.size() + " 个用户");
            for (WebSocketSession s : sessions) {
                if (s.isOpen()) {
                    s.sendMessage(message);
                }
            }
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String forumId = extractForumId(session);
        if (forumId != null) {
            CopyOnWriteArraySet<WebSocketSession> sessions = forumSessions.get(forumId);
            if (sessions != null) {
                sessions.remove(session);
                System.out.println("用户断开连接，论坛 " + forumId + " 当前连接数: " + sessions.size());
                
                // 只清理会话，不清空历史消息
                if (sessions.isEmpty()) {
                    forumSessions.remove(forumId);
                    System.out.println("论坛 " + forumId + " 没有活跃连接，清理会话组");
                    // 不清空历史消息，让消息持久保存
                    // forumHistoryMessages.remove(forumId);
                }
            }
        }
    }
    
    private String extractForumId(WebSocketSession session) {
        try {
            String path = session.getUri().getPath();
            System.out.println("WebSocket连接路径: " + path);
            
            // 从路径 /ws/chat/{forumId} 中提取forumId
            String[] parts = path.split("/");
            System.out.println("路径分割结果: " + java.util.Arrays.toString(parts));
            
            if (parts.length >= 4) {
                String forumId = parts[3];
                System.out.println("提取的论坛ID: " + forumId);
                return forumId;
            }
        } catch (Exception e) {
            System.err.println("提取论坛ID时出错: " + e.getMessage());
        }
        return null;
    }
}