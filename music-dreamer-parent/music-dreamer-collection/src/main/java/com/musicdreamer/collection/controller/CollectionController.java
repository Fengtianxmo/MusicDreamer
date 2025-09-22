package com.musicdreamer.collection.controller;

import com.musicdreamer.common.entity.Collection;
import com.musicdreamer.common.result.PageResult;
import com.musicdreamer.common.result.R;
import com.musicdreamer.collection.service.CollectionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 收藏控制器
 * 处理歌曲收藏、播放列表收藏等请求
 */
@RestController
@RequestMapping("/api/collection")
@Api(tags = "音乐收藏管理")
public class CollectionController {

    @Autowired
    private CollectionService collectionService;

    /**
     * 收藏歌曲或播放列表接口
     * @param collection 收藏信息
     * @return 收藏结果
     */
    @PostMapping
    @ApiOperation("收藏歌曲或播放列表")
    public R<Collection> addCollection(@RequestBody Collection collection) {
        Collection createdCollection = collectionService.addCollection(collection);
        return R.success(createdCollection);
    }

    /**
     * 取消收藏接口
     * @param id 收藏ID
     * @return 取消收藏结果
     */
    @DeleteMapping("/{id}")
    @ApiOperation("取消收藏")
    public R<Boolean> cancelCollection(@PathVariable Long id) {
        boolean result = collectionService.cancelCollection(id);
        return R.success(result);
    }

    /**
     * 获取用户收藏列表接口
     * @param userId 用户ID
     * @param type 收藏类型（1：歌曲，2：播放列表）
     * @param page 当前页码
     * @param size 每页数量
     * @return 用户收藏列表
     */
    @GetMapping("/user/{userId}")
    @ApiOperation("获取用户收藏列表")
    public R<PageResult<Collection>> getUserCollections(@PathVariable Long userId, 
                                                     @RequestParam Integer type, 
                                                     @RequestParam(defaultValue = "1") Long page, 
                                                     @RequestParam(defaultValue = "20") Long size) {
        PageResult<Collection> result = collectionService.getUserCollections(userId, type, page, size);
        return R.success(result);
    }

    /**
     * 检查是否已收藏接口
     * @param userId 用户ID
     * @param entityId 实体ID
     * @param type 收藏类型（1：歌曲，2：播放列表）
     * @return 是否已收藏
     */
    @GetMapping("/check")
    @ApiOperation("检查是否已收藏")
    public R<Boolean> checkCollection(@RequestParam Long userId, 
                                     @RequestParam Long entityId, 
                                     @RequestParam Integer type) {
        boolean isCollected = collectionService.checkCollection(userId, entityId, type);
        return R.success(isCollected);
    }

    /**
     * 获取收藏数量接口
     * @param entityId 实体ID
     * @param type 收藏类型（1：歌曲，2：播放列表）
     * @return 收藏数量
     */
    @GetMapping("/count")
    @ApiOperation("获取收藏数量")
    public R<Integer> getCollectionCount(@RequestParam Long entityId, @RequestParam Integer type) {
        Integer count = collectionService.getCollectionCount(entityId, type);
        return R.success(count);
    }
}