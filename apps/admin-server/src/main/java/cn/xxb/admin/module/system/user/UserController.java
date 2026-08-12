package cn.xxb.admin.module.system.user;

import dev.omni.commons.crud.BaseController;
import dev.omni.commons.crud.CrudApi;
import dev.omni.commons.web.model.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <h1>用户控制器</h1>
 */
@RestController
@RequestMapping("/api/system/user")
@CrudApi
public class UserController extends BaseController<SysUser, UserService> {

    @Autowired
    private UserService userService;

    /**
     * 为用户分配角色
     */
    @PutMapping("/{id}/roles")
    public R<Void> assignRoles(@PathVariable Long id, @RequestBody List<Long> roleIds) {
        userService.assignRoles(id, roleIds);
        return R.ok(null, "角色分配成功");
    }
}
