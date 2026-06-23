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

const completedCount = computed(() => bookings.value.filter((booking) => booking.status === 'COMPLETED').length)

async function loadDashboard() {
  loading.value = true
  try {
    const [{ data: profileData }, { data: bookingData }] = await Promise.all([
      api.get(`/families/${auth.userId}`),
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
  <AppShell title="Family Dashboard">
    <v-container class="page-section">
      <v-row>
        <v-col cols="12" md="4">
          <v-card rounded="xl" class="pa-4"><div class="text-overline">Favorites</div><div class="text-h4">{{ profile?.favoriteBabysitterIds?.length || 0 }}</div></v-card>
        </v-col>
        <v-col cols="12" md="4">
          <v-card rounded="xl" class="pa-4"><div class="text-overline">Bookings</div><div class="text-h4">{{ bookings.length }}</div></v-card>
        </v-col>
        <v-col cols="12" md="4">
          <v-card rounded="xl" class="pa-4"><div class="text-overline">Completed</div><div class="text-h4">{{ completedCount }}</div></v-card>
        </v-col>
      </v-row>

      <v-card rounded="xl" class="mt-6">
        <v-card-title>Recent bookings</v-card-title>
        <v-divider />
        <v-table>
          <thead><tr><th>Date</th><th>Status</th><th>Time</th></tr></thead>
          <tbody>
            <tr v-for="booking in bookings" :key="booking.id">
              <td>{{ booking.date }}</td>
              <td>{{ booking.status }}</td>
              <td>{{ booking.startTime }} - {{ booking.endTime }}</td>
            </tr>
          </tbody>
        </v-table>
      </v-card>
    </v-container>
  </AppShell>
</template>
