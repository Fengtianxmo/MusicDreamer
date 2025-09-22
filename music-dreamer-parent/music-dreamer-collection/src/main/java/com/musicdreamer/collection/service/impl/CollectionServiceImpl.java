package com.musicdreamer.collection.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.musicdreamer.common.entity.Collection;
import com.musicdreamer.common.result.PageResult;
import com.musicdreamer.collection.mapper.CollectionMapper;
import com.musicdreamer.collection.service.CollectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

/**
 * 收藏服务实现类
 * 实现收藏相关的业务逻辑
 */
@Service
public class CollectionServiceImpl extends ServiceImpl<CollectionMapper, Collection> implements CollectionService {

    @Autowired
    private CollectionMapper collectionMapper;

    @Override
    @Transactional
    public Collection addCollection(Collection collection) {
        // 检查是否已经收藏
        QueryWrapper<Collection> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", collection.getUserId())
                   .eq("entity_id", collection.getEntityId())
                   .eq("type", collection.getType());
        Collection existing = collectionMapper.selectOne(queryWrapper);
        if (existing != null) {
            return existing; // 已经收藏，直接返回
        }

        // 添加新收藏
        collection.setCreateTime(new Date());
        collectionMapper.insert(collection);
        return collection;
    }

    @Override
    @Transactional
    public boolean cancelCollection(Long id) {
        return collectionMapper.deleteById(id) > 0;
    }

    @Override
    public PageResult<Collection> getUserCollections(Long userId, Integer type, Long page, Long size) {
        Page<Collection> collectionPage = new Page<>(page, size);
        QueryWrapper<Collection> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId)
                   .eq("type", type)
                   .orderByDesc("create_time");
        Page<Collection> resultPage = collectionMapper.selectPage(collectionPage, queryWrapper);
        return new PageResult<>(resultPage.getTotal(), resultPage.getRecords());
    }

    @Override
    public boolean checkCollection(Long userId, Long entityId, Integer type) {
        QueryWrapper<Collection> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId)
                   .eq("entity_id", entityId)
                   .eq("type", type);
        Collection collection = collectionMapper.selectOne(queryWrapper);
        return collection != null;
    }

    @Override
    public Integer getCollectionCount(Long entityId, Integer type) {
        QueryWrapper<Collection> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("entity_id", entityId)
                   .eq("type", type);
        return collectionMapper.selectCount(queryWrapper);
    }
}