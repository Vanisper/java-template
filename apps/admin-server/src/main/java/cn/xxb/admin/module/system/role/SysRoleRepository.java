package cn.xxb.admin.module.system.role;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

/**
 * <h1>角色仓库</h1>
 */
public interface SysRoleRepository extends JpaRepository<SysRole, Long>, JpaSpecificationExecutor<SysRole> {

    /**
     * 根据角色编码查找
     *
     * @param code 角色编码
     * @return 匹配的角色
     */
    Optional<SysRole> findByCode(String code);
}
