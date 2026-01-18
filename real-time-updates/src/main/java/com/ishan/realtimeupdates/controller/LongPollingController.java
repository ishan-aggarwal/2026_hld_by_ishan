package com.ishan.realtimeupdates.controller;

import com.ishan.realtimeupdates.store.EventStore;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/long-polling")
public class LongPollingController {

    private final EventStore store;

    public LongPollingController(EventStore store) {
        this.store = store;
    }

    @GetMapping("/updates")
    public ResponseEntity<String> longPoll() throws InterruptedException {
        String event = store.waitForEvent(30_000);

        if (event != null) {
            return ResponseEntity.ok(event);
        }
        return ResponseEntity.noContent().build();
    }
}


/*
Long Polling endpoint
What this shows
    Server waits
    Single request stays open
    Near-real-time delivery
 */