package com.ishan.realtimeupdates.controller;

import com.ishan.realtimeupdates.store.SseEventStore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/sse")
public class SseController {

    private final SseEventStore store;

    public SseController(SseEventStore store) {
        this.store = store;
    }

    @GetMapping("/subscribe")
    public SseEmitter subscribe() {
        return store.register();
    }
}
