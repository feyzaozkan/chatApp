import React, { useState, useEffect, useRef } from "react";

const Chat = () => {
  const [messages, setMessages] = useState<string[]>([]);
  const [input, setInput] = useState("");
  const [username, setUsername] = useState("");
  const [joined, setJoined] = useState(false);
  const ws = useRef<WebSocket | null>(null);

  useEffect(() => {
    ws.current = new WebSocket("ws://localhost:8080/ws");

    ws.current.onopen = () => console.log("WebSocket connected");
    ws.current.onmessage = (event) => setMessages(prev => [...prev, event.data]);
    ws.current.onclose = () => console.log("WebSocket disconnected");

    return () => ws.current?.close();
  }, []);

  const joinChat = () => {
    if (username && ws.current?.readyState === WebSocket.OPEN) {
      ws.current.send(`/join ${username}`);
      setJoined(true);
    }
  };

  const sendMessage = () => {
    if (input && ws.current?.readyState === WebSocket.OPEN) {
      ws.current.send(input);
      setInput("");
    }
  };

  const handleKeyPress = (e: React.KeyboardEvent<HTMLInputElement>) => {
    if (e.key === "Enter") {
      joined ? sendMessage() : joinChat();
    }
  };

  return (
    <div style={{ padding: "20px" }}>
      {!joined ? (
        <div>
          <input
            placeholder="Enter your username..."
            value={username}
            onChange={e => setUsername(e.target.value)}
            onKeyPress={handleKeyPress}
          />
          <button onClick={joinChat}>Join Chat</button>
        </div>
      ) : (
        <>
          <h2>Chat as {username}</h2>
          <div style={{ border: "1px solid gray", height: "300px", overflowY: "auto", padding: "10px", marginBottom: "10px" }}>
            {messages.map((msg, idx) => <div key={idx}>{msg}</div>)}
          </div>
          <input
            type="text"
            value={input}
            onChange={e => setInput(e.target.value)}
            onKeyPress={handleKeyPress}
            placeholder="Type a message..."
            style={{ width: "80%", marginRight: "10px" }}
          />
          <button onClick={sendMessage}>Send</button>
        </>
      )}
    </div>
  );
};

export default Chat;
