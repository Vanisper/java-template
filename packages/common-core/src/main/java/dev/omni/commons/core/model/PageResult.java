package dev.omni.commons.core.model;

import lombok.Data;

import java.util.Collections;
import java.util.List;

/**
 * 分页查询结果
 *
 * @param <T> 数据类型
 */
@Data
public class PageResult<T> {

    /** 总条数 */
    private long total;

    /** 当前页数据 */
    private List<T> list;

    /** 总页数 */
    private long pageCount;

    /** 当前页码 */
    private int pageNum;

    /** 每页条数 */
    private int pageSize;

    private PageResult() {}

    public static <T> PageResult<T> of(long total, List<T> list, int pageNum, int pageSize) {
        PageResult<T> result = new PageResult<>();
        result.total = total;
        result.list = list != null ? list : Collections.emptyList();
        result.pageNum = pageNum;
        result.pageSize = pageSize;
        result.pageCount = pageSize > 0 ? (total + pageSize - 1) / pageSize : 0;
        return result;
    }

    public static <T> PageResult<T> empty() {
        return of(0, Collections.emptyList(), 1, 20);
    }
}
