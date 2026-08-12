package dev.omni.commons.mq.config;

import dev.omni.commons.mq.core.MessageConsumer;
import dev.omni.commons.mq.core.MessageProducer;
import dev.omni.commons.mq.local.LocalMessageBroker;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

/**
 * <h1>消息队列自动配置</h1>
 * 注册默认 {@link LocalMessageBroker} 作为消息生产者和消费者，业务模块可通过自定义 Bean 覆盖
 */
@AutoConfiguration
public class MqAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public LocalMessageBroker localMessageBroker() {
        return new LocalMessageBroker();
    }

    @Bean
    @ConditionalOnMissingBean(MessageProducer.class)
    public MessageProducer messageProducer(LocalMessageBroker broker) {
        return broker;
    }

    @Bean
    @ConditionalOnMissingBean(MessageConsumer.class)
    public MessageConsumer messageConsumer(LocalMessageBroker broker) {
        return broker;
    }
}
