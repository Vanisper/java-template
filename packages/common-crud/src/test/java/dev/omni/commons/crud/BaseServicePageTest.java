package dev.omni.commons.crud;

import dev.omni.commons.core.exception.BizException;
import dev.omni.commons.core.model.PageQuery;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BaseServicePageTest {

    static class TestEntity extends BaseEntity {}

    static class TestService extends BaseService<TestEntity> {}

    @Test
    void pageSizeLessThanOneThrows400() {
        TestService service = new TestService();
        PageQuery<TestEntity> query = new PageQuery<>();
        query.setPageSize(0);

        BizException ex = assertThrows(BizException.class, () -> service.page(query));

        assertEquals(400, ex.getCode());
        assertEquals("pageSize 必须大于 0", ex.getMessage());
    }
}
