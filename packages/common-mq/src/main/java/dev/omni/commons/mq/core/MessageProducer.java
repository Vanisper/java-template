package dev.omni.commons.mq.core;

/**
 * <h1>消息生产接口</h1>
 * 定义消息发送操作，支持按主题和可选键发送消息，可由 RocketMQ、Kafka、RabbitMQ 等实现
 */
public interface MessageProducer {

    /**
     * 向指定主题发送消息
     * @param topic   消息主题
     * @param message 消息体
     */
    void send(String topic, Object message);

    /**
     * 向指定主题发送带键的消息
     * @param topic   消息主题
     * @param key     消息键
     * @param message 消息体
     */
    void send(String topic, String key, Object message);
}
