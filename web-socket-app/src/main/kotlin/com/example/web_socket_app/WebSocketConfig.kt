package com.example.websocketapp

import org.springframework.context.annotation.Configuration
import org.springframework.web.socket.config.annotation.EnableWebSocket
import org.springframework.web.socket.config.annotation.WebSocketConfigurer
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry

@Configuration
@EnableWebSocket
class WebSocketConfig : WebSocketConfigurer {
    override fun registerWebSocketHandlers(registry: WebSocketHandlerRegistry) {
        println("Registering WebSocket handlers")
        registry.addHandler(CoroutineWebSocketHandler(), "/ws")
            .setAllowedOrigins("*") // Her yerden bağlanılabilir
    }
}
