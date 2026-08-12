package dev.omni.commons.mq.core;

/**
 * <h1>消息消费接口</h1>
 * 定义消息订阅操作，按主题和类型注册处理器，支持泛型类型安全的消费回调
 */
public interface MessageConsumer {

    /**
     * 订阅指定主题的消息，按类型匹配后回调处理器
     * @param topic   消息主题
     * @param type    消息类型
     * @param handler 消费处理器
     * @param <T>     消息泛型
     */
    <T> void subscribe(String topic, Class<T> type, java.util.function.Consumer<T> handler);
}
