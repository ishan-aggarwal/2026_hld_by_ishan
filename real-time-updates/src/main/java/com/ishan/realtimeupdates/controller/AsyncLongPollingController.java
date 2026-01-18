package com.ishan.realtimeupdates.controller;

import com.ishan.realtimeupdates.store.AsyncEventStore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.async.DeferredResult;

@RestController
@RequestMapping("/async-long-poll")
public class AsyncLongPollingController {

    private final AsyncEventStore store;

    public AsyncLongPollingController(AsyncEventStore store) {
        this.store = store;
    }

    @GetMapping("/updates")
    public DeferredResult<String> longPoll() {
        // 30-second timeout
        DeferredResult<String> deferredResult =
                new DeferredResult<>(30_000L);

        store.register(deferredResult);

        deferredResult.onTimeout(() ->
                deferredResult.setResult("No updates (timeout)"));

        return deferredResult;
    }
}
