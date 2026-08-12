package cn.xxb.admin.config;

import cn.xxb.admin.module.system.menu.SysMenu;
import cn.xxb.admin.module.system.menu.SysMenuRepository;
import cn.xxb.admin.module.system.role.*;
import cn.xxb.admin.module.system.user.SysUser;
import cn.xxb.admin.module.system.user.SysUserRepository;
import cn.xxb.admin.module.system.user.SysUserRole;
import cn.xxb.admin.module.system.user.SysUserRoleRepository;
import dev.omni.commons.scope.entity.Scope;
import dev.omni.commons.scope.entity.ScopeType;
import dev.omni.commons.scope.repository.ScopeRepository;
import dev.omni.commons.scope.repository.ScopeTypeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * <h1>数据初始化器</h1>
 * 在 dev profile 下自动创建默认的 ScopeType、Scope、Admin 用户和角色
 */
@Slf4j
@Component
@Profile("dev")
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final ScopeTypeRepository scopeTypeRepository;
    private final ScopeRepository scopeRepository;
    private final SysUserRepository userRepository;
    private final SysRoleRepository roleRepository;
    private final SysMenuRepository menuRepository;
    private final SysUserRoleRepository userRoleRepository;
    private final SysRoleMenuRepository roleMenuRepository;

    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder();

    @Override
    @Transactional
    public void run(String... args) {
        log.info("========== 开始初始化默认数据 ==========");

        // 1. 创建默认 ScopeType
        ScopeType menuType = createScopeTypeIfAbsent("MENU", "菜单", 1);
        ScopeType dictType = createScopeTypeIfAbsent("DICT", "字典", 2);

        // 2. 创建默认 Scope
        Scope adminScope = createScopeIfAbsent(null, menuType.getId(), "admin", "管理后台", 1);
        createScopeIfAbsent(null, dictType.getId(), "admin", "管理后台", 1);

        // 3. 创建默认菜单
        SysMenu systemMenu = createMenuIfAbsent(null, adminScope.getId(), "系统管理", "/system", "setting", 1, "D", null);
        SysMenu userMenu = createMenuIfAbsent(systemMenu.getId(), adminScope.getId(), "用户管理", "/system/user", "user", 1, "M", "system:user:list");
        SysMenu roleMenu = createMenuIfAbsent(systemMenu.getId(), adminScope.getId(), "角色管理", "/system/role", "user-group", 2, "M", "system:role:list");
        SysMenu menuManage = createMenuIfAbsent(systemMenu.getId(), adminScope.getId(), "菜单管理", "/system/menu", "menu", 3, "M", "system:menu:list");
        SysMenu dictMenu = createMenuIfAbsent(systemMenu.getId(), adminScope.getId(), "字典管理", "/system/dict", "dict", 4, "M", "system:dict:list");

        createMenuIfAbsent(userMenu.getId(), adminScope.getId(), "用户新增", null, null, 1, "B", "system:user:create");
        createMenuIfAbsent(userMenu.getId(), adminScope.getId(), "用户编辑", null, null, 2, "B", "system:user:update");
        createMenuIfAbsent(userMenu.getId(), adminScope.getId(), "用户删除", null, null, 3, "B", "system:user:delete");

        // 4. 创建 Admin 角色
        SysRole adminRole = createRoleIfAbsent("管理员", "admin", 1);
        // 将全部菜单分配给 Admin 角色
        for (SysMenu menu : menuRepository.findAll()) {
            SysRoleMenu rm = new SysRoleMenu();
            rm.setRoleId(adminRole.getId());
            rm.setMenuId(menu.getId());
            roleMenuRepository.save(rm);
        }

        // 5. 创建 Admin 用户
        SysUser adminUser = createUserIfAbsent("admin", ENCODER.encode("admin123"), "系统管理员", 1);
        SysUserRole ur = new SysUserRole();
        ur.setUserId(adminUser.getId());
        ur.setRoleId(adminRole.getId());
        userRoleRepository.save(ur);

        log.info("========== 默认数据初始化完成 ==========");
    }

    private ScopeType createScopeTypeIfAbsent(String code, String name, int sort) {
        return scopeTypeRepository.findByCode(code).orElseGet(() -> {
            ScopeType st = new ScopeType();
            st.setCode(code);
            st.setName(name);
            st.setSort(sort);
            ScopeType saved = scopeTypeRepository.save(st);
            log.info("创建 ScopeType: {} ({})", name, code);
            return saved;
        });
    }

    private Scope createScopeIfAbsent(Long parentId, Long typeId, String code, String name, int sort) {
        var existing = scopeRepository.findByTypeIdAndParentId(typeId, parentId);
        if (!existing.isEmpty()) {
            return existing.get(0);
        }
        Scope scope = new Scope();
        scope.setParentId(parentId);
        scope.setTypeId(typeId);
        scope.setCode(code);
        scope.setName(name);
        scope.setSort(sort);
        Scope saved = scopeRepository.save(scope);
        log.info("创建 Scope: {} ({})", name, code);
        return saved;
    }

    private SysMenu createMenuIfAbsent(Long parentId, Long scopeId, String name, String path, String icon, int sort, String type, String permission) {
        var existing = menuRepository.findByParentIdAndScopeIdOrderBySortAsc(parentId, scopeId);
        for (SysMenu m : existing) {
            if (m.getName().equals(name)) {
                return m;
            }
        }
        SysMenu menu = new SysMenu();
        menu.setParentId(parentId);
        menu.setScopeId(scopeId);
        menu.setName(name);
        menu.setPath(path);
        menu.setIcon(icon);
        menu.setSort(sort);
        menu.setType(type);
        menu.setPermission(permission);
        SysMenu saved = menuRepository.save(menu);
        log.info("创建菜单: {}", name);
        return saved;
    }

    private SysRole createRoleIfAbsent(String name, String code, int sort) {
        return roleRepository.findByCode(code).orElseGet(() -> {
            SysRole role = new SysRole();
            role.setName(name);
            role.setCode(code);
            role.setSort(sort);
            SysRole saved = roleRepository.save(role);
            log.info("创建角色: {} ({})", name, code);
            return saved;
        });
    }

    private SysUser createUserIfAbsent(String username, String encodedPassword, String nickname, int status) {
        return userRepository.findByUsername(username).orElseGet(() -> {
            SysUser user = new SysUser();
            user.setUsername(username);
            user.setPassword(encodedPassword);
            user.setNickname(nickname);
            user.setStatus(status);
            SysUser saved = userRepository.save(user);
            log.info("创建用户: {} ({})", username, nickname);
            return saved;
        });
    }
}
