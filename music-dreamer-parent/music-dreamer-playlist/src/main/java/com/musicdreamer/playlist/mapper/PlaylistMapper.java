package com.musicdreamer.playlist.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.musicdreamer.common.entity.Playlist;
import org.apache.ibatis.annotations.Mapper;

/**
 * 播放列表Mapper接口
 * 用于操作数据库中的播放列表表
 */
@Mapper
public interface PlaylistMapper extends BaseMapper<Playlist> {
    // 可以在此处添加自定义的SQL方法
}