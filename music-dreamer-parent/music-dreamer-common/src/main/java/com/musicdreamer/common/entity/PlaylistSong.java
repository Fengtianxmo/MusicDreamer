package com.musicdreamer.common.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 歌单歌曲关联实体类
 * 用于表示歌单和歌曲之间的多对多关系
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_playlist_song")
public class PlaylistSong extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 歌单ID
     */
    @TableField("playlist_id")
    private Long playlistId;

    /**
     * 歌曲ID
     */
    @TableField("song_id")
    private Long songId;

    /**
     * 在歌单中的排序
     */
    @TableField("sort_order")
    private Integer sortOrder;
}