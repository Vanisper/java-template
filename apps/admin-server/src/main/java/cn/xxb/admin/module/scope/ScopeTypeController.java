package cn.xxb.admin.module.scope;

import dev.omni.commons.crud.BaseController;
import dev.omni.commons.crud.BaseService;
import dev.omni.commons.crud.CrudApi;
import dev.omni.commons.scope.entity.ScopeType;
import dev.omni.commons.scope.repository.ScopeTypeRepository;
import dev.omni.commons.web.model.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

/**
 * <h1>范围类型控制器</h1>
 * 复用 common-scope 提供的 ScopeType 实体和仓库
 */
@Slf4j
@RestController
@RequestMapping("/api/scope/type")
@CrudApi
public class ScopeTypeController extends BaseController<ScopeType, ScopeTypeController.ScopeTypeServiceImpl> {

    @Autowired
    private ScopeTypeRepository scopeTypeRepository;

    /**
     * 根据编码查找范围类型
     */
    @GetMapping("/code/{code}")
    public R<ScopeType> getByCode(@PathVariable String code) {
        return scopeTypeRepository.findByCode(code)
                .map(R::ok)
                .orElse(R.fail(404, "范围类型不存在"));
    }

    /**
     * 范围类型的 Service 实现，Spring 根据类型自动注入 ScopeTypeRepository
     */
    @Service
    public static class ScopeTypeServiceImpl extends BaseService<ScopeType> {
    }
}
