package cn.xxb.admin.module.scope;

import dev.omni.commons.crud.BaseController;
import dev.omni.commons.crud.BaseService;
import dev.omni.commons.crud.CrudApi;
import dev.omni.commons.scope.entity.Scope;
import dev.omni.commons.scope.repository.ScopeRepository;
import dev.omni.commons.scope.util.ScopeTreeBuilder;
import dev.omni.commons.web.model.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <h1>范围控制器</h1>
 * 复用 common-scope 提供的 Scope 实体和仓库
 */
@Slf4j
@RestController
@RequestMapping("/api/scope")
@CrudApi
public class ScopeController extends BaseController<Scope, ScopeController.ScopeServiceImpl> {

    @Autowired
    private ScopeRepository scopeRepository;

    /**
     * 根据类型 ID 获取范围列表
     */
    @GetMapping("/type/{typeId}")
    public R<List<Scope>> listByTypeId(@PathVariable Long typeId) {
        return R.ok(scopeRepository.findByTypeId(typeId));
    }

    /**
     * 获取范围树，按类型 ID 构建
     */
    @GetMapping("/tree/{typeId}")
    public R<List<Scope>> tree(@PathVariable Long typeId) {
        List<Scope> list = scopeRepository.findByTypeId(typeId);
        return R.ok(ScopeTreeBuilder.buildTree(list));
    }

    /**
     * 范围的 Service 实现，Spring 根据类型自动注入 ScopeRepository
     */
    @Service
    public static class ScopeServiceImpl extends BaseService<Scope> {
    }
}
