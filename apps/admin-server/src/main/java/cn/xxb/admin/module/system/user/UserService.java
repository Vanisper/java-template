package cn.xxb.admin.module.system.user;

import cn.xxb.admin.security.AdminUserDetails;
import dev.omni.commons.core.exception.BizException;
import dev.omni.commons.crud.BaseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;

/**
 * <h1>用户服务</h1>
 * 提供用户 CRUD、认证加载及用户角色关联管理
 */
@Slf4j
@Service
public class UserService extends BaseService<SysUser> implements UserDetailsService {

    @Autowired
    private SysUserRepository userRepository;

    @Autowired
    private SysUserRoleRepository userRoleRepository;

    @Autowired
    private cn.xxb.admin.module.system.role.SysRoleRepository roleRepository;

    @Autowired
    private cn.xxb.admin.module.system.role.SysRoleMenuRepository roleMenuRepository;

    @Autowired
    private cn.xxb.admin.module.system.menu.SysMenuRepository menuRepository;

    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder();

    private static final ThreadLocal<String> STORED_PASSWORD_HASH = new ThreadLocal<>();

    /**
     * 根据用户名加载 UserDetails，供 Spring Security 认证使用
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        SysUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("用户不存在: " + username));
        List<String> roles = loadUserRoles(user.getId());
        List<String> permissions = loadUserPermissions(user.getId());
        return new AdminUserDetails(user, roles, permissions);
    }

    /**
     * 加载用户的角色编码列表
     */
    public List<String> loadUserRoles(Long userId) {
        List<SysUserRole> userRoles = userRoleRepository.findByUserId(userId);
        if (userRoles.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> roleIds = userRoles.stream().map(SysUserRole::getRoleId).toList();
        return roleRepository.findAllById(roleIds).stream()
                .map(cn.xxb.admin.module.system.role.SysRole::getCode)
                .toList();
    }

    /**
     * 加载用户的权限标识列表
     */
    public List<String> loadUserPermissions(Long userId) {
        List<SysUserRole> userRoles = userRoleRepository.findByUserId(userId);
        if (userRoles.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> roleIds = userRoles.stream().map(SysUserRole::getRoleId).toList();
        List<cn.xxb.admin.module.system.role.SysRoleMenu> roleMenus = roleIds.stream()
                .flatMap(roleId -> roleMenuRepository.findByRoleId(roleId).stream())
                .toList();
        if (roleMenus.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> menuIds = roleMenus.stream().map(cn.xxb.admin.module.system.role.SysRoleMenu::getMenuId).distinct().toList();
        return menuRepository.findAllById(menuIds).stream()
                .map(cn.xxb.admin.module.system.menu.SysMenu::getPermission)
                .filter(StringUtils::hasText)
                .distinct()
                .toList();
    }

    @Override
    protected void beforeCreate(SysUser entity) {
        if (userRepository.existsByUsername(entity.getUsername())) {
            throw BizException.of(400, "用户名已存在");
        }
        if (entity.getStatus() == null) {
            entity.setStatus(1);
        }
        entity.setPassword(ENCODER.encode(entity.getPassword()));
    }

    @Override
    @Transactional
    public void update(SysUser entity) {
        try {
            if (entity.getId() != null && entity.getPassword() != null && !StringUtils.hasText(entity.getPassword())) {
                STORED_PASSWORD_HASH.set(get(entity.getId()).getPassword());
            }
            super.update(entity);
        } finally {
            STORED_PASSWORD_HASH.remove();
        }
    }

    @Override
    protected void beforeUpdate(SysUser entity, SysUser exist) {
        if (StringUtils.hasText(entity.getPassword())) {
            exist.setPassword(ENCODER.encode(entity.getPassword()));
        } else {
            String stored = STORED_PASSWORD_HASH.get();
            if (stored != null) {
                exist.setPassword(stored);
            }
        }
    }

    @Override
    protected void afterGet(SysUser entity) {
        // 加载角色和权限到 transient 字段
        entity.setRoles(loadUserRoleEntities(entity.getId()));
        entity.setPermissions(loadUserPermissions(entity.getId()));
    }

    /**
     * 加载用户的角色实体列表
     */
    private List<cn.xxb.admin.module.system.role.SysRole> loadUserRoleEntities(Long userId) {
        List<SysUserRole> userRoles = userRoleRepository.findByUserId(userId);
        if (userRoles.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> roleIds = userRoles.stream().map(SysUserRole::getRoleId).toList();
        return roleRepository.findAllById(roleIds);
    }

    /**
     * 分配用户角色
     */
    @Transactional
    public void assignRoles(Long userId, List<Long> roleIds) {
        SysUser user = get(userId);
        userRoleRepository.deleteByUserId(userId);
        if (roleIds != null && !roleIds.isEmpty()) {
            for (Long roleId : roleIds) {
                SysUserRole ur = new SysUserRole();
                ur.setUserId(userId);
                ur.setRoleId(roleId);
                userRoleRepository.save(ur);
            }
        }
        log.info("用户 [{}] 分配角色: {}", user.getUsername(), roleIds);
    }
}
