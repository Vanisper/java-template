package dev.omni.commons.core.tree;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TreeUtilTest {

    static class Node implements ITree<Node> {
        private Long id;
        private Long parentId;
        private Integer sort;
        private List<Node> children;

        Node(Long id, Long parentId, Integer sort) {
            this.id = id;
            this.parentId = parentId;
            this.sort = sort;
        }

        @Override public Long getId() { return id; }
        @Override public Long getParentId() { return parentId; }
        @Override public Integer getSort() { return sort; }
        @Override public List<Node> getChildren() { return children; }
        @Override public void setChildren(List<Node> children) { this.children = children; }
    }

    @Test
    void emptyListReturnsEmpty() {
        assertTrue(TreeUtil.buildTree(List.<Node>of()).isEmpty());
        assertTrue(TreeUtil.buildTree(null).isEmpty());
    }

    @Test
    void singleRootHasEmptyChildren() {
        Node root = new Node(1L, null, 1);
        List<Node> tree = TreeUtil.buildTree(List.of(root));
        assertEquals(1, tree.size());
        assertEquals(1L, tree.get(0).getId());
        assertNotNull(tree.get(0).getChildren());
        assertTrue(tree.get(0).getChildren().isEmpty());
    }

    @Test
    void nestedChildrenAreAttachedAndSorted() {
        Node root = new Node(1L, null, 1);
        Node c2 = new Node(3L, 1L, 2);
        Node c1 = new Node(2L, 1L, 1);
        Node gc = new Node(4L, 2L, null);
        List<Node> tree = TreeUtil.buildTree(List.of(c2, gc, root, c1));
        assertEquals(1, tree.size());
        assertEquals(List.of(2L, 3L), tree.get(0).getChildren().stream().map(Node::getId).toList());
        assertEquals(4L, tree.get(0).getChildren().get(0).getChildren().get(0).getId());
    }

    @Test
    void multipleRootsSortedBySortNullsLast() {
        Node a = new Node(1L, null, 2);
        Node b = new Node(2L, null, 1);
        Node c = new Node(3L, null, null);
        List<Node> tree = TreeUtil.buildTree(new ArrayList<>(List.of(a, c, b)));
        assertEquals(List.of(2L, 1L, 3L), tree.stream().map(Node::getId).toList());
    }
}
