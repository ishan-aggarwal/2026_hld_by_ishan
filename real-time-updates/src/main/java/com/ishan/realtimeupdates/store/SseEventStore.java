package com.ishan.realtimeupdates.store;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

@Component
public class SseEventStore {

    private final Set<SseEmitter> emitters = new CopyOnWriteArraySet<>();

    public SseEmitter register() {
        SseEmitter emitter = new SseEmitter(0L); // no timeout

        emitters.add(emitter);

        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> emitters.remove(emitter));
        emitter.onError(e -> emitters.remove(emitter));

        return emitter;
    }

    public void publish(String event) {
        for (SseEmitter emitter : emitters) {
            try {
                emitter.send(SseEmitter.event()
                        .name("message")
                        .data(event));
            } catch (IOException ex) {
                emitters.remove(emitter);
            }
        }
    }
}
