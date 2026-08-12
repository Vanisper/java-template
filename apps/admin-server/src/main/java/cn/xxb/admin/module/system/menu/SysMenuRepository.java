package cn.xxb.admin.module.system.menu;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

/**
 * <h1>菜单仓库</h1>
 */
public interface SysMenuRepository extends JpaRepository<SysMenu, Long>, JpaSpecificationExecutor<SysMenu> {

    /**
     * 根据父节点 ID 查找子菜单
     *
     * @param parentId 父节点 ID
     * @return 子菜单列表
     */
    List<SysMenu> findByParentIdOrderBySortAsc(Long parentId);

    /**
     * 根据范围 ID 查找菜单
     *
     * @param scopeId 范围 ID
     * @return 菜单列表
     */
    List<SysMenu> findByScopeId(Long scopeId);

    /**
     * 根据父节点 ID 和范围 ID 查找菜单
     *
     * @param parentId 父节点 ID
     * @param scopeId  范围 ID
     * @return 菜单列表
     */
    List<SysMenu> findByParentIdAndScopeIdOrderBySortAsc(Long parentId, Long scopeId);

    /**
     * 查找所有非按钮类型的菜单
     *
     * @param type 菜单类型
     * @return 菜单列表
     */
    List<SysMenu> findByTypeNotOrderBySortAsc(String type);
}
