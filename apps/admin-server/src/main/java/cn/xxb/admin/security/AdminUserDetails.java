package cn.xxb.admin.security;

import cn.xxb.admin.module.system.user.SysUser;
import dev.omni.commons.security.core.SecurityUser;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * <h1>管理后台用户详情</h1>
 * 同时实现 SecurityUser（供 common-security 内部使用）和 UserDetails（供 Spring Security 使用）
 */
@Getter
public class AdminUserDetails implements SecurityUser, UserDetails {

    private final SysUser user;
    private final List<String> roles;
    private final List<String> permissions;

    public AdminUserDetails(SysUser user, List<String> roles, List<String> permissions) {
        this.user = user;
        this.roles = roles != null ? roles : List.of();
        this.permissions = permissions != null ? permissions : List.of();
    }

    @Override
    public Long getId() {
        return user.getId();
    }

    @Override
    public String getUsername() {
        return user.getUsername();
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public Collection<String> getRoles() {
        return roles;
    }

    @Override
    public Collection<String> getPermissions() {
        return permissions;
    }

    // ===== UserDetails 实现 =====

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Stream.concat(
                roles.stream().map(r -> new SimpleGrantedAuthority("ROLE_" + r)),
                permissions.stream().map(SimpleGrantedAuthority::new)
        ).collect(Collectors.toList());
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return user.getStatus() != null && user.getStatus() == 1;
    }
}
