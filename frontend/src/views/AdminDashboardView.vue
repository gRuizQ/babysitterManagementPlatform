<script setup>
import { onMounted, ref } from 'vue'
import AppShell from '../layouts/AppShell.vue'
import api from '../services/api'

const stats = ref(null)
const loading = ref(false)

async function loadStats() {
  loading.value = true
  try {
    const { data } = await api.get('/admin/dashboard')
    stats.value = data
  } finally {
    loading.value = false
  }
}

onMounted(loadStats)
</script>

<template>
  <AppShell title="Admin Dashboard">
    <v-container class="page-section">
      <v-row v-if="stats">
        <v-col cols="12" md="3"><v-card rounded="xl" class="pa-4"><div class="text-overline">Users</div><div class="text-h4">{{ stats.totalUsers }}</div></v-card></v-col>
        <v-col cols="12" md="3"><v-card rounded="xl" class="pa-4"><div class="text-overline">Families</div><div class="text-h4">{{ stats.totalFamilies }}</div></v-card></v-col>
        <v-col cols="12" md="3"><v-card rounded="xl" class="pa-4"><div class="text-overline">Babysitters</div><div class="text-h4">{{ stats.totalBabysitters }}</div></v-card></v-col>
        <v-col cols="12" md="3"><v-card rounded="xl" class="pa-4"><div class="text-overline">Pending Approvals</div><div class="text-h4">{{ stats.pendingApprovals }}</div></v-card></v-col>
        <v-col cols="12" md="4"><v-card rounded="xl" class="pa-4"><div class="text-overline">Total Bookings</div><div class="text-h4">{{ stats.totalBookings }}</div></v-card></v-col>
        <v-col cols="12" md="4"><v-card rounded="xl" class="pa-4"><div class="text-overline">Completed Services</div><div class="text-h4">{{ stats.completedServices }}</div></v-card></v-col>
        <v-col cols="12" md="4"><v-card rounded="xl" class="pa-4"><div class="text-overline">Average Rating</div><div class="text-h4">{{ stats.averagePlatformRating?.toFixed?.(1) || 0 }}</div></v-card></v-col>
      </v-row>
      <div v-else class="text-center py-10"><v-progress-circular indeterminate color="primary" /></div>
    </v-container>
  </AppShell>
</template>
