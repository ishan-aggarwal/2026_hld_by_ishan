package com.ishan.realtimeupdates.controller;

import com.ishan.realtimeupdates.store.EventStore;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/events")
public class EventProducerController {

    private final EventStore store;

    public EventProducerController(EventStore store) {
        this.store = store;
    }

    @PostMapping("/publish")
    public void publish(@RequestBody String message) {
        store.publish(message);
    }
}
