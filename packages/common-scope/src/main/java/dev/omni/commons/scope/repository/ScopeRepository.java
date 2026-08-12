package dev.omni.commons.scope.repository;

import dev.omni.commons.scope.entity.Scope;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * <h1>范围仓库</h1>
 * 提供 Scope 实体的基础 CRUD 操作及按类型和父节点查询
 */
public interface ScopeRepository extends JpaRepository<Scope, Long> {

    /**
     * 根据类型 ID 查找所有范围
     *
     * @param typeId 范围类型 ID
     * @return 该类型下的范围列表
     */
    List<Scope> findByTypeId(Long typeId);

    /**
     * 根据父节点 ID 查找直接子范围
     *
     * @param parentId 父节点 ID
     * @return 直接子范围列表
     */
    List<Scope> findByParentId(Long parentId);

    /**
     * 根据类型 ID 和父节点 ID 查找范围
     *
     * @param typeId   范围类型 ID
     * @param parentId 父节点 ID
     * @return 匹配的范围列表
     */
    List<Scope> findByTypeIdAndParentId(Long typeId, Long parentId);
}
