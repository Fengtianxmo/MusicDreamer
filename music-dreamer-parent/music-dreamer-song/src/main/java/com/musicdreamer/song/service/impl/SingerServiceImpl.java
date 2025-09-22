package com.musicdreamer.song.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.musicdreamer.common.entity.Singer;
import com.musicdreamer.common.result.PageResult;
import com.musicdreamer.song.mapper.SingerMapper;
import com.musicdreamer.song.service.SingerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 歌手服务实现类
 * 实现歌手相关的业务逻辑
 */
@Service
public class SingerServiceImpl extends ServiceImpl<SingerMapper, Singer> implements SingerService {

    @Autowired
    private SingerMapper singerMapper;

    @Override
    public List<Singer> getRecommendSingers(Integer limit) {
        // 根据歌手热度和最新添加时间进行推荐
        QueryWrapper<Singer> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("hot_value")
                   .orderByDesc("create_time")
                   .last("LIMIT " + limit);
        return singerMapper.selectList(queryWrapper);
    }

    @Override
    public Singer getSingerDetail(Long id) {
        return singerMapper.selectById(id);
    }

    @Override
    public PageResult<Singer> searchSingers(String keyword, Long page, Long size) {
        Page<Singer> singerPage = new Page<>(page, size);
        QueryWrapper<Singer> queryWrapper = new QueryWrapper<>();
        queryWrapper.like("singer_name", keyword)
                   .or().like("alias", keyword)
                   .orderByDesc("hot_value");
        Page<Singer> resultPage = singerMapper.selectPage(singerPage, queryWrapper);
        return new PageResult<>(resultPage.getTotal(), resultPage.getRecords());
    }

    @Override
    public List<Singer> getHotSingers(Integer limit) {
        QueryWrapper<Singer> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("hot_value")
                   .last("LIMIT " + limit);
        return singerMapper.selectList(queryWrapper);
    }

    @Override
    public PageResult<Singer> getSingersByGender(Integer gender, Long page, Long size) {
        Page<Singer> singerPage = new Page<>(page, size);
        QueryWrapper<Singer> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("gender", gender)
                   .orderByDesc("hot_value");
        Page<Singer> resultPage = singerMapper.selectPage(singerPage, queryWrapper);
        return new PageResult<>(resultPage.getTotal(), resultPage.getRecords());
    }

    @Override
    public PageResult<Singer> getSingersByNationality(String nationality, Long page, Long size) {
        Page<Singer> singerPage = new Page<>(page, size);
        QueryWrapper<Singer> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("nationality", nationality)
                   .orderByDesc("hot_value");
        Page<Singer> resultPage = singerMapper.selectPage(singerPage, queryWrapper);
        return new PageResult<>(resultPage.getTotal(), resultPage.getRecords());
    }
}