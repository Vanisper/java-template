package cn.xxb.admin.module.system.menu;

import dev.omni.commons.crud.BaseEntity;
import dev.omni.commons.crud.Search;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * <h1>系统菜单</h1>
 * 树形菜单实体，通过 parentId 构建层级结构，通过 scopeId 关联所属范围
 */
@Data
@Entity
@Table(name = "sys_menu")
@EqualsAndHashCode(callSuper = true)
public class SysMenu extends BaseEntity {

    /** 父节点 ID，根节点为 null */
    @Column(name = "parent_id")
    private Long parentId;

    /** 所属范围 ID，关联 scope 表 */
    @Column(name = "scope_id")
    private Long scopeId;

    /** 菜单名称 */
    @Search
    @NotBlank(groups = Create.class)
    @Column(nullable = false, length = 64)
    private String name;

    /** 路由路径 */
    @Column(length = 128)
    private String path;

    /** 图标 */
    @Column(length = 64)
    private String icon;

    /** 排序值，数值越小越靠前 */
    private Integer sort;

    /**
     * 菜单类型：D 目录，M 菜单，B 按钮
     */
    @Column(nullable = false, length = 1)
    private String type;

    /** 权限标识，按钮类型使用 */
    @Column(length = 128)
    private String permission;

    /** 子菜单列表，仅用于树构建结果，不持久化 */
    @Transient
    private List<SysMenu> children;
}
