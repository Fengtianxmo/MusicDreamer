package com.musicdreamer.collection.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.musicdreamer.common.entity.Collection;
import com.musicdreamer.common.result.PageResult;

/**
 * 收藏服务接口
 * 定义收藏相关的业务方法
 */
public interface CollectionService extends IService<Collection> {

    /**
     * 添加收藏
     * @param collection 收藏信息
     * @return 创建的收藏
     */
    Collection addCollection(Collection collection);

    /**
     * 取消收藏
     * @param id 收藏ID
     * @return 取消收藏结果
     */
    boolean cancelCollection(Long id);

    /**
     * 获取用户的收藏列表
     * @param userId 用户ID
     * @param type 收藏类型（1：歌曲，2：播放列表）
     * @param page 当前页码
     * @param size 每页数量
     * @return 分页收藏列表
     */
    PageResult<Collection> getUserCollections(Long userId, Integer type, Long page, Long size);

    /**
     * 检查是否已收藏
     * @param userId 用户ID
     * @param entityId 实体ID
     * @param type 收藏类型
     * @return 是否已收藏
     */
    boolean checkCollection(Long userId, Long entityId, Integer type);

    /**
     * 获取收藏数量
     * @param entityId 实体ID
     * @param type 收藏类型
     * @return 收藏数量
     */
    Integer getCollectionCount(Long entityId, Integer type);
}