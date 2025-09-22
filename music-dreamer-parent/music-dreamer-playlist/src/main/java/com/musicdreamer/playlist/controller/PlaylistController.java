package com.musicdreamer.playlist.controller;

import com.musicdreamer.common.entity.Playlist;
import com.musicdreamer.common.entity.PlaylistSong;
import com.musicdreamer.common.result.PageResult;
import com.musicdreamer.common.result.R;
import com.musicdreamer.playlist.service.PlaylistService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 播放列表控制器
 * 处理播放列表的创建、查询、更新、删除等请求
 */
@RestController
@RequestMapping("/api/playlist")
@Api(tags = "播放列表管理")
public class PlaylistController {

    @Autowired
    private PlaylistService playlistService;

    /**
     * 创建播放列表接口
     * @param playlist 播放列表信息
     * @return 创建结果
     */
    @PostMapping
    @ApiOperation("创建播放列表")
    public R<Playlist> createPlaylist(@RequestBody Playlist playlist) {
        Playlist createdPlaylist = playlistService.createPlaylist(playlist);
        return R.success(createdPlaylist);
    }

    /**
     * 获取用户播放列表接口
     * @param userId 用户ID
     * @param page 当前页码
     * @param size 每页数量
     * @return 用户播放列表
     */
    @GetMapping("/user/{userId}")
    @ApiOperation("获取用户播放列表")
    public R<PageResult<Playlist>> getUserPlaylists(@PathVariable Long userId, 
                                                   @RequestParam(defaultValue = "1") Long page, 
                                                   @RequestParam(defaultValue = "20") Long size) {
        PageResult<Playlist> result = playlistService.getUserPlaylists(userId, page, size);
        return R.success(result);
    }

    /**
     * 获取播放列表详情接口
     * @param id 播放列表ID
     * @return 播放列表详情
     */
    @GetMapping("/{id}")
    @ApiOperation("获取播放列表详情")
    public R<Playlist> getPlaylistDetail(@PathVariable Long id) {
        Playlist playlist = playlistService.getPlaylistDetail(id);
        return R.success(playlist);
    }

    /**
     * 更新播放列表接口
     * @param id 播放列表ID
     * @param playlist 播放列表信息
     * @return 更新结果
     */
    @PutMapping("/{id}")
    @ApiOperation("更新播放列表")
    public R<Playlist> updatePlaylist(@PathVariable Long id, @RequestBody Playlist playlist) {
        playlist.setId(id);
        Playlist updatedPlaylist = playlistService.updatePlaylist(playlist);
        return R.success(updatedPlaylist);
    }

    /**
     * 删除播放列表接口
     * @param id 播放列表ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    @ApiOperation("删除播放列表")
    public R<Boolean> deletePlaylist(@PathVariable Long id) {
        boolean result = playlistService.deletePlaylist(id);
        return R.success(result);
    }

    /**
     * 向播放列表添加歌曲接口
     * @param id 播放列表ID
     * @param songId 歌曲ID
     * @return 添加结果
     */
    @PostMapping("/{id}/songs")
    @ApiOperation("向播放列表添加歌曲")
    public R<Boolean> addSongToPlaylist(@PathVariable Long id, @RequestParam Long songId) {
        boolean result = playlistService.addSongToPlaylist(id, songId);
        return R.success(result);
    }

    /**
     * 从播放列表移除歌曲接口
     * @param id 播放列表ID
     * @param songId 歌曲ID
     * @return 移除结果
     */
    @DeleteMapping("/{id}/songs/{songId}")
    @ApiOperation("从播放列表移除歌曲")
    public R<Boolean> removeSongFromPlaylist(@PathVariable Long id, @PathVariable Long songId) {
        boolean result = playlistService.removeSongFromPlaylist(id, songId);
        return R.success(result);
    }

    /**
     * 获取播放列表中的歌曲列表接口
     * @param id 播放列表ID
     * @param page 当前页码
     * @param size 每页数量
     * @return 歌曲列表
     */
    @GetMapping("/{id}/songs")
    @ApiOperation("获取播放列表中的歌曲列表")
    public R<PageResult<PlaylistSong>> getPlaylistSongs(@PathVariable Long id, 
                                                      @RequestParam(defaultValue = "1") Long page, 
                                                      @RequestParam(defaultValue = "50") Long size) {
        PageResult<PlaylistSong> result = playlistService.getPlaylistSongs(id, page, size);
        return R.success(result);
    }

    /**
     * 获取热门播放列表接口
     * @param limit 限制数量
     * @return 热门播放列表
     */
    @GetMapping("/hot")
    @ApiOperation("获取热门播放列表")
    public R<List<Playlist>> getHotPlaylists(@RequestParam(defaultValue = "20") Integer limit) {
        List<Playlist> playlists = playlistService.getHotPlaylists(limit);
        return R.success(playlists);
    }

    /**
     * 搜索播放列表接口
     * @param keyword 搜索关键词
     * @param page 当前页码
     * @param size 每页数量
     * @return 搜索结果
     */
    @GetMapping("/search")
    @ApiOperation("搜索播放列表")
    public R<PageResult<Playlist>> searchPlaylists(@RequestParam String keyword, 
                                                 @RequestParam(defaultValue = "1") Long page, 
                                                 @RequestParam(defaultValue = "20") Long size) {
        PageResult<Playlist> result = playlistService.searchPlaylists(keyword, page, size);
        return R.success(result);
    }
}