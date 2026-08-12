package cn.xxb.admin.module.system.role;

import dev.omni.commons.crud.BaseController;
import dev.omni.commons.crud.CrudApi;
import dev.omni.commons.web.model.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <h1>角色控制器</h1>
 */
@RestController
@RequestMapping("/api/system/role")
@CrudApi
public class RoleController extends BaseController<SysRole, RoleService> {

    @Autowired
    private RoleService roleService;

    /**
     * 为角色分配菜单
     */
    @PutMapping("/{id}/menus")
    public R<Void> assignMenus(@PathVariable Long id, @RequestBody List<Long> menuIds) {
        roleService.assignMenus(id, menuIds);
        return R.ok(null, "菜单分配成功");
    }
}
