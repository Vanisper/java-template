package cn.xxb.admin.module.system.user;

import jakarta.persistence.*;
import lombok.Data;

import java.io.Serializable;

/**
 * <h1>用户角色关联</h1>
 * 用户与角色多对多中间表
 */
@Data
@Entity
@Table(name = "sys_user_role")
@IdClass(SysUserRole.UserRoleId.class)
public class SysUserRole {

    @Id
    @Column(name = "user_id")
    private Long userId;

    @Id
    @Column(name = "role_id")
    private Long roleId;

    /**
     * 复合主键
     */
    @Data
    public static class UserRoleId implements Serializable {
        private Long userId;
        private Long roleId;
    }
}
