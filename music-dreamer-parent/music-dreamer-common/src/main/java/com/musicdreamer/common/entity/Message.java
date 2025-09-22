package com.musicdreamer.common.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 消息实体类
 * 用于表示系统中的消息通知记录
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_message")
public class Message extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 发送者ID
     */
    @TableField("sender_id")
    private Long senderId;

    /**
     * 接收者ID
     */
    @TableField("receiver_id")
    private Long receiverId;

    /**
     * 消息类型（1：系统通知，2：评论消息，3：关注消息，4：点赞消息）
     */
    @TableField("type")
    private Integer type;

    /**
     * 消息内容
     */
    @TableField("content")
    private String content;

    /**
     * 关联的实体ID（歌曲ID、歌单ID等）
     */
    @TableField("related_id")
    private Long relatedId;

    /**
     * 阅读状态（0：未读，1：已读）
     */
    @TableField("read_status")
    private Integer readStatus;

    /**
     * 阅读时间
     */
    @TableField("read_time")
    private LocalDateTime readTime;
}