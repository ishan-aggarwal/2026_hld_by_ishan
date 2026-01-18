package com.ishan.realtimeupdates.store;

import org.springframework.stereotype.Component;
import org.springframework.web.context.request.async.DeferredResult;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

@Component
public class AsyncEventStore {

    private final Queue<DeferredResult<String>> waitingClients =
            new ConcurrentLinkedQueue<>();

    public void register(DeferredResult<String> deferredResult) {
        waitingClients.add(deferredResult);

        deferredResult.onCompletion(() ->
                waitingClients.remove(deferredResult));

        deferredResult.onTimeout(() ->
                waitingClients.remove(deferredResult));
    }

    public void publish(String event) {
        for (DeferredResult<String> client : waitingClients) {
            client.setResult(event);
        }
        waitingClients.clear();
    }
}
