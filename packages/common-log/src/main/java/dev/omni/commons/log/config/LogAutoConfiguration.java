package dev.omni.commons.log.config;

import dev.omni.commons.log.aop.OperationLogAspect;
import dev.omni.commons.log.core.LogStorage;
import dev.omni.commons.log.core.OperatorProvider;
import dev.omni.commons.log.model.OperationRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * <h1>日志自动配置</h1>
 * 注册操作日志默认实现并开启异步支持
 */
@AutoConfiguration
@EnableAsync
public class LogAutoConfiguration {

    private static final Logger log = LoggerFactory.getLogger(LogAutoConfiguration.class);

    @Bean
    @ConditionalOnMissingBean
    public OperatorProvider operatorProvider() {
        return new OperatorProvider() {
        };
    }

    @Bean
    @ConditionalOnMissingBean
    public LogStorage logStorage() {
        return record -> log.info("操作日志: operator={}, action={}, target={}.{}(), success={}, costMs={}",
                record.getOperator(), record.getAction(),
                record.getTargetClass(), record.getTargetMethod(),
                record.isSuccess(), record.getCostMs());
    }

    @Bean
    @ConditionalOnMissingBean
    public OperationLogAspect operationLogAspect(OperatorProvider operatorProvider, LogStorage logStorage) {
        return new OperationLogAspect(operatorProvider, logStorage);
    }

    @Bean("logAsyncExecutor")
    public Executor logAsyncExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(4);
        executor.setMaxPoolSize(8);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("log-async-");
        executor.initialize();
        return executor;
    }
}
