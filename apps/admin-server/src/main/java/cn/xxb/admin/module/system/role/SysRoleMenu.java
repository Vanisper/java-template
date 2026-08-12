package cn.xxb.admin.module.system.role;

import jakarta.persistence.*;
import lombok.Data;

import java.io.Serializable;

/**
 * <h1>角色菜单关联</h1>
 * 角色与菜单的多对多中间表
 */
@Data
@Entity
@Table(name = "sys_role_menu")
@IdClass(SysRoleMenu.RoleMenuId.class)
public class SysRoleMenu {

    @Id
    @Column(name = "role_id")
    private Long roleId;

    @Id
    @Column(name = "menu_id")
    private Long menuId;

    /**
     * 复合主键
     */
    @Data
    public static class RoleMenuId implements Serializable {
        private Long roleId;
        private Long menuId;
    }
}
