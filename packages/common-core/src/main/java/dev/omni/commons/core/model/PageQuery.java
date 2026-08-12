package dev.omni.commons.core.model;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class PageQuery<E> extends QueryRequest<E> {
    private int pageNum = 1;
    private int pageSize = 20;

    public int getOffset() {
        return (pageNum - 1) * pageSize;
    }
}
