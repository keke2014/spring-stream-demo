package com.example.streaming.service;

import com.example.streaming.model.DataEvent;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 数据流服务
 */
@Service
public class StreamingDataService {

    private final AtomicLong counter = new AtomicLong(0);
    private final Random random = new Random();
    private final String[] messageTypes = {"INFO", "WARNING", "ERROR", "SUCCESS"};
    private final String[] messages = {
        "系统运行正常",
        "用户登录成功", 
        "数据处理完成",
        "发现异常情况",
        "网络连接超时",
        "数据库查询成功",
        "缓存更新完成",
        "任务执行失败"
    };

    /**
     * 生成无限数据流
     * @param intervalSeconds 间隔秒数
     * @return Flux<DataEvent>
     */
    public Flux<DataEvent> generateDataStream(int intervalSeconds) {
        return Flux.interval(Duration.ofSeconds(intervalSeconds))
                .map(this::createRandomDataEvent);
    }

    /**
     * 生成有限数量的数据流
     * @param count 数据数量
     * @param intervalSeconds 间隔秒数
     * @return Flux<DataEvent>
     */
    public Flux<DataEvent> generateLimitedDataStream(int count, int intervalSeconds) {
        return Flux.interval(Duration.ofSeconds(intervalSeconds))
                .take(count)
                .map(this::createRandomDataEvent);
    }

    /**
     * 根据类型过滤数据流
     * @param type 数据类型
     * @param intervalSeconds 间隔秒数
     * @return Flux<DataEvent>
     */
    public Flux<DataEvent> generateFilteredDataStream(String type, int intervalSeconds) {
        return Flux.interval(Duration.ofSeconds(intervalSeconds))
                .map(this::createRandomDataEvent)
                .filter(event -> event.getType().equals(type));
    }

    /**
     * 获取单个数据事件
     * @return Mono<DataEvent>
     */
    public Mono<DataEvent> getSingleDataEvent() {
        return Mono.just(createRandomDataEvent(0L));
    }

    /**
     * 创建随机数据事件
     */
    private DataEvent createRandomDataEvent(Long sequence) {
        long id = counter.incrementAndGet();
        String type = messageTypes[random.nextInt(messageTypes.length)];
        String message = messages[random.nextInt(messages.length)];
        
        return new DataEvent(id, message, type);
    }

    /**
     * 生成批量数据
     * @param batchSize 批量大小
     * @return Flux<DataEvent>
     */
    public Flux<DataEvent> generateBatchData(int batchSize) {
        return Flux.range(1, batchSize)
                .map(i -> createRandomDataEvent((long) i));
    }
}