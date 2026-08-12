package cn.xxb.admin.module.system.user;

import dev.omni.commons.crud.BaseRepository;

import java.util.Optional;

/**
 * <h1>用户仓库</h1>
 */
public interface SysUserRepository extends BaseRepository<SysUser> {

    /**
     * 根据用户名查找用户
     *
     * @param username 用户名
     * @return 匹配的用户
     */
    Optional<SysUser> findByUsername(String username);

    /**
     * 判断指定用户名是否存在
     *
     * @param username 用户名
     * @return 是否存在
     */
    boolean existsByUsername(String username);
}
