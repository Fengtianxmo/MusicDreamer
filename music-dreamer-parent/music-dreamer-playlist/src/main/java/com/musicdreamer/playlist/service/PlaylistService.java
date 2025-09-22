package com.musicdreamer.playlist.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.musicdreamer.common.entity.Playlist;
import com.musicdreamer.common.entity.PlaylistSong;
import com.musicdreamer.common.result.PageResult;

import java.util.List;

/**
 * 播放列表服务接口
 * 定义播放列表相关的业务方法
 */
public interface PlaylistService extends IService<Playlist> {

    /**
     * 创建播放列表
     * @param playlist 播放列表信息
     * @return 创建的播放列表
     */
    Playlist createPlaylist(Playlist playlist);

    /**
     * 获取用户的播放列表
     * @param userId 用户ID
     * @param page 当前页码
     * @param size 每页数量
     * @return 分页播放列表
     */
    PageResult<Playlist> getUserPlaylists(Long userId, Long page, Long size);

    /**
     * 获取播放列表详情
     * @param id 播放列表ID
     * @return 播放列表详情
     */
    Playlist getPlaylistDetail(Long id);

    /**
     * 更新播放列表
     * @param playlist 播放列表信息
     * @return 更新后的播放列表
     */
    Playlist updatePlaylist(Playlist playlist);

    /**
     * 删除播放列表
     * @param id 播放列表ID
     * @return 删除结果
     */
    boolean deletePlaylist(Long id);

    /**
     * 向播放列表添加歌曲
     * @param playlistId 播放列表ID
     * @param songId 歌曲ID
     * @return 添加结果
     */
    boolean addSongToPlaylist(Long playlistId, Long songId);

    /**
     * 从播放列表移除歌曲
     * @param playlistId 播放列表ID
     * @param songId 歌曲ID
     * @return 移除结果
     */
    boolean removeSongFromPlaylist(Long playlistId, Long songId);

    /**
     * 获取播放列表中的歌曲列表
     * @param playlistId 播放列表ID
     * @param page 当前页码
     * @param size 每页数量
     * @return 分页歌曲列表
     */
    PageResult<PlaylistSong> getPlaylistSongs(Long playlistId, Long page, Long size);

    /**
     * 获取热门播放列表
     * @param limit 限制数量
     * @return 热门播放列表
     */
    List<Playlist> getHotPlaylists(Integer limit);

    /**
     * 搜索播放列表
     * @param keyword 搜索关键词
     * @param page 当前页码
     * @param size 每页数量
     * @return 分页搜索结果
     */
    PageResult<Playlist> searchPlaylists(String keyword, Long page, Long size);
}