package dev.omni.biz.scope.entity;

import dev.omni.commons.core.tree.ITree;
import dev.omni.commons.crud.BaseEntity;
import dev.omni.commons.crud.Search;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * <h1>范围</h1>
 * 树形范围实体，通过 parentId 构建层级结构，关联 {@link ScopeType} 进行分类
 */
@Getter
@Setter
@Entity
@Table(name = "scope")
public class Scope extends BaseEntity implements ITree<Scope> {

    /** 父节点 ID，根节点为 null */
    @Column(name = "parent_id")
    private Long parentId;

    /** 关联的范围类型 ID，对应 {@link ScopeType#getId()} */
    @Column(name = "type_id", nullable = false)
    private Long typeId;

    /** 范围编码 */
    @Search
    @Column(nullable = false)
    private String code;

    /** 范围名称 */
    @Search
    @Column(nullable = false)
    private String name;

    /** 排序值，数值越小越靠前 */
    private Integer sort;

    /** 子范围列表，仅用于树构建结果，不持久化 */
    @Transient
    private List<Scope> children;
}
