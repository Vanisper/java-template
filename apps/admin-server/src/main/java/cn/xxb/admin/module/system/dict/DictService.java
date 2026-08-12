package cn.xxb.admin.module.system.dict;

import dev.omni.commons.crud.BaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <h1>字典服务</h1>
 * 提供字典 CRUD 及按类型查询
 */
@Service
public class DictService extends BaseService<SysDict> {

    @Autowired
    private SysDictRepository dictRepository;

    /**
     * 根据字典类型查找所有字典项
     *
     * @param dictType 字典类型
     * @return 字典项列表
     */
    public List<SysDict> listByType(String dictType) {
        return dictRepository.findByDictTypeOrderBySortAsc(dictType);
    }
}
