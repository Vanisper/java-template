package cn.xxb.admin.module.system.dict;

import dev.omni.commons.crud.BaseEntity;
import dev.omni.commons.crud.Search;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * <h1>系统字典</h1>
 * 树形字典实体，通过 parentId 构建层级结构，通过 scopeId 关联所属范围
 */
@Data
@Entity
@Table(name = "sys_dict")
@EqualsAndHashCode(callSuper = true)
public class SysDict extends BaseEntity {

    /** 父节点 ID，根节点为 null */
    @Column(name = "parent_id")
    private Long parentId;

    /** 所属范围 ID，关联 scope 表 */
    @Column(name = "scope_id")
    private Long scopeId;

    /** 字典类型，同一类型下为一组字典 */
    @Search
    @Column(name = "dict_type", nullable = false, length = 64)
    private String dictType;

    /** 字典键 */
    @Search
    @Column(name = "dict_key", nullable = false, length = 64)
    private String dictKey;

    /** 字典值 */
    @Column(name = "dict_value", length = 128)
    private String dictValue;

    /** 排序值，数值越小越靠前 */
    private Integer sort;

    /** 子字典列表，仅用于树构建结果，不持久化 */
    @Transient
    private List<SysDict> children;
}
