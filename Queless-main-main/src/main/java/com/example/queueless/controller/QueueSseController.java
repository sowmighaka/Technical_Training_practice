package com.example.queueless.controller;

import com.example.queueless.event.QueueUpdateEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.EventListener;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/sse")
public class QueueSseController {

    @Value("${queueless.sse.timeout:300000}")
    private long sseTimeout;

    // Map of queueId → list of active SSE emitters for that queue
    private final Map<Long, List<SseEmitter>> emitters = new ConcurrentHashMap<>();

    // Customer subscribes to live updates for a specific queue
    @GetMapping(value = "/queue/{queueId}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter subscribe(@PathVariable Long queueId) {

        SseEmitter emitter = new SseEmitter(sseTimeout);

        emitters.computeIfAbsent(queueId, k -> new CopyOnWriteArrayList<>()).add(emitter);

        emitter.onCompletion(() -> removeEmitter(queueId, emitter));
        emitter.onTimeout(()    -> removeEmitter(queueId, emitter));
        emitter.onError(e      -> removeEmitter(queueId, emitter));

        // Send a heartbeat immediately so the browser knows the connection is alive
        try {
            emitter.send(SseEmitter.event().name("heartbeat").data("connected"));
        } catch (IOException e) {
            removeEmitter(queueId, emitter);
        }

        return emitter;
    }

    // Listens for QueueUpdateEvent fired by services and pushes to all subscribers
    @EventListener
    public void handleQueueUpdate(QueueUpdateEvent event) {
        List<SseEmitter> queueEmitters = emitters.get(event.getQueueId());
        if (queueEmitters == null || queueEmitters.isEmpty()) return;

        List<SseEmitter> dead = new CopyOnWriteArrayList<>();

        for (SseEmitter emitter : queueEmitters) {
            try {
                emitter.send(SseEmitter.event()
                    .name("queue-update")
                    .data(event.toJson()));
            } catch (IOException e) {
                dead.add(emitter);
            }
        }

        queueEmitters.removeAll(dead);
    }

    private void removeEmitter(Long queueId, SseEmitter emitter) {
        List<SseEmitter> list = emitters.get(queueId);
        if (list != null) list.remove(emitter);
    }
}
