package dev.omni.commons.crud;

import dev.omni.commons.core.model.PageQuery;
import dev.omni.commons.core.model.PageResult;
import dev.omni.commons.core.model.QueryRequest;
import dev.omni.commons.web.model.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <h1>通用 Controller 基类</h1>
 * 模板方法模式
 *
 * @param <E> 实体类型
 * @param <S> Service 类型
 */
public abstract class BaseController<E extends BaseEntity, S extends BaseService<E>> {

    @Autowired
    protected S service;

    @PostMapping
    public R<Long> create(@Validated(BaseEntity.Create.class) @RequestBody E entity) {
        return R.ok(service.create(entity), "创建成功");
    }

    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @Validated(BaseEntity.Update.class) @RequestBody E entity) {
        entity.setId(id);
        service.update(entity);
        return R.ok(null, "修改成功");
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return R.ok(null, "删除成功");
    }

    @GetMapping("/{id}")
    public R<E> get(@PathVariable Long id) {
        return R.ok(service.get(id));
    }

    @PostMapping("/list")
    public R<List<E>> list(@RequestBody(required = false) QueryRequest<E> query) {
        return R.ok(service.list(query != null ? query : new QueryRequest<>()));
    }

    @PostMapping("/page")
    public R<PageResult<E>> page(@RequestBody(required = false) PageQuery<E> query) {
        return R.ok(service.page(query != null ? query : new PageQuery<>()));
    }
}
