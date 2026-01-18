package com.ishan.realtimeupdates.controller;

import com.ishan.realtimeupdates.store.AsyncEventStore;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/async-events")
public class AsyncEventProducerController {

    private final AsyncEventStore asyncEventStore;

    public AsyncEventProducerController(AsyncEventStore asyncEventStore) {
        this.asyncEventStore = asyncEventStore;
    }

    @PostMapping("/publish")
    public void publish(@RequestBody String message) {
        asyncEventStore.publish(message);
    }
}
