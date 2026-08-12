package cn.xxb.admin.module.system.role;

import dev.omni.commons.crud.BaseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * <h1>角色服务</h1>
 * 提供角色 CRUD 及角色菜单关联管理
 */
@Slf4j
@Service
public class RoleService extends BaseService<SysRole> {

    @Autowired
    private SysRoleMenuRepository roleMenuRepository;

    @Override
    protected void afterGet(SysRole entity) {
        // 可以在此加载角色关联的菜单 ID 列表
    }

    /**
     * 分配角色菜单
     */
    @Transactional
    public void assignMenus(Long roleId, List<Long> menuIds) {
        SysRole role = get(roleId);
        roleMenuRepository.deleteByRoleId(roleId);
        if (menuIds != null && !menuIds.isEmpty()) {
            for (Long menuId : menuIds) {
                SysRoleMenu rm = new SysRoleMenu();
                rm.setRoleId(roleId);
                rm.setMenuId(menuId);
                roleMenuRepository.save(rm);
            }
        }
        log.info("角色 [{}] 分配菜单: {}", role.getName(), menuIds);
    }
}
