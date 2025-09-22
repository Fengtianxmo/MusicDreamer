package com.musicdreamer.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.musicdreamer.common.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户Mapper接口
 * 用于操作数据库中的用户表
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
    // 这里可以添加自定义的SQL方法
}