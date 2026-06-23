<script setup>
import { computed, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useTheme } from 'vuetify'
import { useAuthStore } from '../stores/auth'

const props = defineProps({
  title: {
    type: String,
    default: 'Babysitter Platform',
  },
})

const auth = useAuthStore()
auth.loadSession()

const router = useRouter()
const theme = useTheme()
const drawer = ref(false)
const isDark = ref(localStorage.getItem('bmp-theme') === 'dark')

theme.global.name.value = isDark.value ? 'dark' : 'light'

watch(isDark, (value) => {
  theme.global.name.value = value ? 'dark' : 'light'
  localStorage.setItem('bmp-theme', value ? 'dark' : 'light')
})

const menuItems = computed(() => {
  const shared = [
    { title: 'Home', to: '/' },
    { title: 'Search', to: '/search' },
  ]

  if (!auth.isAuthenticated) {
    return [...shared, { title: 'Login', to: '/login' }, { title: 'Register', to: '/register' }]
  }

  const authenticated = [
    { title: 'Profile', to: '/profile' },
    { title: 'Bookings', to: '/bookings' },
    { title: 'Messages', to: '/messages' },
  ]

  if (auth.role === 'FAMILY') {
    authenticated.unshift({ title: 'Dashboard', to: '/family/dashboard' })
    authenticated.push({ title: 'Favorites', to: '/favorites' })
  }
  if (auth.role === 'BABYSITTER') {
    authenticated.unshift({ title: 'Dashboard', to: '/babysitter/dashboard' })
  }
  if (auth.role === 'ADMIN') {
    authenticated.unshift({ title: 'Dashboard', to: '/admin/dashboard' })
    authenticated.push({ title: 'Approvals', to: '/admin/approvals' })
  }

  return [...shared, ...authenticated]
})

function logout() {
  auth.logout()
  router.push('/login')
}
</script>

<template>
  <v-app>
    <v-navigation-drawer v-model="drawer" temporary>
      <v-list nav>
        <v-list-item
          v-for="item in menuItems"
          :key="item.to"
          :title="item.title"
          :to="item.to"
          rounded="lg"
          router
        />
      </v-list>
    </v-navigation-drawer>

    <v-app-bar flat color="surface">
      <v-app-bar-nav-icon @click="drawer = !drawer" />
      <v-toolbar-title>{{ title }}</v-toolbar-title>
      <v-spacer />
      <v-chip v-if="auth.isAuthenticated" variant="tonal" class="mr-3">{{ auth.name }} · {{ auth.role }}</v-chip>
      <v-btn :icon="isDark ? 'mdi-weather-night' : 'mdi-weather-sunny'" variant="text" @click="isDark = !isDark" />
      <v-btn v-if="auth.isAuthenticated" variant="text" @click="logout">Logout</v-btn>
    </v-app-bar>

    <v-main>
      <slot />
    </v-main>
  </v-app>
</template>
