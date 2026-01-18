package com.ishan.realtimeupdates.controller;

import com.ishan.realtimeupdates.store.SseEventStore;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/sse-events")
public class SseEventProducerController {

    private final SseEventStore store;

    public SseEventProducerController(SseEventStore store) {
        this.store = store;
    }

    @PostMapping("/publish")
    public void publish(@RequestBody String message) {
        store.publish(message);
    }
}
