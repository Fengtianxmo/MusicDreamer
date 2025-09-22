package com.musicdreamer.collection.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.musicdreamer.common.entity.Collection;
import org.apache.ibatis.annotations.Mapper;

/**
 * 收藏Mapper接口
 * 用于操作数据库中的收藏表
 */
@Mapper
public interface CollectionMapper extends BaseMapper<Collection> {
    // 可以在此处添加自定义的SQL方法
}