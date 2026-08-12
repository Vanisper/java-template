package dev.omni.commons.core.tree;

import java.util.List;

public interface ITree<T extends ITree<T>> {
    Long getId();
    Long getParentId();
    Integer getSort();
    List<T> getChildren();
    void setChildren(List<T> children);
}
