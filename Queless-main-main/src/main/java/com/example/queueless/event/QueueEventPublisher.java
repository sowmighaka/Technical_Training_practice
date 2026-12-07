package com.example.queueless.event;

import com.example.queueless.entity.Queue;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class QueueEventPublisher {

    private final ApplicationEventPublisher publisher;

    public QueueEventPublisher(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void publishUpdate(Queue queue, String eventType, String tokenDisplay) {
        int estWait = queue.getWaitingCount() * queue.getAvgServiceMinutes();
        publisher.publishEvent(new QueueUpdateEvent(
            this,
            queue.getId(),
            eventType,
            tokenDisplay,
            queue.getCurrentToken(),
            queue.getWaitingCount(),
            estWait,
            queue.getStatus()
        ));
    }
}
