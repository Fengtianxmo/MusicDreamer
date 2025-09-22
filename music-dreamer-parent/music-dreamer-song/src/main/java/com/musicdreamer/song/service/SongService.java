package com.musicdreamer.song.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.musicdreamer.common.entity.Song;
import com.musicdreamer.common.result.PageResult;

import java.util.List;

/**
 * 歌曲服务接口
 * 定义歌曲相关的业务方法
 */
public interface SongService extends IService<Song> {

    /**
     * 获取推荐歌曲
     * @param limit 限制数量
     * @return 推荐歌曲列表
     */
    List<Song> getRecommendSongs(Integer limit);

    /**
     * 获取歌曲排行榜
     * @param type 排行榜类型
     * @param limit 限制数量
     * @return 歌曲排行榜列表
     */
    List<Song> getSongRank(Integer type, Integer limit);

    /**
     * 搜索歌曲
     * @param keyword 搜索关键词
     * @param page 当前页码
     * @param size 每页数量
     * @return 分页搜索结果
     */
    PageResult<Song> searchSongs(String keyword, Long page, Long size);

    /**
     * 获取歌曲详情
     * @param id 歌曲ID
     * @return 歌曲详情
     */
    Song getSongDetail(Long id);

    /**
     * 增加歌曲播放量
     * @param id 歌曲ID
     * @return 操作结果
     */
    boolean increasePlayCount(Long id);

    /**
     * 获取歌曲歌词
     * @param id 歌曲ID
     * @return 歌词内容
     */
    String getSongLyrics(Long id);

    /**
     * 按歌手ID获取歌曲列表
     * @param singerId 歌手ID
     * @param page 当前页码
     * @param size 每页数量
     * @return 分页歌曲列表
     */
    PageResult<Song> getSongsBySingerId(Long singerId, Long page, Long size);

    /**
     * 按标签获取歌曲列表
     * @param tag 标签名称
     * @param page 当前页码
     * @param size 每页数量
     * @return 分页歌曲列表
     */
    PageResult<Song> getSongsByTag(String tag, Long page, Long size);
}