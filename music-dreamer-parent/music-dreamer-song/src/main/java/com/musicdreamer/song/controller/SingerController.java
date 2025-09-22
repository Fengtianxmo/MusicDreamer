package com.musicdreamer.song.controller;

import com.musicdreamer.common.entity.Singer;
import com.musicdreamer.common.result.PageResult;
import com.musicdreamer.common.result.R;
import com.musicdreamer.song.service.SingerService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 歌手控制器
 * 处理推荐歌手、歌手详情查询等请求
 */
@RestController
@RequestMapping("/api/singer")
@Api(tags = "歌手管理")
public class SingerController {

    @Autowired
    private SingerService singerService;

    /**
     * 推荐歌手接口
     * @param limit 限制数量
     * @return 推荐歌手列表
     */
    @GetMapping("/recommend")
    @ApiOperation("推荐歌手")
    public R<List<Singer>> getRecommendSingers(@RequestParam(defaultValue = "20") Integer limit) {
        List<Singer> singers = singerService.getRecommendSingers(limit);
        return R.success(singers);
    }

    /**
     * 歌手详情查询接口
     * @param id 歌手ID
     * @return 歌手详情
     */
    @GetMapping("/{id}")
    @ApiOperation("歌手详情查询")
    public R<Singer> getSingerDetail(@PathVariable Long id) {
        Singer singer = singerService.getSingerDetail(id);
        return R.success(singer);
    }

    /**
     * 歌手搜索接口
     * @param keyword 搜索关键词
     * @param page 当前页码
     * @param size 每页数量
     * @return 搜索结果
     */
    @GetMapping("/search")
    @ApiOperation("歌手搜索")
    public R<PageResult<Singer>> searchSingers(@RequestParam String keyword, 
                                              @RequestParam(defaultValue = "1") Long page, 
                                              @RequestParam(defaultValue = "20") Long size) {
        PageResult<Singer> result = singerService.searchSingers(keyword, page, size);
        return R.success(result);
    }

    /**
     * 获取热门歌手接口
     * @param limit 限制数量
     * @return 热门歌手列表
     */
    @GetMapping("/hot")
    @ApiOperation("热门歌手")
    public R<List<Singer>> getHotSingers(@RequestParam(defaultValue = "20") Integer limit) {
        List<Singer> singers = singerService.getHotSingers(limit);
        return R.success(singers);
    }

    /**
     * 按性别获取歌手列表接口
     * @param gender 性别（0：女，1：男，2：组合）
     * @param page 当前页码
     * @param size 每页数量
     * @return 歌手列表
     */
    @GetMapping("/gender/{gender}")
    @ApiOperation("按性别获取歌手列表")
    public R<PageResult<Singer>> getSingersByGender(@PathVariable Integer gender, 
                                                  @RequestParam(defaultValue = "1") Long page, 
                                                  @RequestParam(defaultValue = "20") Long size) {
        PageResult<Singer> result = singerService.getSingersByGender(gender, page, size);
        return R.success(result);
    }

    /**
     * 按地区获取歌手列表接口
     * @param nationality 国籍/地区
     * @param page 当前页码
     * @param size 每页数量
     * @return 歌手列表
     */
    @GetMapping("/nationality/{nationality}")
    @ApiOperation("按地区获取歌手列表")
    public R<PageResult<Singer>> getSingersByNationality(@PathVariable String nationality, 
                                                       @RequestParam(defaultValue = "1") Long page, 
                                                       @RequestParam(defaultValue = "20") Long size) {
        PageResult<Singer> result = singerService.getSingersByNationality(nationality, page, size);
        return R.success(result);
    }
}