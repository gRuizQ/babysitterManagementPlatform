<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import AppShell from '../layouts/AppShell.vue'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const router = useRouter()
const loading = ref(false)
const error = ref('')
const form = reactive({
  fullName: '',
  email: '',
  password: '',
  phoneNumber: '',
  role: 'FAMILY',
})

async function submit() {
  loading.value = true
  error.value = ''
  try {
    const session = await auth.register(form)
    if (session.role === 'FAMILY') router.push('/family/dashboard')
    else router.push('/babysitter/dashboard')
  } catch (err) {
    error.value = err.response?.data?.message || 'Unable to register'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <AppShell title="Register">
    <v-container class="fill-height d-flex align-center justify-center">
      <v-card class="auth-card pa-4" rounded="xl">
        <v-card-title class="text-h5">Create your account</v-card-title>
        <v-card-subtitle>Families and babysitters can join in a few steps.</v-card-subtitle>
        <v-card-text>
          <v-alert v-if="error" type="error" variant="tonal" class="mb-4">{{ error }}</v-alert>
          <v-form @submit.prevent="submit">
            <v-text-field v-model="form.fullName" label="Full name" variant="outlined" class="mb-2" />
            <v-text-field v-model="form.email" label="Email" type="email" variant="outlined" class="mb-2" />
            <v-text-field v-model="form.password" label="Password" type="password" hint="Minimum 8 characters" variant="outlined" class="mb-2" />
            <v-text-field v-model="form.phoneNumber" label="Phone number" variant="outlined" class="mb-2" />
            <v-select v-model="form.role" :items="['FAMILY', 'BABYSITTER']" label="Role" variant="outlined" class="mb-4" />
            <v-btn :loading="loading" color="primary" type="submit" block size="large">Register</v-btn>
          </v-form>
        </v-card-text>
      </v-card>
    </v-container>
  </AppShell>
</template>
