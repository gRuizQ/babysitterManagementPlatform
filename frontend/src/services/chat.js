import { Client } from '@stomp/stompjs'
import SockJS from 'sockjs-client/dist/sockjs'

let client

export function connectChat(onMessage) {
  const wsUrl = (import.meta.env.VITE_WS_URL || 'http://localhost:8080/ws')
  client = new Client({
    webSocketFactory: () => new SockJS(wsUrl),
    reconnectDelay: 5000,
    debug: () => {},
  })

  client.onConnect = () => {
    if (typeof onMessage === 'function') {
      onMessage({ type: 'connected' })
    }
  }

  client.activate()
  return client
}

export function subscribeConversation(conversationId, callback) {
  if (!client || !client.connected) {
    return null
  }
  return client.subscribe(`/topic/conversations/${conversationId}`, (frame) => {
    callback(JSON.parse(frame.body))
  })
}

export function sendChatMessage(payload) {
  if (!client || !client.connected) {
    return
  }
  client.publish({
    destination: '/app/chat.send',
    body: JSON.stringify(payload),
  })
}

export function disconnectChat() {
  if (client) {
    client.deactivate()
    client = null
  }
}
