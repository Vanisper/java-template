package dev.omni.commons.core.tree;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public final class TreeUtil {

    private TreeUtil() {}

    public static <T extends ITree<T>> List<T> buildTree(List<T> flatList) {
        if (flatList == null || flatList.isEmpty()) {
            return new ArrayList<>();
        }
        Map<Long, List<T>> byParent = flatList.stream()
                .filter(n -> n.getParentId() != null)
                .collect(Collectors.groupingBy(ITree::getParentId));
        List<T> roots = flatList.stream()
                .filter(n -> n.getParentId() == null)
                .sorted(sortOrder())
                .collect(Collectors.toCollection(ArrayList::new));
        for (T root : roots) {
            fill(root, byParent);
        }
        return roots;
    }

    private static <T extends ITree<T>> void fill(T parent, Map<Long, List<T>> byParent) {
        List<T> children = byParent.getOrDefault(parent.getId(), new ArrayList<>());
        children.sort(sortOrder());
        parent.setChildren(children);
        for (T child : children) {
            fill(child, byParent);
        }
    }

    private static <T extends ITree<T>> Comparator<T> sortOrder() {
        return Comparator.comparing(T::getSort, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(n -> Objects.requireNonNullElse(n.getId(), 0L));
    }
}
