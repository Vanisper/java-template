package cn.xxb.admin.module.system.menu;

import dev.omni.commons.crud.BaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <h1>菜单服务</h1>
 * 提供菜单 CRUD 及树形结构查询
 */
@Service
public class MenuService extends BaseService<SysMenu> {

    @Autowired
    private SysMenuRepository menuRepository;

    /**
     * 构建菜单树，以指定 parentId 为根
     *
     * @param parentId 根节点 parentId，null 表示从根节点开始
     * @return 菜单树
     */
    public List<SysMenu> buildTree(Long parentId) {
        List<SysMenu> all;
        if (parentId == null) {
            all = menuRepository.findByTypeNotOrderBySortAsc("B");
        } else {
            all = menuRepository.findByParentIdOrderBySortAsc(parentId);
        }
        return buildChildren(all, parentId);
    }

    /**
     * 根据范围 ID 构建菜单树
     *
     * @param scopeId 范围 ID
     * @return 菜单树
     */
    public List<SysMenu> buildTreeByScope(Long scopeId) {
        List<SysMenu> all = menuRepository.findByScopeId(scopeId);
        return buildChildren(all, null);
    }

    /**
     * 递归构建子树
     */
    private List<SysMenu> buildChildren(List<SysMenu> all, Long parentId) {
        Map<Long, List<SysMenu>> childrenMap = all.stream()
                .filter(m -> m.getParentId() != null)
                .collect(Collectors.groupingBy(SysMenu::getParentId));

        List<SysMenu> roots;
        if (parentId == null) {
            roots = all.stream()
                    .filter(m -> m.getParentId() == null)
                    .collect(Collectors.toList());
        } else {
            roots = childrenMap.getOrDefault(parentId, new ArrayList<>());
        }

        for (SysMenu menu : roots) {
            menu.setChildren(buildTreeRecursive(menu, childrenMap));
        }
        return roots;
    }

    private List<SysMenu> buildTreeRecursive(SysMenu parent, Map<Long, List<SysMenu>> childrenMap) {
        List<SysMenu> children = childrenMap.getOrDefault(parent.getId(), new ArrayList<>());
        for (SysMenu child : children) {
            child.setChildren(buildTreeRecursive(child, childrenMap));
        }
        return children;
    }
}
