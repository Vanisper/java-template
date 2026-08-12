package cn.xxb.admin.module.system.role;

import dev.omni.commons.crud.BaseEntity;
import dev.omni.commons.crud.Search;
import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <h1>系统角色</h1>
 * 后台管理系统角色实体
 */
@Data
@Entity
@Table(name = "sys_role")
@EqualsAndHashCode(callSuper = true)
public class SysRole extends BaseEntity {

    /** 角色名称 */
    @Search
    @NotBlank(groups = Create.class)
    @Column(nullable = false, length = 64)
    private String name;

    /** 角色编码，全局唯一 */
    @Search
    @NotBlank(groups = Create.class)
    @Column(unique = true, nullable = false, length = 64)
    private String code;

    /** 排序值，数值越小越靠前 */
    private Integer sort;
}
