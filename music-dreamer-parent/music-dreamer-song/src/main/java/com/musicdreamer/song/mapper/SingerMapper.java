package com.musicdreamer.song.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.musicdreamer.common.entity.Singer;
import org.apache.ibatis.annotations.Mapper;

/**
 * 歌手Mapper接口
 * 用于操作数据库中的歌手表
 */
@Mapper
public interface SingerMapper extends BaseMapper<Singer> {
    // 可以在此处添加自定义的SQL方法
}