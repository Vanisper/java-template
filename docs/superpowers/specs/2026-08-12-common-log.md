# common-log 模块规格

## 目标
创建 `packages/common-log` 基础库，提供 AOP 注解驱动的操作日志能力，异步执行、存储可插拔。

## 包结构
```
dev.omni.commons.log
├── annotation/OperationLog.java      # @OperationLog("删除用户")
├── model/OperationRecord.java        # 操作记录（时间、人、动作、参数、结果、耗时）
├── core/OperatorProvider.java        # 操作人提供者接口
├── core/LogStorage.java              # 存储接口
├── aop/OperationLogAspect.java       # @Around 切面，@Async 执行
└── config/LogAutoConfiguration.java  # 自动配置
```

## 依赖
- api → common-web, spring-boot-starter-aop
- 不依赖 common-security

## @OperationLog 注解
```java
@Target(METHOD) @Retention(RUNTIME)
public @interface OperationLog {
    String value();            // 操作描述，如"删除用户"
}
```

## OperationRecord 模型
- operator: 操作人
- action: 操作描述
- targetClass: 目标类
- targetMethod: 目标方法
- params: 方法参数 JSON
- result: 执行结果或异常信息
- success: 是否成功
- costMs: 耗时毫秒
- timestamp: 时间戳

## OperatorProvider 接口
```java
public interface OperatorProvider {
    String getCurrentOperator();  // 默认实现返回 "anonymous"
}
```

## LogStorage 接口
```java
public interface LogStorage {
    void save(OperationRecord record);  // 默认实现输出到 SLF4J
}
```

## OperationLogAspect
- @Around 切面拦截 @OperationLog 方法
- 记录方法签名、参数、耗时、结果/异常
- @Async 异步调用 LogStorage.save()

## LogAutoConfiguration
- @AutoConfiguration + @EnableAsync
- 注册默认 OperatorProvider（"anonymous"）
- 注册默认 LogStorage（SLF4J）
- 配置异步线程池

## 与 common-security 协作
- common-log 不声明对 common-security 的依赖
- 业务模块可提供从 SecurityContext 获取用户的 OperatorProvider
- 通过接口组合，无编译期耦合
