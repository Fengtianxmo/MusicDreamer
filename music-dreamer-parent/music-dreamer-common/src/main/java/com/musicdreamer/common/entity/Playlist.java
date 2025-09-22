package com.musicdreamer.common.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 歌单实体类
 * 用于表示系统中的歌单信息
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_playlist")
public class Playlist extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 歌单名称
     */
    @TableField("name")
    private String name;

    /**
     * 歌单封面URL
     */
    @TableField("cover_url")
    private String coverUrl;

    /**
     * 歌单描述
     */
    @TableField("description")
    private String description;

    /**
     * 创建者ID
     */
    @TableField("creator_id")
    private Long creatorId;

    /**
     * 歌曲数量
     */
    @TableField("song_count")
    private Integer songCount;

    /**
     * 播放量
     */
    @TableField("play_count")
    private Long playCount;

    /**
     * 收藏量
     */
    @TableField("collect_count")
    private Long collectCount;

    /**
     * 分享量
     */
    @TableField("share_count")
    private Long shareCount;

    /**
     * 歌单类型/标签
     */
    @TableField("tags")
    private String tags;

    /**
     * 歌单状态（0：未审核，1：已通过，2：已拒绝，3：已冻结）
     */
    @TableField("status")
    private Integer status;

    /**
     * 是否公开（0：私密，1：公开）
     */
    @TableField("is_public")
    private Integer isPublic;

    /**
     * 是否精选歌单
     */
    @TableField("is_official")
    private Integer isOfficial;
}