# common-scope 模块规格

> 已被 `packages/biz-scope` 取代，见 `2026-08-13-architecture-reset.md`。

## 目标
创建 `packages/common-scope`，提供 ScopeType（动态类型）和 Scope（树形范围）实体及仓库，搭配 ScopeTreeBuilder 树构建工具。业务模块引用 scopeId 实现多维分组。

## 包结构
```
dev.omni.commons.scope
├── entity/ScopeType.java          # 类型实体（JPA）
├── entity/Scope.java              # 范围实体（树形 JPA）
├── repository/ScopeTypeRepository.java
├── repository/ScopeRepository.java
├── util/ScopeTreeBuilder.java     # flat list → tree
└── config/ScopeAutoConfiguration.java
```

## 实体设计

### ScopeType
- id (Long, 自增)
- code (String, 唯一) — 如 "MENU", "DICT"
- name (String) — 如 "菜单", "字典"
- sort (Integer)
- 继承 BaseEntity（来自 common-crud）

### Scope
- id (Long, 自增)
- parentId (Long, 可空) — 树结构
- typeId (Long, 外键 ScopeType)
- code (String)
- name (String)
- sort (Integer)
- 继承 BaseEntity

## 依赖
- api → common-crud
- 自动配置：仅 JPA 实体扫描

## ScopeTreeBuilder
```java
public class ScopeTreeBuilder {
    public static List<Scope> buildTree(List<Scope> flatList) { ... }
}
```

## ScopeAutoConfiguration
- @AutoConfiguration
- 仅注册 JPA 实体扫描（如有需要）
