package com.musicdreamer.song.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.musicdreamer.common.entity.Singer;
import com.musicdreamer.common.result.PageResult;

import java.util.List;

/**
 * 歌手服务接口
 * 定义歌手相关的业务方法
 */
public interface SingerService extends IService<Singer> {

    /**
     * 获取推荐歌手
     * @param limit 限制数量
     * @return 推荐歌手列表
     */
    List<Singer> getRecommendSingers(Integer limit);

    /**
     * 获取歌手详情
     * @param id 歌手ID
     * @return 歌手详情
     */
    Singer getSingerDetail(Long id);

    /**
     * 搜索歌手
     * @param keyword 搜索关键词
     * @param page 当前页码
     * @param size 每页数量
     * @return 分页搜索结果
     */
    PageResult<Singer> searchSingers(String keyword, Long page, Long size);

    /**
     * 获取热门歌手
     * @param limit 限制数量
     * @return 热门歌手列表
     */
    List<Singer> getHotSingers(Integer limit);

    /**
     * 按性别获取歌手列表
     * @param gender 性别
     * @param page 当前页码
     * @param size 每页数量
     * @return 分页歌手列表
     */
    PageResult<Singer> getSingersByGender(Integer gender, Long page, Long size);

    /**
     * 按地区获取歌手列表
     * @param nationality 国籍/地区
     * @param page 当前页码
     * @param size 每页数量
     * @return 分页歌手列表
     */
    PageResult<Singer> getSingersByNationality(String nationality, Long page, Long size);
}