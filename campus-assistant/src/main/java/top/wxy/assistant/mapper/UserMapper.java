package top.wxy.assistant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import top.wxy.assistant.entity.User;

/**
 * 用户Mapper接口
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
    // MyBatis-Plus 的 BaseMapper 已经提供了基本的 CRUD 方法
    // 使用 LambdaQueryWrapper 可以方便地进行条件查询
}

