package dev.omni.commons.crud;

import dev.omni.commons.core.exception.BizException;
import dev.omni.commons.core.model.PageQuery;
import dev.omni.commons.core.model.PageResult;
import dev.omni.commons.core.model.QueryRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Optional;

/**
 * <h1>通用 Service 基类</h1>
 * 模板方法模式
 *
 * @param <E> 实体类型
 */
@Slf4j
public abstract class BaseService<E extends BaseEntity> {

    @Autowired
    protected BaseRepository<E> repository;

    // ===== 框架方法（final，不可重写）=====

    @Transactional
    public Long create(E entity) {
        EntityWriteSupport.excludeReadOnly(entity);
        beforeCreate(entity);
        E saved = repository.save(entity);
        afterCreate(saved);
        return saved.getId();
    }

    @Transactional
    public void update(E entity) {
        if (entity.getId() == null) {
            throw BizException.of(400, "修改操作必须传入ID");
        }
        E exist = get(entity.getId());
        EntityWriteSupport.excludeReadOnly(entity);
        EntityWriteSupport.copyNonNull(entity, exist);
        beforeUpdate(entity, exist);
        repository.save(exist);
        afterUpdate(exist);
    }

    @Transactional
    public void delete(Long id) {
        E entity = get(id);
        beforeDelete(entity);
        repository.deleteById(id);
        afterDelete(id);
    }

    public E get(Long id) {
        Optional<E> optional = repository.findById(id);
        if (optional.isEmpty()) {
            throw BizException.of(404, "数据不存在: id=" + id);
        }
        E entity = optional.get();
        afterGet(entity);
        return entity;
    }

    public List<E> list(QueryRequest<E> query) {
        E filter = query == null ? null : query.getFilter();
        Specification<E> spec = enhanceSpecification(QueryHelper.toSpecification(filter), filter);
        Sort sort = QueryHelper.resolveSort(entityClass(),
                query == null ? "id" : query.getSortField(),
                query == null ? "DESC" : query.getSortDirection());
        return afterList(repository.findAll(spec, sort));
    }

    public PageResult<E> page(PageQuery<E> query) {
        PageQuery<E> q = query != null ? query : new PageQuery<>();
        if (q.getPageSize() < 1) {
            throw BizException.of(400, "pageSize 必须大于 0");
        }
        E filter = q.getFilter();
        Specification<E> spec = enhanceSpecification(QueryHelper.toSpecification(filter), filter);
        Sort sort = QueryHelper.resolveSort(entityClass(), q.getSortField(), q.getSortDirection());
        PageRequest pageRequest = PageRequest.of(Math.max(q.getPageNum(), 1) - 1, q.getPageSize(), sort);
        Page<E> page = repository.findAll(spec, pageRequest);
        return PageResult.of(page.getTotalElements(), afterList(page.getContent()), q.getPageNum(), q.getPageSize());
    }

    protected Specification<E> enhanceSpecification(Specification<E> spec, E filter) {
        return spec;
    }

    @SuppressWarnings("unchecked")
    protected Class<E> entityClass() {
        Type t = getClass().getGenericSuperclass();
        while (t instanceof Class<?> c) {
            t = c.getGenericSuperclass();
        }
        if (t instanceof ParameterizedType p) {
            Type arg = p.getActualTypeArguments()[0];
            if (arg instanceof Class<?> c) {
                return (Class<E>) c;
            }
        }
        throw BizException.of(500, "无法解析实体类型");
    }

    // ===== 钩子方法（protected，业务可重写）=====

    protected void beforeCreate(E entity) {}
    protected void afterCreate(E entity) {}
    protected void beforeUpdate(E entity, E exist) {}
    protected void afterUpdate(E entity) {}
    protected void beforeDelete(E entity) {}
    protected void afterDelete(Long id) {}
    protected void afterGet(E entity) {}
    protected List<E> afterList(List<E> list) { return list; }
}
