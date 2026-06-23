import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import api from '../services/api'

const STORAGE_KEY = 'bmp-session'

export const useAuthStore = defineStore('auth', () => {
  const token = ref('')
  const refreshToken = ref('')
  const role = ref('')
  const name = ref('')
  const userId = ref('')

  function loadSession() {
    const session = JSON.parse(localStorage.getItem(STORAGE_KEY) || '{}')
    token.value = session.token || ''
    refreshToken.value = session.refreshToken || ''
    role.value = session.role || ''
    name.value = session.name || ''
    userId.value = session.userId || ''
  }

  function saveSession(session) {
    token.value = session.token
    refreshToken.value = session.refreshToken
    role.value = session.role
    name.value = session.name
    userId.value = session.userId
    localStorage.setItem(STORAGE_KEY, JSON.stringify(session))
  }

  async function login(payload) {
    const { data } = await api.post('/auth/login', payload)
    saveSession(data)
    return data
  }

  async function register(payload) {
    const { data } = await api.post('/auth/register', payload)
    saveSession(data)
    return data
  }

  function logout() {
    token.value = ''
    refreshToken.value = ''
    role.value = ''
    name.value = ''
    userId.value = ''
    localStorage.removeItem(STORAGE_KEY)
  }

  const isAuthenticated = computed(() => Boolean(token.value))

  return {
    token,
    refreshToken,
    role,
    name,
    userId,
    isAuthenticated,
    loadSession,
    login,
    register,
    logout,
  }
})
