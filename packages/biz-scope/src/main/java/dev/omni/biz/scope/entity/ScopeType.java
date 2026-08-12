package dev.omni.biz.scope.entity;

import dev.omni.commons.crud.BaseEntity;
import dev.omni.commons.crud.Search;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * <h1>范围类型</h1>
 * 定义范围的动态分类，如菜单、字典、角色等，供业务模块引用 typeId 进行多维分组
 */
@Getter
@Setter
@Entity
@Table(name = "scope_type")
public class ScopeType extends BaseEntity {

    /** 类型编码，全局唯一，如 "MENU"、"DICT" */
    @Search
    @Column(unique = true, nullable = false)
    private String code;

    /** 类型名称，如 "菜单"、"字典" */
    @Search
    @Column(nullable = false)
    private String name;

    /** 排序值，数值越小越靠前 */
    private Integer sort;
}
