# admin-server 规格

## 目标
搭建完整的后台管理系统，集成全部 10 个 common-* 基础库，作为模板项目的业务实例和集成验证。

## 模块结构
```
apps/admin-server/
├── build.gradle.kts（spring-app-conventions + 所有 common-*）
├── src/main/java/cn/xxb/admin/
│   ├── AdminApplication.java
│   ├── security/
│   │   ├── AdminUserDetails.java        # implements SecurityUser, UserDetails
│   │   └── SecurityOperatorProvider.java # implements OperatorProvider
│   ├── module/system/
│   │   ├── auth/AuthController.java     # POST /login, /refresh
│   │   ├── auth/LoginRequest.java
│   │   ├── auth/LoginResponse.java
│   │   ├── user/SysUser.java            # extends BaseEntity
│   │   ├── user/SysUserRepository.java
│   │   ├── user/UserService.java        # extends BaseService
│   │   ├── user/UserController.java     # extends BaseController
│   │   ├── role/SysRole.java + Repository + Service + Controller
│   │   ├── role/SysRoleMenu.java        # 角色菜单关联
│   │   ├── menu/SysMenu.java            # extends BaseEntity（scopeId + parentId）
│   │   ├── menu/SysMenuRepository.java
│   │   ├── menu/MenuService.java        # extends BaseService，树查询
│   │   ├── menu/MenuController.java     # extends BaseController
│   │   ├── dict/SysDict.java + Repository + Service + Controller
│   │   └── dict/SysDictRepository.java
│   └── module/scope/
│       ├── ScopeTypeController.java
│       └── ScopeController.java
├── src/main/resources/
│   ├── application.yml
│   └── application-dev.yml
└── src/test/java/cn/xxb/admin/
    └── AdminApplicationTest.java
```

## 数据库表
sys_user: id, username, password(BCrypt), nickname, status, createTime, updateTime
sys_role: id, name, code, sort, createTime, updateTime
sys_menu: id, parentId, scopeId, name, path, icon, sort, type(M菜单/D目录/B按钮), permission, createTime, updateTime
sys_dict: id, parentId, scopeId, dictType, dictKey, dictValue, sort, createTime, updateTime
sys_user_role: user_id, role_id
sys_role_menu: role_id, menu_id
scope_type: id, code, name, sort（来自 common-scope）
scope: id, parentId, typeId, code, name, sort（来自 common-scope）

## 关键集成
- AdminUserDetails → SecurityUser 接口 → common-security 自动工作
- SecurityOperatorProvider → OperatorProvider → common-log 自动获取操作人
- 所有实体 extends BaseEntity, Service extends BaseService, Controller extends BaseController
- AuthController 提供 /api/auth/login 和 /api/auth/refresh
- 默认管理员：admin/admin123，启动时自动初始化

## 依赖
spring-app-conventions + 全部 10 个 packages/common-* + H2
