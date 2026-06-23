<script setup>
import { computed, onMounted, ref } from 'vue'
import AppShell from '../layouts/AppShell.vue'
import { useAuthStore } from '../stores/auth'
import api from '../services/api'

const auth = useAuthStore()
auth.loadSession()

const profile = ref(null)
const bookings = ref([])
const loading = ref(false)
const pendingBookings = computed(() => bookings.value.filter((booking) => booking.status === 'PENDING').length)

async function loadDashboard() {
  loading.value = true
  try {
    const [{ data: profileData }, { data: bookingData }] = await Promise.all([
      api.get(`/babysitters/user/${auth.userId}`),
      api.get('/bookings'),
    ])
    profile.value = profileData
    bookings.value = bookingData
  } finally {
    loading.value = false
  }
}

onMounted(loadDashboard)
</script>

<template>
  <AppShell title="Babysitter Dashboard">
    <v-container class="page-section">
      <v-row>
        <v-col cols="12" md="4"><v-card rounded="xl" class="pa-4"><div class="text-overline">Approval</div><div class="text-h4">{{ profile?.approved ? 'Approved' : 'Pending' }}</div></v-card></v-col>
        <v-col cols="12" md="4"><v-card rounded="xl" class="pa-4"><div class="text-overline">Rating</div><div class="text-h4">{{ profile?.averageRating || 0 }}</div></v-card></v-col>
        <v-col cols="12" md="4"><v-card rounded="xl" class="pa-4"><div class="text-overline">Pending Requests</div><div class="text-h4">{{ pendingBookings }}</div></v-card></v-col>
      </v-row>

      <v-card rounded="xl" class="mt-6">
        <v-card-title>Incoming requests</v-card-title>
        <v-divider />
        <v-list>
          <v-list-item v-for="booking in bookings" :key="booking.id">
            <v-list-item-title>{{ booking.date }} · {{ booking.startTime }} - {{ booking.endTime }}</v-list-item-title>
            <v-list-item-subtitle>{{ booking.status }}</v-list-item-subtitle>
          </v-list-item>
        </v-list>
      </v-card>
    </v-container>
  </AppShell>
</template>
