package com.musicdreamer.song.controller;

import com.musicdreamer.common.entity.Song;
import com.musicdreamer.common.result.PageResult;
import com.musicdreamer.common.result.R;
import com.musicdreamer.song.service.SongService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 歌曲控制器
 * 处理歌曲推荐、歌曲排行、歌曲搜索、歌曲详情查询等请求
 */
@RestController
@RequestMapping("/api/song")
@Api(tags = "歌曲管理")
public class SongController {

    @Autowired
    private SongService songService;

    /**
     * 推荐歌曲接口
     * @param limit 限制数量
     * @return 推荐歌曲列表
     */
    @GetMapping("/recommend")
    @ApiOperation("推荐歌曲")
    public R<List<Song>> getRecommendSongs(@RequestParam(defaultValue = "20") Integer limit) {
        List<Song> songs = songService.getRecommendSongs(limit);
        return R.success(songs);
    }

    /**
     * 歌曲排行接口
     * @param type 排行榜类型（1：热歌榜，2：新歌榜，3：飙升榜）
     * @param limit 限制数量
     * @return 歌曲排行榜
     */
    @GetMapping("/rank")
    @ApiOperation("歌曲排行")
    public R<List<Song>> getSongRank(@RequestParam Integer type, @RequestParam(defaultValue = "100") Integer limit) {
        List<Song> songs = songService.getSongRank(type, limit);
        return R.success(songs);
    }

    /**
     * 歌曲搜索接口
     * @param keyword 搜索关键词
     * @param page 当前页码
     * @param size 每页数量
     * @return 搜索结果
     */
    @GetMapping("/search")
    @ApiOperation("歌曲搜索")
    public R<PageResult<Song>> searchSongs(@RequestParam String keyword, 
                                           @RequestParam(defaultValue = "1") Long page, 
                                           @RequestParam(defaultValue = "20") Long size) {
        PageResult<Song> result = songService.searchSongs(keyword, page, size);
        return R.success(result);
    }

    /**
     * 歌曲详情查询接口
     * @param id 歌曲ID
     * @return 歌曲详情
     */
    @GetMapping("/{id}")
    @ApiOperation("歌曲详情查询")
    public R<Song> getSongDetail(@PathVariable Long id) {
        Song song = songService.getSongDetail(id);
        return R.success(song);
    }

    /**
     * 增加歌曲播放量接口
     * @param id 歌曲ID
     * @return 操作结果
     */
    @PostMapping("/{id}/play")
    @ApiOperation("增加歌曲播放量")
    public R<Boolean> increasePlayCount(@PathVariable Long id) {
        boolean result = songService.increasePlayCount(id);
        return R.success(result);
    }

    /**
     * 获取歌曲歌词接口
     * @param id 歌曲ID
     * @return 歌词内容
     */
    @GetMapping("/{id}/lyrics")
    @ApiOperation("获取歌曲歌词")
    public R<String> getSongLyrics(@PathVariable Long id) {
        String lyrics = songService.getSongLyrics(id);
        return R.success(lyrics);
    }

    /**
     * 按歌手ID获取歌曲列表接口
     * @param singerId 歌手ID
     * @param page 当前页码
     * @param size 每页数量
     * @return 歌曲列表
     */
    @GetMapping("/singer/{singerId}")
    @ApiOperation("按歌手ID获取歌曲列表")
    public R<PageResult<Song>> getSongsBySingerId(@PathVariable Long singerId, 
                                                 @RequestParam(defaultValue = "1") Long page, 
                                                 @RequestParam(defaultValue = "20") Long size) {
        PageResult<Song> result = songService.getSongsBySingerId(singerId, page, size);
        return R.success(result);
    }

    /**
     * 按标签获取歌曲列表接口
     * @param tag 标签名称
     * @param page 当前页码
     * @param size 每页数量
     * @return 歌曲列表
     */
    @GetMapping("/tag/{tag}")
    @ApiOperation("按标签获取歌曲列表")
    public R<PageResult<Song>> getSongsByTag(@PathVariable String tag, 
                                            @RequestParam(defaultValue = "1") Long page, 
                                            @RequestParam(defaultValue = "20") Long size) {
        PageResult<Song> result = songService.getSongsByTag(tag, page, size);
        return R.success(result);
    }
}