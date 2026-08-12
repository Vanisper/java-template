package cn.xxb.admin.module.system.dict;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

/**
 * <h1>字典仓库</h1>
 */
public interface SysDictRepository extends JpaRepository<SysDict, Long>, JpaSpecificationExecutor<SysDict> {

    /**
     * 根据字典类型查找字典项
     *
     * @param dictType 字典类型
     * @return 字典项列表
     */
    List<SysDict> findByDictTypeOrderBySortAsc(String dictType);

    /**
     * 根据字典类型和键查找
     *
     * @param dictType 字典类型
     * @param dictKey  字典键
     * @return 匹配的字典项
     */
    Optional<SysDict> findByDictTypeAndDictKey(String dictType, String dictKey);

    /**
     * 根据父节点 ID 查找子字典项
     *
     * @param parentId 父节点 ID
     * @return 子字典项列表
     */
    List<SysDict> findByParentIdOrderBySortAsc(Long parentId);

    /**
     * 根据范围 ID 查找字典项
     *
     * @param scopeId 范围 ID
     * @return 字典项列表
     */
    List<SysDict> findByScopeId(Long scopeId);
}
