package dev.omni.commons.scope.util;

import dev.omni.commons.scope.entity.Scope;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <h1>范围树构建工具</h1>
 * 将扁平的范围列表转换为树形结构，通过内部递归算法将 parentId 关联解析为父子层级，
 * 子节点按 sort 升序排列并填充到 {@link Scope#getChildren()} 中
 */
public class ScopeTreeBuilder {

    private ScopeTreeBuilder() {
        // 工具类，禁止实例化
    }

    /**
     * 将扁平的范围列表构建为树形结构（返回根节点列表）
     *
     * @param flatList 扁平的范围列表
     * @return 树形结构的根节点列表，每个节点的 children 已递归填充
     */
    public static List<Scope> buildTree(List<Scope> flatList) {
        if (flatList == null || flatList.isEmpty()) {
            return new ArrayList<>();
        }

        // 按 parentId 分组
        Map<Long, List<Scope>> parentIdMap = flatList.stream()
                .filter(s -> s.getParentId() != null)
                .collect(Collectors.groupingBy(
                        Scope::getParentId,
                        Collectors.mapping(s -> s, Collectors.toList())
                ));

        // 提取根节点
        List<Scope> roots = flatList.stream()
                .filter(s -> s.getParentId() == null)
                .sorted(Comparator.comparing(Scope::getSort, Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());

        // 为每个根节点递归填充子节点
        for (Scope root : roots) {
            fillChildren(root, parentIdMap);
        }

        return roots;
    }

    /**
     * 递归填充子节点，按 sort 升序排列
     */
    private static void fillChildren(Scope parent, Map<Long, List<Scope>> parentIdMap) {
        List<Scope> children = parentIdMap.get(parent.getId());
        if (children != null) {
            children.sort(Comparator.comparing(Scope::getSort, Comparator.nullsLast(Comparator.naturalOrder())));
            for (Scope child : children) {
                fillChildren(child, parentIdMap);
            }
        }
    }
}
