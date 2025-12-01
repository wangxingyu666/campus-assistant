package top.mqxu.ai.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import top.mqxu.ai.entity.ChatSession;
import top.mqxu.ai.service.AuthService;
import top.mqxu.ai.service.ChatSessionService;
import top.wxy.starter.common.result.Result;

/**
 * 聊天会话控制器
 *
 * @author mqxu
 */
@RestController
@RequestMapping("/session")
@RequiredArgsConstructor
@Tag(name = "会话模块")
public class ChatSessionController {

    private final ChatSessionService chatSessionService;
    private final AuthService authService;

    /**
     * 获取会话列表（分页）
     */
    @GetMapping("/list")
    @Operation(summary = "获取会话列表", description = "获取当前登录用户的会话列表，支持分页")
    public Result<Page<ChatSession>> getSessionList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        try {
            Long userId = authService.getCurrentUser().getId();
            Page<ChatSession> page = chatSessionService.getSessionList(userId, pageNum, pageSize);
            return Result.success(page);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 创建会话
     */
    @PostMapping("/create")
    @Operation(summary = "创建会话", description = "创建一个新的聊天会话")
    public Result<ChatSession> createSession(@Valid @RequestBody CreateSessionRequest request) {
        try {
            Long userId = authService.getCurrentUser().getId();
            ChatSession session = chatSessionService.createSession(userId, request.getTitle(), request.getModelName());
            return Result.success(session);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 修改会话
     */
    @PostMapping("/update")
    @Operation(summary = "修改会话", description = "修改会话的标题等信息")
    public Result<ChatSession> updateSession(@Valid @RequestBody UpdateSessionRequest request) {
        try {
            Long userId = authService.getCurrentUser().getId();
            ChatSession session = chatSessionService.updateSession(request.getSessionId(), userId, request.getTitle());
            return Result.success(session);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取会话详情
     */
    @GetMapping("/detail/{sessionId}")
    @Operation(summary = "获取会话详情", description = "获取会话的详细信息，包括所有消息")
    public Result<ChatSessionService.ChatSessionDetail> getSessionDetail(@PathVariable Long sessionId) {
        try {
            Long userId = authService.getCurrentUser().getId();
            ChatSessionService.ChatSessionDetail detail = chatSessionService.getSessionDetail(sessionId, userId);
            return Result.success(detail);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除会话
     */
    @DeleteMapping("/delete/{sessionId}")
    @Operation(summary = "删除会话", description = "删除会话及其所有消息（级联删除）")
    public Result<Void> deleteSession(@PathVariable Long sessionId) {
        try {
            Long userId = authService.getCurrentUser().getId();
            chatSessionService.deleteSession(sessionId, userId);
            return Result.success(null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @Data
    public static class CreateSessionRequest {
        private String title;
        private String modelName;
    }

    @Data
    public static class UpdateSessionRequest {
        private Long sessionId;
        private String title;
    }
}

