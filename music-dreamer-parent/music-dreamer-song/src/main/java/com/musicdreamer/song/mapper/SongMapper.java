package com.musicdreamer.song.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.musicdreamer.common.entity.Song;
import org.apache.ibatis.annotations.Mapper;

/**
 * 歌曲Mapper接口
 * 用于操作数据库中的歌曲表
 */
@Mapper
public interface SongMapper extends BaseMapper<Song> {
    // 可以在此处添加自定义的SQL方法
}