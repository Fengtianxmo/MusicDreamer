package com.musicdreamer.song.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.musicdreamer.common.entity.Song;
import com.musicdreamer.common.result.PageResult;
import com.musicdreamer.song.mapper.SongMapper;
import com.musicdreamer.song.service.SongService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 歌曲服务实现类
 * 实现歌曲相关的业务逻辑
 */
@Service
public class SongServiceImpl extends ServiceImpl<SongMapper, Song> implements SongService {

    @Autowired
    private SongMapper songMapper;

    @Override
    public List<Song> getRecommendSongs(Integer limit) {
        // 根据歌曲热度和最新发布时间进行推荐
        QueryWrapper<Song> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("play_count")
                   .orderByDesc("create_time")
                   .last("LIMIT " + limit);
        return songMapper.selectList(queryWrapper);
    }

    @Override
    public List<Song> getSongRank(Integer type, Integer limit) {
        QueryWrapper<Song> queryWrapper = new QueryWrapper<>();
        // 根据不同类型返回不同的排行榜
        switch (type) {
            case 1: // 热歌榜
                queryWrapper.orderByDesc("play_count");
                break;
            case 2: // 新歌榜
                queryWrapper.orderByDesc("create_time");
                break;
            case 3: // 飙升榜
                queryWrapper.orderByDesc("play_count_last_week");
                break;
            default:
                queryWrapper.orderByDesc("play_count");
        }
        queryWrapper.last("LIMIT " + limit);
        return songMapper.selectList(queryWrapper);
    }

    @Override
    public PageResult<Song> searchSongs(String keyword, Long page, Long size) {
        Page<Song> songPage = new Page<>(page, size);
        QueryWrapper<Song> queryWrapper = new QueryWrapper<>();
        queryWrapper.like("song_name", keyword)
                   .or().like("artist_name", keyword)
                   .orderByDesc("play_count");
        Page<Song> resultPage = songMapper.selectPage(songPage, queryWrapper);
        return new PageResult<>(resultPage.getTotal(), resultPage.getRecords());
    }

    @Override
    public Song getSongDetail(Long id) {
        return songMapper.selectById(id);
    }

    @Override
    public boolean increasePlayCount(Long id) {
        Song song = songMapper.selectById(id);
        if (song != null) {
            song.setPlayCount(song.getPlayCount() + 1);
            song.setPlayCountLastWeek(song.getPlayCountLastWeek() + 1);
            return songMapper.updateById(song) > 0;
        }
        return false;
    }

    @Override
    public String getSongLyrics(Long id) {
        Song song = songMapper.selectById(id);
        return song != null ? song.getLyrics() : "";
    }

    @Override
    public PageResult<Song> getSongsBySingerId(Long singerId, Long page, Long size) {
        Page<Song> songPage = new Page<>(page, size);
        QueryWrapper<Song> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("singer_id", singerId)
                   .orderByDesc("play_count");
        Page<Song> resultPage = songMapper.selectPage(songPage, queryWrapper);
        return new PageResult<>(resultPage.getTotal(), resultPage.getRecords());
    }

    @Override
    public PageResult<Song> getSongsByTag(String tag, Long page, Long size) {
        Page<Song> songPage = new Page<>(page, size);
        QueryWrapper<Song> queryWrapper = new QueryWrapper<>();
        queryWrapper.like("tags", tag)
                   .orderByDesc("play_count");
        Page<Song> resultPage = songMapper.selectPage(songPage, queryWrapper);
        return new PageResult<>(resultPage.getTotal(), resultPage.getRecords());
    }
}