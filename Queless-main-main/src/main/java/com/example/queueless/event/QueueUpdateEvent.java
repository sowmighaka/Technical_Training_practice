package com.example.queueless.event;

import org.springframework.context.ApplicationEvent;

public class QueueUpdateEvent extends ApplicationEvent {

    private final Long queueId;
    private final String eventType;
    private final String tokenDisplay;
    private final int currentToken;
    private final int waitingCount;
    private final int estWaitMinutes;
    private final String queueStatus;

    public QueueUpdateEvent(Object source, Long queueId, String eventType,
                            String tokenDisplay, int currentToken, int waitingCount,
                            int estWaitMinutes, String queueStatus) {
        super(source);
        this.queueId = queueId;
        this.eventType = eventType;
        this.tokenDisplay = tokenDisplay;
        this.currentToken = currentToken;
        this.waitingCount = waitingCount;
        this.estWaitMinutes = estWaitMinutes;
        this.queueStatus = queueStatus;
    }

    public Long getQueueId()       { return queueId; }
    public String getEventType()   { return eventType; }
    public String getTokenDisplay(){ return tokenDisplay; }
    public int getCurrentToken()   { return currentToken; }
    public int getWaitingCount()   { return waitingCount; }
    public int getEstWaitMinutes() { return estWaitMinutes; }
    public String getQueueStatus() { return queueStatus; }

    public String toJson() {
        return String.format(
            "{\"eventType\":\"%s\",\"queueId\":%d,\"tokenDisplay\":\"%s\",\"currentToken\":%d,\"waitingCount\":%d,\"estWaitMinutes\":%d,\"queueStatus\":\"%s\"}",
            eventType, queueId,
            tokenDisplay != null ? tokenDisplay : "",
            currentToken, waitingCount, estWaitMinutes,
            queueStatus != null ? queueStatus : "OPEN"
        );
    }
}
