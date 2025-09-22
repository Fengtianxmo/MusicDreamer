package com.musicdreamer.common.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.musicdreamer.common.utils.SecurityUtils;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * MyBatis Plus 元数据对象处理器
 * 用于自动填充创建时间、更新时间、创建人、更新人等公共字段
 */
@Component
public class MyMetaObjectHandler implements MetaObjectHandler {

    /**
     * 插入操作时自动填充
     */
    @Override
    public void insertFill(MetaObject metaObject) {
        // 获取当前登录用户ID，如果不存在则设为0
        Long userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            userId = 0L;
        }

        // 自动填充创建时间和更新时间
        this.strictInsertFill(metaObject, "createTime", LocalDateTime.class, LocalDateTime.now());
        this.strictInsertFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
        // 自动填充创建人和更新人
        this.strictInsertFill(metaObject, "createBy", Long.class, userId);
        this.strictInsertFill(metaObject, "updateBy", Long.class, userId);
        // 自动填充版本号
        this.strictInsertFill(metaObject, "version", Integer.class, 1);
        // 自动填充删除标记
        this.strictInsertFill(metaObject, "isDeleted", Integer.class, 0);
    }

    /**
     * 更新操作时自动填充
     */
    @Override
    public void updateFill(MetaObject metaObject) {
        // 获取当前登录用户ID，如果不存在则设为0
        Long userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            userId = 0L;
        }

        // 自动填充更新时间和更新人
        this.strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
        this.strictUpdateFill(metaObject, "updateBy", Long.class, userId);
    }
}