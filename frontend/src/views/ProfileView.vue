<script setup>
import { onMounted, reactive, ref } from 'vue'
import AppShell from '../layouts/AppShell.vue'
import { useAuthStore } from '../stores/auth'
import api from '../services/api'

const auth = useAuthStore()
auth.loadSession()

const familyForm = reactive({ responsiblePersonName: '', phoneNumber: '', city: '', district: '', numberOfChildren: 0, childrenAges: [], emergencyContact: '', preferredBabysitterRequirements: '', favoriteBabysitterIds: [], profilePhoto: '' })
const babysitterForm = reactive({ profilePhoto: '', age: 18, description: '', yearsOfExperience: 0, hourlyRate: 0, city: '', district: '', certifications: [], experienceHistory: [], availability: [] })
const currentProfileId = ref('')
const loading = ref(false)
const success = ref('')

async function loadProfile() {
  loading.value = true
  try {
    if (auth.role === 'FAMILY') {
      const { data } = await api.get(`/families/${auth.userId}`)
      Object.assign(familyForm, data)
      currentProfileId.value = data.id
    }
    if (auth.role === 'BABYSITTER') {
      const { data } = await api.get(`/babysitters/user/${auth.userId}`)
      Object.assign(babysitterForm, { ...data, certifications: data.certifications || [], experienceHistory: data.experienceHistory || [], availability: data.availability || [] })
      currentProfileId.value = data.id
    }
  } finally {
    loading.value = false
  }
}

async function saveProfile() {
  success.value = ''
  if (auth.role === 'FAMILY') {
    await api.put(`/families/${auth.userId}`, familyForm)
  }
  if (auth.role === 'BABYSITTER') {
    await api.put(`/babysitters/${currentProfileId.value || 'me'}`, {
      ...babysitterForm,
      certifications: Array.isArray(babysitterForm.certifications) ? babysitterForm.certifications : String(babysitterForm.certifications || '').split(',').map((value) => value.trim()).filter(Boolean),
      experienceHistory: Array.isArray(babysitterForm.experienceHistory) ? babysitterForm.experienceHistory : String(babysitterForm.experienceHistory || '').split(',').map((value) => value.trim()).filter(Boolean),
      availability: [],
    })
  }
  success.value = 'Profile saved successfully.'
}

onMounted(loadProfile)
</script>

<template>
  <AppShell title="Profile">
    <v-container class="page-section">
      <v-card rounded="xl">
        <v-card-title>Manage profile</v-card-title>
        <v-card-text>
          <v-alert v-if="success" type="success" variant="tonal" class="mb-4">{{ success }}</v-alert>
          <template v-if="auth.role === 'FAMILY'">
            <v-row>
              <v-col cols="12" md="6"><v-text-field v-model="familyForm.responsiblePersonName" label="Responsible person" variant="outlined" /></v-col>
              <v-col cols="12" md="6"><v-text-field v-model="familyForm.phoneNumber" label="Phone" variant="outlined" /></v-col>
              <v-col cols="12" md="6"><v-text-field v-model="familyForm.city" label="City" variant="outlined" /></v-col>
              <v-col cols="12" md="6"><v-text-field v-model="familyForm.district" label="District" variant="outlined" /></v-col>
              <v-col cols="12" md="6"><v-text-field v-model="familyForm.numberOfChildren" label="Number of children" type="number" variant="outlined" /></v-col>
              <v-col cols="12" md="6"><v-text-field v-model="familyForm.emergencyContact" label="Emergency contact" variant="outlined" /></v-col>
              <v-col cols="12"><v-textarea v-model="familyForm.preferredBabysitterRequirements" label="Preferred babysitter requirements" variant="outlined" /></v-col>
            </v-row>
          </template>
          <template v-else-if="auth.role === 'BABYSITTER'">
            <v-row>
              <v-col cols="12" md="6"><v-text-field v-model="babysitterForm.age" label="Age" type="number" variant="outlined" /></v-col>
              <v-col cols="12" md="6"><v-text-field v-model="babysitterForm.hourlyRate" label="Hourly rate" type="number" variant="outlined" /></v-col>
              <v-col cols="12" md="6"><v-text-field v-model="babysitterForm.city" label="City" variant="outlined" /></v-col>
              <v-col cols="12" md="6"><v-text-field v-model="babysitterForm.district" label="District" variant="outlined" /></v-col>
              <v-col cols="12" md="6"><v-text-field v-model="babysitterForm.yearsOfExperience" label="Years of experience" type="number" variant="outlined" /></v-col>
              <v-col cols="12" md="6"><v-text-field v-model="babysitterForm.certifications" label="Certifications (comma separated)" variant="outlined" /></v-col>
              <v-col cols="12"><v-textarea v-model="babysitterForm.description" label="Description" variant="outlined" /></v-col>
              <v-col cols="12"><v-textarea v-model="babysitterForm.experienceHistory" label="Experience history (comma separated)" variant="outlined" /></v-col>
            </v-row>
          </template>
          <v-btn :loading="loading" color="primary" @click="saveProfile">Save profile</v-btn>
        </v-card-text>
      </v-card>
    </v-container>
  </AppShell>
</template>
