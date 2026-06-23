<script setup>
import { onMounted, ref } from 'vue'
import AppShell from '../layouts/AppShell.vue'
import api from '../services/api'

const pending = ref([])
const loading = ref(false)

async function loadPending() {
  loading.value = true
  try {
    const { data } = await api.get('/babysitters/pending')
    pending.value = data
  } finally {
    loading.value = false
  }
}

async function approve(id) {
  await api.put(`/admin/babysitters/${id}/approve`)
  await loadPending()
}

onMounted(loadPending)
</script>

<template>
  <AppShell title="Approval Queue">
    <v-container class="page-section">
      <v-card rounded="xl">
        <v-card-title>Pending babysitter approvals</v-card-title>
        <v-divider />
        <v-list>
          <v-list-item v-for="profile in pending" :key="profile.id">
            <v-list-item-title>{{ profile.name }}</v-list-item-title>
            <v-list-item-subtitle>{{ profile.city }} · {{ profile.yearsOfExperience || 0 }} years</v-list-item-subtitle>
            <template #append>
              <v-btn color="primary" size="small" @click="approve(profile.id)">Approve</v-btn>
            </template>
          </v-list-item>
        </v-list>
        <v-card-text v-if="!loading && pending.length === 0">No pending profiles right now.</v-card-text>
      </v-card>
    </v-container>
  </AppShell>
</template>
