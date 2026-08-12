package cn.xxb.admin.module.system.role;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * <h1>角色菜单关联仓库</h1>
 */
public interface SysRoleMenuRepository extends JpaRepository<SysRoleMenu, SysRoleMenu.RoleMenuId> {

    /**
     * 根据角色 ID 查找关联记录
     *
     * @param roleId 角色 ID
     * @return 关联记录列表
     */
    List<SysRoleMenu> findByRoleId(Long roleId);

    /**
     * 根据角色 ID 删除所有关联记录
     *
     * @param roleId 角色 ID
     */
    void deleteByRoleId(Long roleId);
}
