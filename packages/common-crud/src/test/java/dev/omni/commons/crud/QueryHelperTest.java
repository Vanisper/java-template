package dev.omni.commons.crud;

import jakarta.persistence.Transient;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class QueryHelperTest {

    static class Rel {
        Long id;
        String name;
        Long getId() { return id; }
    }

    static class Sample {
        String code;
        @Search String name;
        @Search(fullLike = true) String remark;
        String blank;
        @Transient String token;
        Rel parent;
        List<String> tags;
        Long id;
        Boolean enabled;
    }

    @Test
    void describeMatchesSpecRules() {
        Sample f = new Sample();
        f.code = "A";
        f.name = "n";
        f.remark = "r";
        f.blank = "";
        f.token = "secret";
        f.parent = new Rel();
        f.parent.id = 9L;
        f.parent.name = "x";
        f.tags = List.of("a");
        f.id = 1L;
        f.enabled = true;

        List<QueryHelper.Criterion> cs = QueryHelper.describe(f);
        assertTrue(cs.stream().anyMatch(c -> c.path().equals("code") && c.mode() == QueryHelper.Mode.EQUAL && c.value().equals("A")));
        assertTrue(cs.stream().anyMatch(c -> c.path().equals("id") && c.mode() == QueryHelper.Mode.EQUAL && c.value().equals(1L)));
        assertTrue(cs.stream().anyMatch(c -> c.path().equals("enabled") && c.mode() == QueryHelper.Mode.EQUAL && c.value().equals(true)));
        assertTrue(cs.stream().anyMatch(c -> c.path().equals("name") && c.mode() == QueryHelper.Mode.LIKE_PREFIX));
        assertTrue(cs.stream().anyMatch(c -> c.path().equals("remark") && c.mode() == QueryHelper.Mode.LIKE_CONTAINS));
        assertTrue(cs.stream().noneMatch(c -> c.path().equals("blank") || c.path().equals("token") || c.path().equals("tags")));
        assertTrue(cs.stream().anyMatch(c -> c.path().equals("parent.id") && c.value().equals(9L)));
    }

    @Test
    void invalidSortFallsBackToIdDesc() {
        Sort sort = QueryHelper.resolveSort(Sample.class, "notAField", "ASC");
        assertEquals("id: DESC", sort.toString());
    }

    @Test
    void validSortFieldAccepted() {
        Sort sort = QueryHelper.resolveSort(Sample.class, "name", "ASC");
        assertEquals("name: ASC", sort.toString());
    }
}
