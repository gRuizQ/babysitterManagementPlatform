<script setup>
import { onMounted, ref } from 'vue'
import AppShell from '../layouts/AppShell.vue'
import BabysitterCard from '../components/BabysitterCard.vue'
import api from '../services/api'

const featured = ref([])
const loading = ref(false)

async function loadFeatured() {
  loading.value = true
  try {
    const { data } = await api.get('/babysitters', { params: { size: 3, page: 0 } })
    featured.value = data.content || []
  } finally {
    loading.value = false
  }
}

onMounted(loadFeatured)
</script>

<template>
  <AppShell title="Babysitter Management Platform">
    <v-container class="page-section">
      <v-row align="center" class="mb-10">
        <v-col cols="12" md="6">
          <v-chip color="primary" variant="tonal" class="mb-4">Trusted Family Care Marketplace</v-chip>
          <h1 class="text-h3 font-weight-bold mb-4">Connect families with verified babysitters.</h1>
          <p class="text-body-1 mb-6">
            Search by city, availability, rating, and price. Manage bookings, chat in real time, leave reviews, and monitor platform activity from a dedicated admin area.
          </p>
          <div class="d-flex ga-3 flex-wrap">
            <v-btn color="primary" size="large" to="/search">Find a babysitter</v-btn>
            <v-btn size="large" variant="outlined" to="/register">Create account</v-btn>
          </div>
        </v-col>
        <v-col cols="12" md="6">
          <v-card rounded="xl" elevation="2">
            <v-card-text>
              <v-row>
                <v-col cols="6">
                  <v-sheet color="primary" rounded="xl" class="pa-6 text-white">
                    <div class="text-overline">Families</div>
                    <div class="text-h4 font-weight-bold">Search faster</div>
                    <div class="text-body-2">Smart filters, favorites, and secure booking flow.</div>
                  </v-sheet>
                </v-col>
                <v-col cols="6">
                  <v-sheet color="secondary" rounded="xl" class="pa-6 text-white">
                    <div class="text-overline">Babysitters</div>
                    <div class="text-h4 font-weight-bold">Grow professionally</div>
                    <div class="text-body-2">Manage profile, availability, requests, and reviews.</div>
                  </v-sheet>
                </v-col>
                <v-col cols="12">
                  <v-sheet rounded="xl" class="pa-6 border">
                    <div class="text-overline">Admins</div>
                    <div class="text-h5 font-weight-bold mb-2">See approvals, totals, and platform health in one place.</div>
                    <div class="text-body-2">Role-based dashboards, analytics, moderation, and ready-to-extend architecture.</div>
                  </v-sheet>
                </v-col>
              </v-row>
            </v-card-text>
          </v-card>
        </v-col>
      </v-row>

      <div class="d-flex align-center justify-space-between mb-4">
        <div>
          <div class="text-overline">Featured Professionals</div>
          <h2 class="text-h5 font-weight-bold">Top rated babysitters</h2>
        </div>
        <v-btn variant="text" to="/search">View all</v-btn>
      </div>

      <v-row>
        <v-col v-if="loading" cols="12" class="text-center py-8">
          <v-progress-circular indeterminate color="primary" />
        </v-col>
        <v-col v-for="babysitter in featured" :key="babysitter.id" cols="12" md="4">
          <BabysitterCard :babysitter="babysitter" />
        </v-col>
      </v-row>
    </v-container>
  </AppShell>
</template>
