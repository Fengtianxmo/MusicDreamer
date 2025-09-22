package com.musicdreamer.common.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 歌手实体类
 * 用于表示系统中的歌手信息
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_singer")
public class Singer extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 歌手姓名
     */
    @TableField("name")
    private String name;

    /**
     * 歌手照片URL
     */
    @TableField("photo_url")
    private String photoUrl;

    /**
     * 性别（0：女，1：男，2：组合）
     */
    @TableField("gender")
    private Integer gender;

    /**
     * 生日
     */
    @TableField("birthday")
    private LocalDate birthday;

    /**
     * 国籍
     */
    @TableField("nationality")
    private String nationality;

    /**
     * 简介
     */
    @TableField("introduction")
    private String introduction;

    /**
     * 粉丝数量
     */
    @TableField("fan_count")
    private Long fanCount;

    /**
     * 代表作品
     */
    @TableField("representative_works")
    private String representativeWorks;

    /**
     * 歌手状态（0：未审核，1：已通过，2：已拒绝，3：已冻结）
     */
    @TableField("status")
    private Integer status;

    /**
     * 用户ID（关联用户表）
     */
    @TableField("user_id")
    private Long userId;
}