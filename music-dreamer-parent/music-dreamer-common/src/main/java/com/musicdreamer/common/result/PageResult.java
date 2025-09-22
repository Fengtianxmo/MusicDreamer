package com.musicdreamer.common.result;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 分页结果类
 * 用于封装分页查询的结果数据
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PageResult<T> implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 当前页码
     */
    private Long current;

    /**
     * 每页条数
     */
    private Long size;

    /**
     * 总条数
     */
    private Long total;

    /**
     * 总页数
     */
    private Long pages;

    /**
     * 分页数据列表
     */
    private List<T> records;

    /**
     * 是否有上一页
     */
    private Boolean hasPrevious;

    /**
     * 是否有下一页
     */
    private Boolean hasNext;

    /**
     * 构建分页结果
     * @param current 当前页码
     * @param size 每页条数
     * @param total 总条数
     * @param records 分页数据列表
     * @param <T> 数据类型
     * @return 分页结果
     */
    public static <T> PageResult<T> build(Long current, Long size, Long total, List<T> records) {
        PageResult<T> pageResult = new PageResult<>();
        pageResult.setCurrent(current);
        pageResult.setSize(size);
        pageResult.setTotal(total);
        pageResult.setRecords(records);
        
        // 计算总页数
        if (total > 0) {
            pageResult.setPages(total % size == 0 ? total / size : total / size + 1);
        } else {
            pageResult.setPages(0L);
        }
        
        // 判断是否有上一页和下一页
        pageResult.setHasPrevious(current > 1);
        pageResult.setHasNext(current < pageResult.getPages() && pageResult.getPages() > 0);
        
        return pageResult;
    }
}