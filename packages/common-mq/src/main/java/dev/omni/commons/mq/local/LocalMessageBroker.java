package dev.omni.commons.mq.local;

import dev.omni.commons.mq.core.MessageConsumer;
import dev.omni.commons.mq.core.MessageProducer;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * <h1>本地消息代理</h1>
 * 基于内存队列的默认消息实现，同时充当生产者和消费者。
 * 使用 {@link ConcurrentHashMap} 管理主题队列映射，单线程轮询消费
 */
public class LocalMessageBroker implements MessageProducer, MessageConsumer {

    private final ConcurrentHashMap<String, BlockingQueue<Object>> queues = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, List<Subscription<?>>> subscriptions = new ConcurrentHashMap<>();
    private final ExecutorService executor;

    public LocalMessageBroker() {
        executor = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "local-mq-poller");
            t.setDaemon(true);
            return t;
        });
        executor.submit(this::poll);
    }

    @Override
    public void send(String topic, Object message) {
        send(topic, null, message);
    }

    @Override
    public void send(String topic, String key, Object message) {
        BlockingQueue<Object> queue = queues.computeIfAbsent(topic, k -> new LinkedBlockingQueue<>());
        queue.offer(message);
    }

    @Override
    public <T> void subscribe(String topic, Class<T> type, Consumer<T> handler) {
        subscriptions.computeIfAbsent(topic, k -> new ArrayList<>())
                .add(new Subscription<>(type, handler));
        queues.computeIfAbsent(topic, k -> new LinkedBlockingQueue<>());
    }

    private void poll() {
        while (!Thread.currentThread().isInterrupted()) {
            for (String topic : subscriptions.keySet()) {
                BlockingQueue<Object> queue = queues.get(topic);
                if (queue == null) {
                    continue;
                }
                Object message;
                try {
                    message = queue.poll(100, TimeUnit.MILLISECONDS);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
                if (message != null) {
                    dispatch(topic, message);
                }
            }
        }
    }

    @SuppressWarnings("unchecked")
    private <T> void dispatch(String topic, Object message) {
        List<Subscription<?>> subs = subscriptions.get(topic);
        if (subs == null) {
            return;
        }
        for (Subscription<?> sub : subs) {
            if (sub.type.isInstance(message)) {
                ((Consumer<T>) sub.handler).accept((T) message);
            }
        }
    }

    private record Subscription<T>(Class<T> type, Consumer<T> handler) {}
}
