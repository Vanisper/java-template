package dev.omni.commons.crud;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CrudApiSupportTest {

    static class NoAnno {}

    @CrudApi
    static class AllOpen {}

    @CrudApi(exclude = CrudApi.Type.DELETE)
    static class NoDelete {}

    static class NoDeleteSubclass extends NoDelete {}

    @CrudApi(include = {CrudApi.Type.GET, CrudApi.Type.LIST})
    static class OnlyRead {}

    @Test
    void unlabeledAllowsAll() {
        assertTrue(CrudApiSupport.isAllowed(NoAnno.class, CrudApi.Type.DELETE));
    }

    @Test
    void excludeRemovesOne() {
        assertTrue(CrudApiSupport.isAllowed(NoDelete.class, CrudApi.Type.GET));
        assertFalse(CrudApiSupport.isAllowed(NoDelete.class, CrudApi.Type.DELETE));
    }

    @Test
    void subclassInheritsCrudApiFromSuperclass() {
        assertFalse(CrudApiSupport.isAllowed(NoDeleteSubclass.class, CrudApi.Type.DELETE));
    }

    @Test
    void includeWinsOverDefault() {
        assertTrue(CrudApiSupport.isAllowed(OnlyRead.class, CrudApi.Type.GET));
        assertFalse(CrudApiSupport.isAllowed(OnlyRead.class, CrudApi.Type.CREATE));
    }
}
