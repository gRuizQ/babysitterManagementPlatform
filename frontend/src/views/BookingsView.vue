<script setup>
import { onMounted, ref } from 'vue'
import AppShell from '../layouts/AppShell.vue'
import { useAuthStore } from '../stores/auth'
import api from '../services/api'

const auth = useAuthStore()
auth.loadSession()
const bookings = ref([])
const loading = ref(false)

async function loadBookings() {
  loading.value = true
  try {
    const { data } = await api.get('/bookings')
    bookings.value = data
  } finally {
    loading.value = false
  }
}

async function action(id, type) {
  await api.put(`/bookings/${id}/${type}`)
  await loadBookings()
}

onMounted(loadBookings)
</script>

<template>
  <AppShell title="Bookings">
    <v-container class="page-section">
      <v-card rounded="xl">
        <v-card-title>Booking management</v-card-title>
        <v-divider />
        <v-table>
          <thead><tr><th>Date</th><th>Status</th><th>Time</th><th>Notes</th><th>Actions</th></tr></thead>
          <tbody>
            <tr v-for="booking in bookings" :key="booking.id">
              <td>{{ booking.date }}</td>
              <td>{{ booking.status }}</td>
              <td>{{ booking.startTime }} - {{ booking.endTime }}</td>
              <td>{{ booking.notes }}</td>
              <td>
                <div class="d-flex ga-2 flex-wrap">
                  <v-btn v-if="auth.role === 'BABYSITTER' && booking.status === 'PENDING'" size="x-small" color="success" @click="action(booking.id, 'accept')">Accept</v-btn>
                  <v-btn v-if="auth.role === 'BABYSITTER' && booking.status === 'PENDING'" size="x-small" color="error" @click="action(booking.id, 'reject')">Reject</v-btn>
                  <v-btn v-if="auth.role === 'FAMILY' && booking.status === 'ACCEPTED'" size="x-small" color="primary" @click="action(booking.id, 'complete')">Complete</v-btn>
                  <v-btn v-if="booking.status !== 'COMPLETED' && booking.status !== 'CANCELLED'" size="x-small" variant="outlined" @click="action(booking.id, 'cancel')">Cancel</v-btn>
                </div>
              </td>
            </tr>
          </tbody>
        </v-table>
      </v-card>
    </v-container>
  </AppShell>
</template>
