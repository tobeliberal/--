package com.supermarket.vo;

import lombok.Data;
import java.util.List;

/**
 * 分页结果类
 */
@Data
public class PageResult<T> {
    private long total;           // 总记录数
    private List<T> records;      // 数据列表
    private long pageNum;         // 当前页码
    private long pageSize;        // 每页大小
    private long pages;           // 总页数
    private boolean hasNext;      // 是否有下一页
    private boolean hasPrevious;  // 是否有上一页
    
    /**
     * 成功响应静态方法
     */
    public static <T> PageResult<T> success(long total, List<T> records, long pageNum, long pageSize) {
        PageResult<T> result = new PageResult<>();
        result.setTotal(total);
        result.setRecords(records);
        result.setPageNum(pageNum);
        result.setPageSize(pageSize);
        result.setPages((total + pageSize - 1) / pageSize); // 计算总页数
        result.setHasNext(pageNum < result.getPages());
        result.setHasPrevious(pageNum > 1);
        return result;
    }
    
    /**
     * 通过Page对象创建分页结果
     */
    public static <T> PageResult<T> success(List<T> records, int pageNum, int pageSize, int total) {
        return success(total, records, pageNum, pageSize);
    }
}