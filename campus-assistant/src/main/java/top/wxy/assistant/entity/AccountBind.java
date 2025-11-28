package top.wxy.assistant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 账户绑定实体类（第三方登录绑定）
 */
@Data
@TableName("account_bind")
public class AccountBind {
    /**
     * 绑定ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 绑定类型：dingtalk, feishu, wechat
     */
    private String bindType;

    /**
     * 第三方平台用户ID
     */
    private String externalId;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}

