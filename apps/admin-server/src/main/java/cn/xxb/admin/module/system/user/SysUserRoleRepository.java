package cn.xxb.admin.module.system.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * <h1>用户角色关联仓库</h1>
 */
public interface SysUserRoleRepository extends JpaRepository<SysUserRole, SysUserRole.UserRoleId> {

    /**
     * 根据用户 ID 查找关联记录
     *
     * @param userId 用户 ID
     * @return 关联记录列表
     */
    List<SysUserRole> findByUserId(Long userId);

    /**
     * 根据用户 ID 删除所有关联记录
     *
     * @param userId 用户 ID
     */
    void deleteByUserId(Long userId);
}
