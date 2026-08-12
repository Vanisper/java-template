package dev.omni.commons.crud;

import jakarta.persistence.Transient;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EntityWriteSupportTest {

    static class Sample extends BaseEntity {
        String name;
        @ReadOnly String code;
        @Transient String token;
        String getName() { return name; }
        void setName(String name) { this.name = name; }
        String getCode() { return code; }
        void setCode(String code) { this.code = code; }
        String getToken() { return token; }
        void setToken(String token) { this.token = token; }
    }

    @Test
    void excludeReadOnlyClearsAnnotatedAndAuditFields() {
        Sample s = new Sample();
        s.setName("n");
        s.setCode("hack");
        s.setCreateTime(java.time.LocalDateTime.now());
        EntityWriteSupport.excludeReadOnly(s);
        assertEquals("n", s.getName());
        assertNull(s.getCode());
        assertNull(s.getCreateTime());
    }

    @Test
    void copyNonNullSkipsNullReadOnlyTransientAndId() {
        Sample dest = new Sample();
        dest.setId(1L);
        dest.setName("old");
        dest.setCode("keep");
        dest.setToken("t0");
        Sample src = new Sample();
        src.setId(99L);
        src.setName("new");
        src.setCode("ignored");
        src.setToken("t1");
        EntityWriteSupport.copyNonNull(src, dest);
        assertEquals(1L, dest.getId());
        assertEquals("new", dest.getName());
        assertEquals("keep", dest.getCode());
        assertEquals("t0", dest.getToken());
    }

    @Test
    void copyDoesNotOverwriteWithNull() {
        Sample dest = new Sample();
        dest.setName("old");
        Sample src = new Sample();
        src.setName(null);
        EntityWriteSupport.copyNonNull(src, dest);
        assertEquals("old", dest.getName());
    }
}
