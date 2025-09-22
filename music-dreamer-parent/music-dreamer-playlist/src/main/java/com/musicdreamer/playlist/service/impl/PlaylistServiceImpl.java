package com.musicdreamer.playlist.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.musicdreamer.common.entity.Playlist;
import com.musicdreamer.common.entity.PlaylistSong;
import com.musicdreamer.common.result.PageResult;
import com.musicdreamer.playlist.mapper.PlaylistMapper;
import com.musicdreamer.playlist.mapper.PlaylistSongMapper;
import com.musicdreamer.playlist.service.PlaylistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 播放列表服务实现类
 * 实现播放列表相关的业务逻辑
 */
@Service
public class PlaylistServiceImpl extends ServiceImpl<PlaylistMapper, Playlist> implements PlaylistService {

    @Autowired
    private PlaylistMapper playlistMapper;

    @Autowired
    private PlaylistSongMapper playlistSongMapper;

    @Override
    @Transactional
    public Playlist createPlaylist(Playlist playlist) {
        playlist.setCreateTime(new Date());
        playlist.setUpdateTime(new Date());
        playlist.setPlayCount(0);
        playlist.setCollectCount(0);
        playlistMapper.insert(playlist);
        return playlist;
    }

    @Override
    public PageResult<Playlist> getUserPlaylists(Long userId, Long page, Long size) {
        Page<Playlist> playlistPage = new Page<>(page, size);
        QueryWrapper<Playlist> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId)
                   .orderByDesc("update_time");
        Page<Playlist> resultPage = playlistMapper.selectPage(playlistPage, queryWrapper);
        return new PageResult<>(resultPage.getTotal(), resultPage.getRecords());
    }

    @Override
    public Playlist getPlaylistDetail(Long id) {
        return playlistMapper.selectById(id);
    }

    @Override
    @Transactional
    public Playlist updatePlaylist(Playlist playlist) {
        playlist.setUpdateTime(new Date());
        playlistMapper.updateById(playlist);
        return playlistMapper.selectById(playlist.getId());
    }

    @Override
    @Transactional
    public boolean deletePlaylist(Long id) {
        // 先删除播放列表中的所有歌曲
        QueryWrapper<PlaylistSong> songQueryWrapper = new QueryWrapper<>();
        songQueryWrapper.eq("playlist_id", id);
        playlistSongMapper.delete(songQueryWrapper);
        // 再删除播放列表
        return playlistMapper.deleteById(id) > 0;
    }

    @Override
    @Transactional
    public boolean addSongToPlaylist(Long playlistId, Long songId) {
        // 检查歌曲是否已在播放列表中
        QueryWrapper<PlaylistSong> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("playlist_id", playlistId)
                   .eq("song_id", songId);
        PlaylistSong existing = playlistSongMapper.selectOne(queryWrapper);
        if (existing != null) {
            return false; // 歌曲已存在
        }

        // 添加歌曲到播放列表
        PlaylistSong playlistSong = new PlaylistSong();
        playlistSong.setPlaylistId(playlistId);
        playlistSong.setSongId(songId);
        playlistSong.setCreateTime(new Date());
        
        // 更新播放列表更新时间
        Playlist playlist = playlistMapper.selectById(playlistId);
        playlist.setUpdateTime(new Date());
        playlistMapper.updateById(playlist);

        return playlistSongMapper.insert(playlistSong) > 0;
    }

    @Override
    @Transactional
    public boolean removeSongFromPlaylist(Long playlistId, Long songId) {
        QueryWrapper<PlaylistSong> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("playlist_id", playlistId)
                   .eq("song_id", songId);
        int result = playlistSongMapper.delete(queryWrapper);
        
        // 更新播放列表更新时间
        if (result > 0) {
            Playlist playlist = playlistMapper.selectById(playlistId);
            playlist.setUpdateTime(new Date());
            playlistMapper.updateById(playlist);
            return true;
        }
        return false;
    }

    @Override
    public PageResult<PlaylistSong> getPlaylistSongs(Long playlistId, Long page, Long size) {
        Page<PlaylistSong> songPage = new Page<>(page, size);
        QueryWrapper<PlaylistSong> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("playlist_id", playlistId)
                   .orderByAsc("create_time");
        Page<PlaylistSong> resultPage = playlistSongMapper.selectPage(songPage, queryWrapper);
        return new PageResult<>(resultPage.getTotal(), resultPage.getRecords());
    }

    @Override
    public List<Playlist> getHotPlaylists(Integer limit) {
        QueryWrapper<Playlist> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("play_count")
                   .orderByDesc("collect_count")
                   .last("LIMIT " + limit);
        return playlistMapper.selectList(queryWrapper);
    }

    @Override
    public PageResult<Playlist> searchPlaylists(String keyword, Long page, Long size) {
        Page<Playlist> playlistPage = new Page<>(page, size);
        QueryWrapper<Playlist> queryWrapper = new QueryWrapper<>();
        queryWrapper.like("name", keyword)
                   .or().like("description", keyword)
                   .orderByDesc("play_count");
        Page<Playlist> resultPage = playlistMapper.selectPage(playlistPage, queryWrapper);
        return new PageResult<>(resultPage.getTotal(), resultPage.getRecords());
    }
}