package dev.omni.commons.crud;

import dev.omni.commons.core.exception.BizException;
import dev.omni.commons.core.model.PageQuery;
import dev.omni.commons.core.model.PageResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.transaction.annotation.Transactional;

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
    protected JpaRepository<E, Long> repository;

    @Autowired(required = false)
    protected JpaSpecificationExecutor<E> specExecutor;

    // ===== 框架方法（final，不可重写）=====

    @Transactional
    public final Long create(E entity) {
        beforeCreate(entity);
        E saved = repository.save(entity);
        afterCreate(saved);
        return saved.getId();
    }

    @Transactional
    public final void update(E entity) {
        if (entity.getId() == null) {
            throw BizException.of(400, "修改操作必须传入ID");
        }
        E exist = get(entity.getId());
        beforeUpdate(entity, exist);
        entity.setCreateTime(exist.getCreateTime()); // 保护创建时间
        repository.save(entity);
        afterUpdate(entity);
    }

    @Transactional
    public final void delete(Long id) {
        E entity = get(id);
        beforeDelete(entity);
        repository.deleteById(id);
        afterDelete(id);
    }

    public final E get(Long id) {
        Optional<E> optional = repository.findById(id);
        if (optional.isEmpty()) {
            throw BizException.of(404, "数据不存在: id=" + id);
        }
        E entity = optional.get();
        afterGet(entity);
        return entity;
    }

    public final List<E> list() {
        List<E> list = repository.findAll();
        return afterList(list);
    }

    public final List<E> list(Specification<E> spec) {
        if (specExecutor == null) {
            throw BizException.of(500, "JpaSpecificationExecutor 不可用，请检查 Repository 是否继承 JpaSpecificationExecutor");
        }
        List<E> list = specExecutor.findAll(spec);
        return afterList(list);
    }

    public final PageResult<E> page(PageQuery query) {
        return page(query, null);
    }

    public final PageResult<E> page(PageQuery query, Specification<E> spec) {
        PageRequest pageRequest = PageRequest.of(
                query.getPageNum() - 1,
                query.getPageSize(),
                Sort.by(Sort.Direction.DESC, "id")
        );
        Page<E> page;
        if (spec != null) {
            if (specExecutor == null) {
                throw BizException.of(500, "JpaSpecificationExecutor 不可用，请检查 Repository 是否继承 JpaSpecificationExecutor");
            }
            page = specExecutor.findAll(spec, pageRequest);
        } else {
            page = repository.findAll(pageRequest);
        }
        return PageResult.of(
                page.getTotalElements(),
                page.getContent(),
                query.getPageNum(),
                query.getPageSize()
        );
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
