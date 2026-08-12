package cn.xxb.admin.module.system.dict;

import dev.omni.commons.crud.BaseController;
import dev.omni.commons.crud.CrudApi;
import dev.omni.commons.web.model.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <h1>字典控制器</h1>
 */
@RestController
@RequestMapping("/api/system/dict")
@CrudApi
public class DictController extends BaseController<SysDict, DictService> {

    @Autowired
    private DictService dictService;

    /**
     * 根据字典类型查询字典项列表
     */
    @GetMapping("/type/{dictType}")
    public R<List<SysDict>> listByType(@PathVariable String dictType) {
        return R.ok(dictService.listByType(dictType));
    }
}
