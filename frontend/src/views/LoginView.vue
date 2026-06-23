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
  email: 'family@babysitter.com',
  password: 'Password123!',
})

async function submit() {
  loading.value = true
  error.value = ''
  try {
    const session = await auth.login(form)
    if (session.role === 'FAMILY') router.push('/family/dashboard')
    else if (session.role === 'BABYSITTER') router.push('/babysitter/dashboard')
    else router.push('/admin/dashboard')
  } catch (err) {
    error.value = err.response?.data?.message || 'Unable to login'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <AppShell title="Login">
    <v-container class="fill-height d-flex align-center justify-center">
      <v-card class="auth-card pa-4" rounded="xl">
        <v-card-title class="text-h5">Welcome back</v-card-title>
        <v-card-subtitle>Use one of the seeded accounts or register a new profile.</v-card-subtitle>
        <v-card-text>
          <v-alert v-if="error" type="error" variant="tonal" class="mb-4">{{ error }}</v-alert>
          <v-form @submit.prevent="submit">
            <v-text-field v-model="form.email" label="Email" type="email" variant="outlined" class="mb-2" />
            <v-text-field v-model="form.password" label="Password" type="password" variant="outlined" class="mb-4" />
            <v-btn :loading="loading" color="primary" type="submit" block size="large">Login</v-btn>
          </v-form>
        </v-card-text>
      </v-card>
    </v-container>
  </AppShell>
</template>
