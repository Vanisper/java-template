package cn.xxb.admin.module.system.role;

import dev.omni.commons.crud.BaseRepository;

import java.util.Optional;

/**
 * <h1>角色仓库</h1>
 */
public interface SysRoleRepository extends BaseRepository<SysRole> {

    /**
     * 根据角色编码查找
     *
     * @param code 角色编码
     * @return 匹配的角色
     */
    Optional<SysRole> findByCode(String code);
}
