package com.ishan.realtimeupdates.store;

import org.springframework.stereotype.Component;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

@Component
public class EventStore {

    private final BlockingQueue<String> queue = new LinkedBlockingQueue<>();

    public void publish(String event) {
        queue.offer(event);
    }

    public String waitForEvent(long timeoutMillis) throws InterruptedException {
        return queue.poll(timeoutMillis, TimeUnit.MILLISECONDS);
    }
}
