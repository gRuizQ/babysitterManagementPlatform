<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import AppShell from '../layouts/AppShell.vue'
import { useAuthStore } from '../stores/auth'
import api from '../services/api'

const route = useRoute()
const auth = useAuthStore()
auth.loadSession()

const babysitter = ref(null)
const reviews = ref([])
const loading = ref(false)
const reviewLoading = ref(false)
const bookingError = ref('')
const bookingSuccess = ref('')
const booking = reactive({
  date: '',
  startTime: '18:00',
  endTime: '21:00',
  notes: '',
})

const canBook = computed(() => auth.role === 'FAMILY')

async function loadProfile() {
  loading.value = true
  try {
    const [{ data: profile }, { data: ratingData }] = await Promise.all([
      api.get(`/babysitters/${route.params.id}`),
      api.get(`/reviews/babysitter/${route.params.id}`),
    ])
    babysitter.value = profile
    reviews.value = ratingData
  } finally {
    loading.value = false
  }
}

async function submitBooking() {
  if (!babysitter.value) return
  reviewLoading.value = true
  bookingError.value = ''
  bookingSuccess.value = ''
  try {
    await api.post('/bookings', {
      babysitterId: babysitter.value.userId,
      date: booking.date,
      startTime: booking.startTime,
      endTime: booking.endTime,
      notes: booking.notes,
    })
    bookingSuccess.value = 'Booking request sent successfully.'
  } catch (err) {
    bookingError.value = err.response?.data?.message || 'Unable to create booking'
  } finally {
    reviewLoading.value = false
  }
}

onMounted(loadProfile)
</script>

<template>
  <AppShell title="Babysitter Details">
    <v-container class="page-section">
      <v-row v-if="loading">
        <v-col cols="12" class="text-center py-10"><v-progress-circular indeterminate color="primary" /></v-col>
      </v-row>

      <template v-else-if="babysitter">
        <v-row>
          <v-col cols="12" md="8">
            <v-card rounded="xl" class="mb-6">
              <v-card-item>
                <template #prepend>
                  <v-avatar size="72" color="primary" variant="tonal">
                    <v-img v-if="babysitter.profilePhoto" :src="babysitter.profilePhoto" cover />
                    <span v-else>{{ babysitter.name?.charAt(0) }}</span>
                  </v-avatar>
                </template>
                <v-card-title>{{ babysitter.name }}</v-card-title>
                <v-card-subtitle>{{ babysitter.city }} · {{ babysitter.district }}</v-card-subtitle>
              </v-card-item>
              <v-card-text>
                <v-rating :model-value="babysitter.averageRating" color="amber" half-increments readonly />
                <p class="mt-4">{{ babysitter.description }}</p>
                <div class="d-flex flex-wrap ga-2">
                  <v-chip variant="tonal">EUR {{ babysitter.hourlyRate }}/h</v-chip>
                  <v-chip variant="tonal">{{ babysitter.yearsOfExperience }} years experience</v-chip>
                  <v-chip v-for="certification in babysitter.certifications || []" :key="certification">{{ certification }}</v-chip>
                </div>
              </v-card-text>
            </v-card>

            <v-card rounded="xl">
              <v-card-title>Reviews</v-card-title>
              <v-divider />
              <v-list>
                <v-list-item v-for="review in reviews" :key="review.id">
                  <template #prepend>
                    <v-avatar color="amber" variant="tonal">{{ review.rating }}</v-avatar>
                  </template>
                  <v-list-item-title>{{ review.comment }}</v-list-item-title>
                  <v-list-item-subtitle>{{ new Date(review.createdAt).toLocaleString() }}</v-list-item-subtitle>
                </v-list-item>
              </v-list>
            </v-card>
          </v-col>

          <v-col cols="12" md="4">
            <v-card rounded="xl" v-if="canBook">
              <v-card-title>Request booking</v-card-title>
              <v-card-text>
                <v-alert v-if="bookingError" type="error" variant="tonal" class="mb-4">{{ bookingError }}</v-alert>
                <v-alert v-if="bookingSuccess" type="success" variant="tonal" class="mb-4">{{ bookingSuccess }}</v-alert>
                <v-text-field v-model="booking.date" label="Date" type="date" variant="outlined" class="mb-2" />
                <v-text-field v-model="booking.startTime" label="Start time" type="time" variant="outlined" class="mb-2" />
                <v-text-field v-model="booking.endTime" label="End time" type="time" variant="outlined" class="mb-2" />
                <v-textarea v-model="booking.notes" label="Notes" variant="outlined" />
                <v-btn :loading="reviewLoading" color="primary" block @click="submitBooking">Send request</v-btn>
              </v-card-text>
            </v-card>
          </v-col>
        </v-row>
      </template>
    </v-container>
  </AppShell>
</template>
