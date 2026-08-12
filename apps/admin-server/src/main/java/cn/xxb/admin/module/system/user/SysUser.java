package cn.xxb.admin.module.system.user;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.omni.commons.crud.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Data;
import lombok.EqualsAndHashCode;

import cn.xxb.admin.module.system.role.SysRole;

import java.util.List;

/**
 * <h1>系统用户</h1>
 * 后台管理系统用户实体
 */
@Data
@Entity
@Table(name = "sys_user")
@EqualsAndHashCode(callSuper = true)
public class SysUser extends BaseEntity {

    /** 用户名，全局唯一 */
    @Column(unique = true, nullable = false, length = 64)
    private String username;

    /** 密码，BCrypt 加密存储 */
    @Column(nullable = false, length = 128)
    @JsonIgnore
    private String password;

    /** 昵称 */
    @Column(length = 64)
    private String nickname;

    /** 状态：1 启用，0 禁用 */
    @Column(nullable = false)
    private Integer status;

    /** 用户拥有的角色列表，仅用于数据传输，不持久化 */
    @Transient
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private List<SysRole> roles;

    /** 用户拥有的权限标识列表，仅用于数据传输，不持久化 */
    @Transient
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private List<String> permissions;
}
