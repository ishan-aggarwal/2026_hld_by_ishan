package com.ishan.realtimeupdates.websocket;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

@Controller
public class WebSocketController {

    @MessageMapping("/chat")
    @SendTo("/topic/messages")
    public ChatMessage handleMessage(ChatMessage message) {
        // Server can modify / enrich message
        System.out.println("WebSocket message received: " + message.getContent());
        return message;
    }
}
