package cn.xxb.admin.module.system.auth;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * <h1>登录请求</h1>
 */
@Data
public class LoginRequest {

    /** 用户名 */
    @NotBlank(message = "用户名不能为空")
    private String username;

    /** 密码 */
    @NotBlank(message = "密码不能为空")
    private String password;
}
