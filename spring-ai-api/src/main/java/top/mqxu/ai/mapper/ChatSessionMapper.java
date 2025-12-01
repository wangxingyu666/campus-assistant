package top.mqxu.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import top.mqxu.ai.entity.ChatSession;

/**
 * 聊天会话 Mapper
 *
 * @author mqxu
 */
@Mapper
public interface ChatSessionMapper extends BaseMapper<ChatSession> {
}

