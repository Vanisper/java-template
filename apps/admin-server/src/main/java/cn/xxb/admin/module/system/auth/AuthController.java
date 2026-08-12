package cn.xxb.admin.module.system.auth;

import cn.xxb.admin.module.system.user.UserService;
import cn.xxb.admin.security.AdminUserDetails;
import dev.omni.commons.security.jwt.JwtService;
import dev.omni.commons.web.model.R;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <h1>认证控制器</h1>
 * 提供登录和令牌刷新接口
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final JwtService jwtService;

    @PostMapping("/login")
    public R<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        AdminUserDetails userDetails;
        try {
            userDetails = (AdminUserDetails) userService.loadUserByUsername(request.getUsername());
        } catch (Exception e) {
            throw new BadCredentialsException("用户名或密码错误");
        }

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        if (!encoder.matches(request.getPassword(), userDetails.getPassword())) {
            throw new BadCredentialsException("用户名或密码错误");
        }

        if (!userDetails.isEnabled()) {
            return R.fail(403, "账户已被禁用");
        }

        String token = jwtService.createToken(userDetails);
        List<String> roles = List.copyOf(userDetails.getRoles());
        List<String> permissions = List.copyOf(userDetails.getPermissions());

        log.info("用户 [{}] 登录成功", request.getUsername());
        return R.ok(new LoginResponse(token, userDetails.getUsername(), roles, permissions), "登录成功");
    }

    @PostMapping("/refresh")
    public R<LoginResponse> refresh() {
        var securityUser = dev.omni.commons.security.core.SecurityContext.getCurrentUser();
        if (securityUser == null) {
            return R.fail(401, "未登录");
        }

        AdminUserDetails userDetails;
        try {
            userDetails = (AdminUserDetails) userService.loadUserByUsername(securityUser.getUsername());
        } catch (Exception e) {
            return R.fail(401, "用户不存在");
        }

        String token = jwtService.createToken(userDetails);
        List<String> roles = List.copyOf(userDetails.getRoles());
        List<String> permissions = List.copyOf(userDetails.getPermissions());

        log.info("用户 [{}] 刷新令牌", securityUser.getUsername());
        return R.ok(new LoginResponse(token, userDetails.getUsername(), roles, permissions), "令牌刷新成功");
    }
}
