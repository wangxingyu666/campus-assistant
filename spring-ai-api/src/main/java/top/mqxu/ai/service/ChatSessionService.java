package top.mqxu.ai.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import top.mqxu.ai.entity.ChatMessage;
import top.mqxu.ai.entity.ChatSession;
import top.mqxu.ai.mapper.ChatMessageMapper;
import top.mqxu.ai.mapper.ChatSessionMapper;
import top.wxy.starter.common.exception.BusinessException;

import java.time.LocalDateTime;

/**
 * 聊天会话服务
 *
 * @author mqxu
 */
@Service
@RequiredArgsConstructor
public class ChatSessionService {

    private final ChatSessionMapper chatSessionMapper;
    private final ChatMessageMapper chatMessageMapper;

    /**
     * 获取用户的会话列表（分页）
     */
    public Page<ChatSession> getSessionList(Long userId, Integer pageNum, Integer pageSize) {
        Page<ChatSession> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ChatSession> wrapper = new LambdaQueryWrapper<ChatSession>()
                .eq(ChatSession::getUserId, userId)
                .eq(ChatSession::getDeleted, 0)
                .orderByDesc(ChatSession::getLastMessageTime, ChatSession::getCreateTime);
        return chatSessionMapper.selectPage(page, wrapper);
    }

    /**
     * 创建会话
     */
    public ChatSession createSession(Long userId, String title, String modelName) {
        ChatSession session = new ChatSession();
        session.setUserId(userId);
        session.setTitle(title != null ? title : "新会话");
        session.setModelName(modelName != null ? modelName : "qwen-turbo");
        session.setStatus(0);
        session.setLastMessageTime(LocalDateTime.now());
        chatSessionMapper.insert(session);
        return session;
    }

    /**
     * 修改会话
     */
    public ChatSession updateSession(Long sessionId, Long userId, String title) {
        ChatSession session = chatSessionMapper.selectOne(
                new LambdaQueryWrapper<ChatSession>()
                        .eq(ChatSession::getId, sessionId)
                        .eq(ChatSession::getUserId, userId)
                        .eq(ChatSession::getDeleted, 0)
        );

        if (session == null) {
            throw new BusinessException("会话不存在");
        }

        if (title != null && !title.isEmpty()) {
            session.setTitle(title);
        }

        chatSessionMapper.updateById(session);
        return session;
    }

    /**
     * 根据聊天内容动态修改会话标题
     */
    public void updateSessionTitleByContent(Long sessionId, Long userId, String content) {
        ChatSession session = chatSessionMapper.selectOne(
                new LambdaQueryWrapper<ChatSession>()
                        .eq(ChatSession::getId, sessionId)
                        .eq(ChatSession::getUserId, userId)
                        .eq(ChatSession::getDeleted, 0)
        );

        if (session == null) {
            return;
        }

        // 如果是新会话且标题是"新会话"，则根据第一条消息内容生成标题
        if ("新会话".equals(session.getTitle())) {
            // 提取前30个字符作为标题
            String title = content.length() > 30 ? content.substring(0, 30) + "..." : content;
            session.setTitle(title);
            chatSessionMapper.updateById(session);
        }
    }

    /**
     * 获取会话详情
     */
    public ChatSessionDetail getSessionDetail(Long sessionId, Long userId) {
        ChatSession session = chatSessionMapper.selectOne(
                new LambdaQueryWrapper<ChatSession>()
                        .eq(ChatSession::getId, sessionId)
                        .eq(ChatSession::getUserId, userId)
                        .eq(ChatSession::getDeleted, 0)
        );

        if (session == null) {
            throw new BusinessException("会话不存在");
        }

        // 获取会话的所有消息
        LambdaQueryWrapper<ChatMessage> messageWrapper = new LambdaQueryWrapper<ChatMessage>()
                .eq(ChatMessage::getSessionId, sessionId)
                .eq(ChatMessage::getDeleted, 0)
                .orderByAsc(ChatMessage::getCreateTime);
        var messages = chatMessageMapper.selectList(messageWrapper);

        ChatSessionDetail detail = new ChatSessionDetail();
        detail.setSession(session);
        detail.setMessages(messages);
        detail.setMessageCount(messages.size());

        return detail;
    }

    /**
     * 删除会话（级联删除所有消息）
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteSession(Long sessionId, Long userId) {
        ChatSession session = chatSessionMapper.selectOne(
                new LambdaQueryWrapper<ChatSession>()
                        .eq(ChatSession::getId, sessionId)
                        .eq(ChatSession::getUserId, userId)
                        .eq(ChatSession::getDeleted, 0)
        );

        if (session == null) {
            throw new BusinessException("会话不存在");
        }

        // 逻辑删除会话
        chatSessionMapper.deleteById(sessionId);

        // 逻辑删除该会话的所有消息
        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<ChatMessage>()
                .eq(ChatMessage::getSessionId, sessionId);
        chatMessageMapper.delete(wrapper);
    }

    /**
     * 更新会话的最后一条消息
     */
    public void updateLastMessage(Long sessionId, String content) {
        ChatSession session = chatSessionMapper.selectById(sessionId);
        if (session != null) {
            session.setLastMessage(content);
            session.setLastMessageTime(LocalDateTime.now());
            chatSessionMapper.updateById(session);
        }
    }

    /**
     * 会话详情
     */
    public static class ChatSessionDetail {
        private ChatSession session;
        private java.util.List<ChatMessage> messages;
        private Integer messageCount;

        // Getters and Setters
        public ChatSession getSession() {
            return session;
        }

        public void setSession(ChatSession session) {
            this.session = session;
        }

        public java.util.List<ChatMessage> getMessages() {
            return messages;
        }

        public void setMessages(java.util.List<ChatMessage> messages) {
            this.messages = messages;
        }

        public Integer getMessageCount() {
            return messageCount;
        }

        public void setMessageCount(Integer messageCount) {
            this.messageCount = messageCount;
        }
    }
}

