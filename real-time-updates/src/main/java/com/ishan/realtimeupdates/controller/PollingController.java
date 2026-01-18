package com.ishan.realtimeupdates.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequestMapping("/polling")
public class PollingController {

    @GetMapping("/updates")
    public String getUpdates() {
        return "Polling response at " + Instant.now();
    }
}

/*
Simple Polling (HTTP + Keep-Alive)
What this shows
    Immediate response
    Client must call repeatedly
    Keep-Alive just reuses TCP connection
 */