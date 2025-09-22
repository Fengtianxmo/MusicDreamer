package com.musicdreamer.playlist.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.musicdreamer.common.entity.PlaylistSong;
import org.apache.ibatis.annotations.Mapper;

/**
 * 播放列表歌曲关联Mapper接口
 * 用于操作数据库中的播放列表歌曲关联表
 */
@Mapper
public interface PlaylistSongMapper extends BaseMapper<PlaylistSong> {
    // 可以在此处添加自定义的SQL方法
}