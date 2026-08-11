package dev.omni.commons.core.model;

import lombok.Data;

/**
 * 分页查询请求基类
 */
@Data
public class PageQuery {

    /** 当前页码，从 1 开始 */
    private int pageNum = 1;

    /** 每页条数 */
    private int pageSize = 20;

    public int getOffset() {
        return (pageNum - 1) * pageSize;
    }
}
