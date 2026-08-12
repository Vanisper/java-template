package dev.omni.commons.log.aop;

import dev.omni.commons.log.annotation.OperationLog;
import dev.omni.commons.log.core.LogStorage;
import dev.omni.commons.log.core.OperatorProvider;
import dev.omni.commons.log.model.OperationRecord;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * <h1>操作日志切面</h1>
 * 拦截标注 {@link OperationLog} 的方法，异步记录操作信息
 */
@Aspect
public class OperationLogAspect {

    private static final Logger log = LoggerFactory.getLogger(OperationLogAspect.class);

    private final OperatorProvider operatorProvider;
    private final LogStorage logStorage;

    public OperationLogAspect(OperatorProvider operatorProvider, LogStorage logStorage) {
        this.operatorProvider = operatorProvider;
        this.logStorage = logStorage;
    }

    @Around("@annotation(operationLog)")
    public Object around(ProceedingJoinPoint joinPoint, OperationLog operationLog) throws Throwable {
        OperationRecord record = new OperationRecord();
        record.setOperator(operatorProvider.getCurrentOperator());
        record.setAction(operationLog.value());

        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        record.setTargetClass(signature.getDeclaringTypeName());
        record.setTargetMethod(signature.getName());
        record.setParams(Arrays.stream(joinPoint.getArgs())
                .map(Object::toString)
                .collect(Collectors.joining(", ")));
        record.setTimestamp(LocalDateTime.now());

        long start = System.currentTimeMillis();
        try {
            Object result = joinPoint.proceed();
            record.setSuccess(true);
            record.setResult(result != null ? result.toString() : "void");
            return result;
        } catch (Throwable t) {
            record.setSuccess(false);
            record.setResult(t.getClass().getName() + ": " + t.getMessage());
            throw t;
        } finally {
            record.setCostMs(System.currentTimeMillis() - start);
            saveAsync(record);
        }
    }

    @Async
    void saveAsync(OperationRecord record) {
        try {
            logStorage.save(record);
        } catch (Exception e) {
            log.error("操作日志保存失败", e);
        }
    }
}
