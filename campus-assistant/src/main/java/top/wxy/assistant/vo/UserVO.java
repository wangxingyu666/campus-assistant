package top.wxy.assistant.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户视图对象（不包含密码）
 */
@Data
public class UserVO {
    /**
     * 用户ID
     */
    private Long id;

    /**
     * 用户名
     */
    private String username;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 头像URL
     */
    private String avatar;

    /**
     * 部门
     */
    private String dept;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}

