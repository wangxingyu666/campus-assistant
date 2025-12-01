package top.mqxu.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import top.mqxu.ai.entity.ChatMessage;

/**
 * 聊天消息 Mapper
 *
 * @author mqxu
 */
@Mapper
public interface ChatMessageMapper extends BaseMapper<ChatMessage> {
}

