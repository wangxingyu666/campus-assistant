package top.mqxu.ai.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import top.mqxu.ai.service.ChatMessageService;
import top.mqxu.ai.util.JwtUtil;

import java.util.List;

/**
 * 聊天消息控制器
 *
 * @author mqxu
 */
@RestController
@RequestMapping("/message")
@RequiredArgsConstructor
@Tag(name = "消息模块")
public class ChatMessageController {

    private final ChatMessageService chatMessageService;
    private final JwtUtil jwtUtil;

    /**
     * 发送消息
     */
    @PostMapping("/send")
    @Operation(summary = "发送消息", description = "发送消息到AI，支持流式响应")
    public Flux<String> sendMessage(@Valid @RequestBody SendMessageRequest request, HttpServletRequest httpRequest) {
        // 简单token验证
        String token = getTokenFromRequest(httpRequest);
        Long userId = null;
        if (StringUtils.hasText(token) && jwtUtil.validateToken(token)) {
            userId = jwtUtil.getUserIdFromToken(token);
        } else {
            throw new RuntimeException("请先登录");
        }
        
        // 如果没有指定模型，使用默认模型
        if (request.getModelName() == null || request.getModelName().isEmpty()) {
            request.setModelName("qwen-turbo");
        }

        // 转换为Service层的请求对象
        ChatMessageService.SendMessageRequest serviceRequest = new ChatMessageService.SendMessageRequest();
        serviceRequest.setUserId(userId);
        serviceRequest.setSessionId(request.getSessionId());
        serviceRequest.setContent(request.getContent());
        serviceRequest.setModelName(request.getModelName());
        serviceRequest.setWebSearch(request.getWebSearch());
        serviceRequest.setDeepThinking(request.getDeepThinking());
        serviceRequest.setLongThinking(request.getLongThinking());
        serviceRequest.setAttachments(request.getAttachments());

        return chatMessageService.sendMessage(serviceRequest);
    }

    private String getTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }

    @Data
    public static class SendMessageRequest {
        private Long sessionId;
        private String content;
        private String modelName;
        private Boolean webSearch;
        private Boolean deepThinking;
        private Boolean longThinking;
        private List<String> attachments; // 附件列表
    }
}

