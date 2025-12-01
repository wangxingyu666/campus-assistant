package top.mqxu.ai.service;

import com.alibaba.cloud.ai.dashscope.api.DashScopeApi;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import com.alibaba.cloud.ai.dashscope.chat.MessageFormat;
import com.alibaba.cloud.ai.dashscope.common.DashScopeApiConstants;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.content.Media;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.MimeTypeUtils;
import reactor.core.publisher.Flux;
import top.mqxu.ai.entity.ChatMessage;
import top.mqxu.ai.entity.ChatSession;
import top.mqxu.ai.mapper.ChatMessageMapper;
import top.mqxu.ai.mapper.ChatSessionMapper;
import top.wxy.starter.common.exception.BusinessException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 聊天消息服务
 *
 * @author mqxu
 */
@Service
@RequiredArgsConstructor
public class ChatMessageService {

    private final ChatMessageMapper chatMessageMapper;
    private final ChatSessionMapper chatSessionMapper;
    private final ChatClient dashScopeChatClient;
    private final DashScopeChatOptions dashScopeChatOptions;
    private final ChatSessionService chatSessionService;

    /**
     * 默认提问提示词格式（来自原提问接口）
     */
    private static final String DEFAULT_QUESTION_PROMPT = """
            你是一个专业的编程导师,请回答学生问题。
            学生问题:
            %s
            请给出详细且易懂的解答,并举例说明。
            """;

    /**
     * 发送消息
     */
    @Transactional(rollbackFor = Exception.class)
    public Flux<String> sendMessage(SendMessageRequest request) {
        Long userId = request.getUserId();
        Long sessionId = request.getSessionId();
        String content = request.getContent();
        String modelName = request.getModelName();
        Boolean webSearch = request.getWebSearch();
        Boolean deepThinking = request.getDeepThinking();
        Boolean longThinking = request.getLongThinking();

        // 获取或创建会话
        ChatSession session;
        Long finalSessionId;
        if (sessionId == null) {
            // 如果没有指定会话ID，创建新会话
            session = chatSessionService.createSession(userId, null, modelName);
            finalSessionId = session.getId();
        } else {
            // 如果指定了会话ID，验证会话是否存在
            session = chatSessionMapper.selectOne(
                    new LambdaQueryWrapper<ChatSession>()
                            .eq(ChatSession::getId, sessionId)
                            .eq(ChatSession::getUserId, userId)
                            .eq(ChatSession::getDeleted, 0)
            );

            // 如果会话不存在，创建新会话
            if (session == null) {
                session = chatSessionService.createSession(userId, null, modelName);
                finalSessionId = session.getId();
            } else {
                finalSessionId = sessionId;
            }
        }

        // 保存用户消息
        ChatMessage userMessage = new ChatMessage();
        userMessage.setSessionId(finalSessionId);
        userMessage.setUserId(userId);
        userMessage.setRole("user");
        userMessage.setContent(content);
        userMessage.setModelName(modelName);
        userMessage.setWebSearch(webSearch != null && webSearch);
        userMessage.setStatus(1); // 完成
        chatMessageMapper.insert(userMessage);

        // 更新会话标题（如果是第一条消息）
        chatSessionService.updateSessionTitleByContent(finalSessionId, userId, content);

        // 更新会话的最后一条消息
        chatSessionService.updateLastMessage(finalSessionId, content);

        // 检查是否有图片附件（图片分析功能）
        List<String> attachments = request.getAttachments();
        List<String> imageUrls = extractImageUrls(attachments);
        boolean hasImages = imageUrls != null && !imageUrls.isEmpty();

        // 构建历史消息上下文
        List<ChatMessage> historyMessages = chatMessageMapper.selectList(
                new LambdaQueryWrapper<ChatMessage>()
                        .eq(ChatMessage::getSessionId, finalSessionId)
                        .eq(ChatMessage::getDeleted, 0)
                        .orderByAsc(ChatMessage::getCreateTime)
                        .last("LIMIT 20") // 只取最近20条消息作为上下文
        );

        // 构建提示词（使用原提问接口的提示词格式）
        String prompt = buildPrompt(content, historyMessages, deepThinking, longThinking);

        // 设置模型
        String finalModelName = modelName != null && !modelName.isEmpty() ? modelName : session.getModelName();
        if (hasImages) {
            // 如果有图片，使用多模态模型
            dashScopeChatOptions.setModel("qwen-vl-max-latest");
            dashScopeChatOptions.setMultiModel(true);
            dashScopeChatOptions.setVlHighResolutionImages(true);
        } else {
            // 普通文本对话，使用指定模型或默认模型
            dashScopeChatOptions.setModel(finalModelName);
            dashScopeChatOptions.setMultiModel(false);
        }

        // 配置联网搜索
        if (webSearch != null && webSearch) {
            var searchOptions = DashScopeApi.SearchOptions.builder()
                    .forcedSearch(true)
                    .enableSource(true)
                    .searchStrategy("pro")
                    .enableCitation(true)
                    .citationFormat("[<number>]")
                    .build();
            dashScopeChatOptions.setSearchOptions(searchOptions);
        } else {
            dashScopeChatOptions.setSearchOptions(null);
        }

        // 创建助手消息记录
        ChatMessage assistantMessage = new ChatMessage();
        assistantMessage.setSessionId(finalSessionId);
        assistantMessage.setUserId(userId);
        assistantMessage.setRole("assistant");
        assistantMessage.setContent(""); // 初始为空字符串，流式响应完成后更新
        assistantMessage.setModelName(finalModelName);
        assistantMessage.setWebSearch(webSearch != null && webSearch);
        assistantMessage.setHasThinking(deepThinking != null && deepThinking);
        assistantMessage.setStatus(0); // 发送中
        chatMessageMapper.insert(assistantMessage);

        // 流式调用AI
        Flux<String> responseStream;
        if (hasImages) {
            // 图片分析模式
            responseStream = callImageAnalysis(prompt, imageUrls);
        } else {
            // 普通文本对话模式
            responseStream = dashScopeChatClient.prompt(prompt).stream().content();
        }

        // 收集完整响应
        StringBuilder fullResponse = new StringBuilder();
        Long assistantMessageId = assistantMessage.getId();

        return responseStream
                .doOnNext(chunk -> {
                    synchronized (fullResponse) {
                        fullResponse.append(chunk);
                    }
                })
                .doOnComplete(() -> {
                    try {
                        String response;
                        synchronized (fullResponse) {
                            response = fullResponse.toString();
                        }
                        // 更新助手消息
                        ChatMessage updateMessage = new ChatMessage();
                        updateMessage.setId(assistantMessageId);
                        updateMessage.setContent(response);
                        updateMessage.setStatus(1); // 完成
                        updateMessage.setTokens(estimateTokens(response));
                        chatMessageMapper.updateById(updateMessage);

                        // 更新会话的最后一条消息
                        chatSessionService.updateLastMessage(finalSessionId, response);
                    } catch (Exception ignored) {
                    }
                })
                .doOnError(error -> {
                    try {
                        ChatMessage updateMessage = new ChatMessage();
                        updateMessage.setId(assistantMessageId);
                        updateMessage.setStatus(2); // 失败
                        updateMessage.setContent("消息发送失败：" + (error.getMessage() != null ? error.getMessage() : "未知错误"));
                        chatMessageMapper.updateById(updateMessage);
                    } catch (Exception ignored) {
                    }
                });
    }

    /**
     * 构建提示词（整合原提问接口的提示词格式）
     */
    private String buildPrompt(String content, List<ChatMessage> historyMessages, Boolean deepThinking, Boolean longThinking) {
        StringBuilder prompt = new StringBuilder();

        // 如果启用深度思考或长思考
        if (Boolean.TRUE.equals(deepThinking) || Boolean.TRUE.equals(longThinking)) {
            prompt.append("请仔细思考这个问题，给出详细且深入的回答。\n\n");
        }

        // 添加历史消息上下文（如果有）
        if (historyMessages != null && !historyMessages.isEmpty()) {
            prompt.append("以下是之前的对话历史：\n");
            for (ChatMessage msg : historyMessages) {
                if ("user".equals(msg.getRole())) {
                    prompt.append("用户: ").append(msg.getContent()).append("\n");
                } else if ("assistant".equals(msg.getRole())) {
                    prompt.append("助手: ").append(msg.getContent()).append("\n");
                }
            }
            prompt.append("\n");
        }

        // 使用原提问接口的提示词格式
        if (historyMessages == null || historyMessages.isEmpty()) {
            // 如果是新对话，使用原提问接口的格式
            prompt.append(DEFAULT_QUESTION_PROMPT.formatted(content));
        } else {
            // 如果有历史消息，使用对话格式
            prompt.append("用户问题: ").append(content);
        }

        return prompt.toString();
    }

    /**
     * 从附件列表中提取图片URL
     */
    private List<String> extractImageUrls(List<String> attachments) {
        if (attachments == null || attachments.isEmpty()) {
            return null;
        }
        // 简单判断：如果URL包含图片扩展名，认为是图片
        return attachments.stream()
                .filter(url -> url != null && (
                        url.toLowerCase().endsWith(".jpg") ||
                        url.toLowerCase().endsWith(".jpeg") ||
                        url.toLowerCase().endsWith(".png") ||
                        url.toLowerCase().endsWith(".gif") ||
                        url.toLowerCase().endsWith(".webp") ||
                        url.toLowerCase().contains("image") ||
                        url.toLowerCase().contains("img")
                ))
                .collect(Collectors.toList());
    }

    /**
     * 调用图片分析功能（整合原提问接口的图片分析功能）
     */
    private Flux<String> callImageAnalysis(String prompt, List<String> imageUrls) {
        try {
            // 创建媒体列表
            List<Media> mediaList = new ArrayList<>();
            for (String imageUrl : imageUrls) {
                try {
                    mediaList.add(new Media(MimeTypeUtils.IMAGE_JPEG, new URI(imageUrl)));
                } catch (URISyntaxException e) {
                    throw new BusinessException("图片URL格式错误: " + imageUrl);
                }
            }

            // 创建包含图片的用户消息
            var message = UserMessage.builder().text(prompt).media(mediaList).build();
            // 设置消息格式为图片
            message.getMetadata().put(DashScopeApiConstants.MESSAGE_FORMAT, MessageFormat.IMAGE);
            
            // 创建Prompt
            Prompt chatPrompt = new Prompt(message, dashScopeChatOptions);
            
            // 调用模型进行图片分析
            return dashScopeChatClient.prompt(chatPrompt).stream().content();
        } catch (Exception e) {
            throw new BusinessException("图片分析失败: " + e.getMessage());
        }
    }

    /**
     * 估算Token数量（简化版本，实际可以使用专门的库）
     */
    private Integer estimateTokens(String text) {
        // 简化处理：中文字符按2个token计算，英文单词按1.3个token计算
        int chineseChars = (int) text.chars().filter(ch -> ch >= 0x4E00 && ch <= 0x9FFF).count();
        int otherChars = text.length() - chineseChars;
        return (int) (chineseChars * 2 + otherChars * 1.3);
    }

    /**
     * 发送消息请求
     */
    public static class SendMessageRequest {
        private Long userId;
        private Long sessionId;
        private String content;
        private String modelName;
        private Boolean webSearch;
        private Boolean deepThinking;
        private Boolean longThinking;
        private List<String> attachments; // 附件列表（URL）

        // Getters and Setters
        public Long getUserId() {
            return userId;
        }

        public void setUserId(Long userId) {
            this.userId = userId;
        }

        public Long getSessionId() {
            return sessionId;
        }

        public void setSessionId(Long sessionId) {
            this.sessionId = sessionId;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }

        public String getModelName() {
            return modelName;
        }

        public void setModelName(String modelName) {
            this.modelName = modelName;
        }

        public Boolean getWebSearch() {
            return webSearch;
        }

        public void setWebSearch(Boolean webSearch) {
            this.webSearch = webSearch;
        }

        public Boolean getDeepThinking() {
            return deepThinking;
        }

        public void setDeepThinking(Boolean deepThinking) {
            this.deepThinking = deepThinking;
        }

        public Boolean getLongThinking() {
            return longThinking;
        }

        public void setLongThinking(Boolean longThinking) {
            this.longThinking = longThinking;
        }

        public List<String> getAttachments() {
            return attachments;
        }

        public void setAttachments(List<String> attachments) {
            this.attachments = attachments;
        }
    }
}

