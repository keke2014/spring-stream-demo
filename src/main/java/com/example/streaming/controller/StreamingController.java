package com.example.streaming.controller;

import com.example.streaming.model.DataEvent;
import com.example.streaming.service.StreamingDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * 流式API控制器
 */
@RestController
@RequestMapping("/api/streaming")
@CrossOrigin(origins = "*")
public class StreamingController {

    @Autowired
    private StreamingDataService streamingDataService;

    /**
     * Server-Sent Events (SSE) 流式数据
     * 客户端可以通过EventSource接收数据
     * 
     * 示例使用:
     * const eventSource = new EventSource('/api/streaming/events');
     * eventSource.onmessage = function(event) {
     *     console.log(JSON.parse(event.data));
     * };
     */
    @GetMapping(value = "/events", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<DataEvent> streamEvents(
            @RequestParam(defaultValue = "1") int interval) {
        return streamingDataService.generateDataStream(interval);
    }

    /**
     * JSON流式数据 (application/stream+json)
     * 适用于需要处理JSON流的客户端
     */
    @GetMapping(value = "/json-stream", produces = MediaType.APPLICATION_NDJSON_VALUE)
    public Flux<DataEvent> streamJsonData(
            @RequestParam(defaultValue = "1") int interval,
            @RequestParam(defaultValue = "10") int limit) {
        return streamingDataService.generateLimitedDataStream(limit, interval);
    }

    /**
     * 根据类型过滤的流式数据
     */
    @GetMapping(value = "/events/type/{type}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<DataEvent> streamEventsByType(
            @PathVariable String type,
            @RequestParam(defaultValue = "1") int interval) {
        return streamingDataService.generateFilteredDataStream(type, interval);
    }

    /**
     * 批量数据流
     */
    @GetMapping(value = "/batch", produces = MediaType.APPLICATION_NDJSON_VALUE)
    public Flux<DataEvent> getBatchData(
            @RequestParam(defaultValue = "5") int size) {
        return streamingDataService.generateBatchData(size);
    }

    /**
     * 单个数据事件
     */
    @GetMapping("/single")
    public Mono<DataEvent> getSingleEvent() {
        return streamingDataService.getSingleDataEvent();
    }

    /**
     * 健康检查端点
     */
    @GetMapping("/health")
    public Mono<String> health() {
        return Mono.just("Streaming API is running!");
    }

    /**
     * 获取支持的数据类型
     */
    @GetMapping("/types")
    public Mono<String[]> getAvailableTypes() {
        return Mono.just(new String[]{"INFO", "WARNING", "ERROR", "SUCCESS"});
    }
}