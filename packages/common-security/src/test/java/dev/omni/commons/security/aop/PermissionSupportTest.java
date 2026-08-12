package dev.omni.commons.security.aop;

import dev.omni.commons.security.core.SecurityContext;
import dev.omni.commons.security.core.SecurityUser;
import dev.omni.commons.security.exception.ForbiddenException;
import dev.omni.commons.security.exception.UnauthorizedException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PermissionSupportTest {

    @AfterEach
    void cleanup() {
        SecurityContext.clear();
    }

    static SecurityUser user(List<String> roles, List<String> perms) {
        return new SecurityUser() {
            @Override public Long getId() { return 1L; }
            @Override public String getUsername() { return "u"; }
            @Override public Collection<String> getRoles() { return roles; }
            @Override public Collection<String> getPermissions() { return perms; }
        };
    }

    @Test
    void unauthenticatedThrows401() {
        assertThrows(UnauthorizedException.class,
                () -> PermissionSupport.assertPermission(new String[]{"a"}));
    }

    @Test
    void missingPermissionThrows403() {
        SecurityContext.set(user(List.of("r"), List.of("b")));
        assertThrows(ForbiddenException.class,
                () -> PermissionSupport.assertPermission(new String[]{"a"}));
    }

    @Test
    void anyMatchPasses() {
        SecurityContext.set(user(List.of("admin"), List.of("user:list")));
        assertDoesNotThrow(() -> PermissionSupport.assertPermission(new String[]{"user:delete", "user:list"}));
        assertDoesNotThrow(() -> PermissionSupport.assertRole(new String[]{"admin"}));
    }
}
