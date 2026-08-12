package cn.xxb.admin.module.system.auth;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

/**
 * <h1>登录响应</h1>
 */
@Data
@AllArgsConstructor
public class LoginResponse {

    /** JWT 访问令牌 */
    private String accessToken;

    /** 令牌类型 */
    private String tokenType;

    /** 用户名 */
    private String username;

    /** 角色列表 */
    private List<String> roles;

    /** 权限列表 */
    private List<String> permissions;

    public LoginResponse(String accessToken, String username, List<String> roles, List<String> permissions) {
        this.accessToken = accessToken;
        this.tokenType = "Bearer";
        this.username = username;
        this.roles = roles;
        this.permissions = permissions;
    }
}
