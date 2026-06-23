<script setup>
import { onMounted, reactive, ref } from 'vue'
import AppShell from '../layouts/AppShell.vue'
import BabysitterCard from '../components/BabysitterCard.vue'
import api from '../services/api'

const loading = ref(false)
const results = ref([])
const total = ref(0)
const filters = reactive({
  city: '',
  district: '',
  rating: null,
  minExperience: null,
  page: 1,
  size: 6,
})

async function search() {
  loading.value = true
  try {
    const { data } = await api.get('/babysitters', {
      params: {
        city: filters.city || undefined,
        district: filters.district || undefined,
        rating: filters.rating || undefined,
        minExperience: filters.minExperience || undefined,
        page: filters.page - 1,
        size: filters.size,
      },
    })
    results.value = data.content || []
    total.value = data.totalElements || 0
  } finally {
    loading.value = false
  }
}

onMounted(search)
</script>

<template>
  <AppShell title="Search Babysitters">
    <v-container class="page-section">
      <v-card rounded="xl" class="mb-6">
        <v-card-text>
          <v-row>
            <v-col cols="12" md="3"><v-text-field v-model="filters.city" label="City" variant="outlined" hide-details /></v-col>
            <v-col cols="12" md="3"><v-text-field v-model="filters.district" label="District" variant="outlined" hide-details /></v-col>
            <v-col cols="12" md="3"><v-text-field v-model="filters.rating" label="Minimum rating" type="number" variant="outlined" hide-details /></v-col>
            <v-col cols="12" md="3"><v-text-field v-model="filters.minExperience" label="Min experience" type="number" variant="outlined" hide-details /></v-col>
          </v-row>
          <div class="d-flex justify-end mt-4">
            <v-btn color="primary" @click="search">Search</v-btn>
          </div>
        </v-card-text>
      </v-card>

      <v-row>
        <v-col v-if="loading" cols="12" class="text-center py-10">
          <v-progress-circular indeterminate color="primary" />
        </v-col>
        <v-col v-for="babysitter in results" :key="babysitter.id" cols="12" md="4">
          <BabysitterCard :babysitter="babysitter" />
        </v-col>
      </v-row>

      <div class="d-flex justify-center mt-6">
        <v-pagination v-model="filters.page" :length="Math.max(1, Math.ceil(total / filters.size))" @update:model-value="search" />
      </div>
    </v-container>
  </AppShell>
</template>
