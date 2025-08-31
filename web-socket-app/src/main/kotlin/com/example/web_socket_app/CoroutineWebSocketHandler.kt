package com.example.websocketapp

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.springframework.web.socket.CloseStatus
import org.springframework.web.socket.WebSocketSession
import org.springframework.web.socket.handler.TextWebSocketHandler
import org.springframework.web.socket.TextMessage
import java.util.concurrent.ConcurrentHashMap

data class UserSession(val username: String, val session: WebSocketSession)

class CoroutineWebSocketHandler : TextWebSocketHandler() {

    private val sessions = ConcurrentHashMap<String, UserSession>()

    override fun handleTextMessage(session: WebSocketSession, message: TextMessage) {
        println("session: $session")
        CoroutineScope(Dispatchers.IO).launch {
            val payload = message.payload
            if (payload.startsWith("/join ")) {
                // User joins chat: /join Alice
                val username = payload.removePrefix("/join ").trim()
                sessions[session.id] = UserSession(username, session)
                broadcast("${username} joined the chat")
            } else {
                val user = sessions[session.id]
                val username = user?.username ?: "Anonymous"
                broadcast("$username: $payload")
            }
        }
    }

    override fun afterConnectionClosed(session: WebSocketSession, status: CloseStatus) {
        CoroutineScope(Dispatchers.IO).launch {
            val user = sessions.remove(session.id)
            if (user != null) {
                broadcast("${user.username} left the chat")
            }
        }
    }

    private fun broadcast(message: String) {
        sessions.values.forEach {
            it.session.sendMessage(TextMessage(message))
        }
    }
}
