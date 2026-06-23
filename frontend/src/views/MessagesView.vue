<script setup>
import { computed, onMounted, ref } from 'vue'
import AppShell from '../layouts/AppShell.vue'
import { useAuthStore } from '../stores/auth'
import api from '../services/api'
import { connectChat, disconnectChat, sendChatMessage, subscribeConversation } from '../services/chat'

const auth = useAuthStore()
auth.loadSession()

const receiverId = ref('')
const messageText = ref('')
const messages = ref([])
let subscription = null

const conversationId = computed(() => {
  if (!receiverId.value) return ''
  return auth.userId <= receiverId.value ? `${auth.userId}_${receiverId.value}` : `${receiverId.value}_${auth.userId}`
})

async function loadConversation() {
  if (!conversationId.value) return
  const { data } = await api.get(`/messages/${conversationId.value}`)
  messages.value = data
}

function connect() {
  const client = connectChat()
  client.onConnect = () => {
    if (subscription) subscription.unsubscribe()
    subscription = subscribeConversation(conversationId.value, (message) => {
      messages.value.push(message)
    })
  }
}

async function send() {
  if (!receiverId.value || !messageText.value) return
  const payload = { receiverId: receiverId.value, message: messageText.value }
  const { data } = await api.post('/messages', payload)
  messages.value.push(data)
  sendChatMessage({ senderId: auth.userId, receiverId: receiverId.value, message: messageText.value })
  messageText.value = ''
}

onMounted(() => connect())
window.addEventListener('beforeunload', disconnectChat)
</script>

<template>
  <AppShell title="Messages">
    <v-container class="page-section">
      <v-card rounded="xl">
        <v-card-text>
          <v-text-field v-model="receiverId" label="Other user ID" variant="outlined" class="mb-2" />
          <v-btn color="primary" class="mb-4" @click="loadConversation">Load conversation</v-btn>
          <v-list lines="two" class="mb-4">
            <v-list-item v-for="message in messages" :key="message.id || message.timestamp">
              <v-list-item-title>{{ message.message }}</v-list-item-title>
              <v-list-item-subtitle>{{ message.senderId }} · {{ message.timestamp }}</v-list-item-subtitle>
            </v-list-item>
          </v-list>
          <div class="d-flex ga-2">
            <v-text-field v-model="messageText" label="Type a message" variant="outlined" hide-details />
            <v-btn color="primary" @click="send">Send</v-btn>
          </div>
        </v-card-text>
      </v-card>
    </v-container>
  </AppShell>
</template>
