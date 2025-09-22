package com.musicdreamer.common.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 收藏实体类
 * 用于表示用户对歌曲或歌单的收藏记录
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_collection")
public class Collection extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 收藏类型（1：歌曲，2：歌单）
     */
    @TableField("type")
    private Integer type;

    /**
     * 被收藏对象的ID（歌曲ID或歌单ID）
     */
    @TableField("item_id")
    private Long itemId;
}