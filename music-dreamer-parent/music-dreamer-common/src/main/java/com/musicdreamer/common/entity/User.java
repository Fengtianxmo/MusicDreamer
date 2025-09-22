package com.musicdreamer.common.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 用户实体类
 * 用于表示系统中的用户信息
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_user")
public class User extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 用户名
     */
    @TableField("username")
    private String username;

    /**
     * 密码
     */
    @TableField("password")
    private String password;

    /**
     * 昵称
     */
    @TableField("nickname")
    private String nickname;

    /**
     * 邮箱
     */
    @TableField("email")
    private String email;

    /**
     * 手机号
     */
    @TableField("phone")
    private String phone;

    /**
     * 头像URL
     */
    @TableField("avatar")
    private String avatar;

    /**
     * 性别（0：女，1：男，2：保密）
     */
    @TableField("gender")
    private Integer gender;

    /**
     * 生日
     */
    @TableField("birthday")
    private LocalDate birthday;

    /**
     * 个性签名
     */
    @TableField("signature")
    private String signature;

    /**
     * 用户状态（0：未激活，1：已激活，2：已禁用）
     */
    @TableField("status")
    private Integer status;

    /**
     * 用户类型（0：普通用户，1：歌手，2：管理员）
     */
    @TableField("type")
    private Integer type;

    /**
     * 最后登录时间
     */
    @TableField("last_login_time")
    private LocalDateTime lastLoginTime;

    /**
     * 激活码
     */
    @TableField("activation_code")
    private String activationCode;

    /**
     * 激活码过期时间
     */
    @TableField("activation_expire_time")
    private LocalDateTime activationExpireTime;
}