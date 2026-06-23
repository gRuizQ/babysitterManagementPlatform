<script setup>
import { onMounted, ref } from 'vue'
import AppShell from '../layouts/AppShell.vue'
import BabysitterCard from '../components/BabysitterCard.vue'
import { useAuthStore } from '../stores/auth'
import api from '../services/api'

const auth = useAuthStore()
auth.loadSession()
const favorites = ref([])

async function loadFavorites() {
  const [{ data: profile }, { data: search }] = await Promise.all([
    api.get(`/families/${auth.userId}`),
    api.get('/babysitters', { params: { size: 100, page: 0 } }),
  ])
  const favoriteIds = profile.favoriteBabysitterIds || []
  favorites.value = (search.content || []).filter((profileItem) => favoriteIds.includes(profileItem.userId))
}

onMounted(loadFavorites)
</script>

<template>
  <AppShell title="Favorites">
    <v-container class="page-section">
      <v-row>
        <v-col v-for="babysitter in favorites" :key="babysitter.id" cols="12" md="4">
          <BabysitterCard :babysitter="babysitter" />
        </v-col>
      </v-row>
      <v-alert v-if="favorites.length === 0" type="info" variant="tonal">No favorites saved yet.</v-alert>
    </v-container>
  </AppShell>
</template>
