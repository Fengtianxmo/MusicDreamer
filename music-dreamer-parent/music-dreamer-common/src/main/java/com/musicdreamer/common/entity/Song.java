package com.musicdreamer.common.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 歌曲实体类
 * 用于表示系统中的歌曲信息
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_song")
public class Song extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 歌曲名称
     */
    @TableField("name")
    private String name;

    /**
     * 歌手ID
     */
    @TableField("singer_id")
    private Long singerId;

    /**
     * 歌曲时长（秒）
     */
    @TableField("duration")
    private Integer duration;

    /**
     * 歌曲文件URL
     */
    @TableField("file_url")
    private String fileUrl;

    /**
     * 歌词文件URL
     */
    @TableField("lyrics_url")
    private String lyricsUrl;

    /**
     * 封面图片URL
     */
    @TableField("cover_url")
    private String coverUrl;

    /**
     * 发行日期
     */
    @TableField("release_date")
    private LocalDate releaseDate;

    /**
     * 歌曲状态（0：未审核，1：已通过，2：已拒绝，3：已冻结）
     */
    @TableField("status")
    private Integer status;

    /**
     * 播放量
     */
    @TableField("play_count")
    private Long playCount;

    /**
     * 下载量
     */
    @TableField("download_count")
    private Long downloadCount;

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
     * 歌曲描述
     */
    @TableField("description")
    private String description;

    /**
     * 歌曲类型/标签
     */
    @TableField("tags")
    private String tags;

    /**
     * 文件大小（字节）
     */
    @TableField("file_size")
    private Long fileSize;
}