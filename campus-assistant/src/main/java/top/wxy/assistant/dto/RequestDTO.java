package top.wxy.assistant.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 智能助手聊天请求DTO
 *
 * @author 你的名称
 * @date 2025-11-28
 */
@Data
@Schema(description = "聊天请求参数")
public class RequestDTO {

    /**
     * 用户ID（唯一标识，用于绑定对话线程）
     */
    @Schema(description = "用户唯一标识", example = "user_123456")
    private String userId;

    /**
     * 用户发送的聊天消息内容
     */
    @Schema(description = "用户聊天消息", example = "请问校园卡丢失了该怎么补办？")
    private String message;

}