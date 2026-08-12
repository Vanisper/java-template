package cn.xxb.admin.module.system.menu;

import dev.omni.commons.crud.BaseController;
import dev.omni.commons.crud.CrudApi;
import dev.omni.commons.web.model.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <h1>菜单控制器</h1>
 */
@RestController
@RequestMapping("/api/system/menu")
@CrudApi
public class MenuController extends BaseController<SysMenu, MenuService> {

    @Autowired
    private MenuService menuService;

    /**
     * 获取菜单树，根节点 parentId 为 null
     */
    @GetMapping("/tree")
    public R<List<SysMenu>> tree(@RequestParam(required = false) Long scopeId) {
        if (scopeId != null) {
            return R.ok(menuService.buildTreeByScope(scopeId));
        }
        return R.ok(menuService.buildTree(null));
    }
}
