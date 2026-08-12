package dev.omni.commons.scope.repository;

import dev.omni.commons.scope.entity.ScopeType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * <h1>范围类型仓库</h1>
 * 提供 ScopeType 实体的基础 CRUD 操作
 */
public interface ScopeTypeRepository extends JpaRepository<ScopeType, Long> {

    /**
     * 根据编码查找范围类型
     *
     * @param code 类型编码
     * @return 匹配的范围类型
     */
    Optional<ScopeType> findByCode(String code);
}
