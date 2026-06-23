<script setup>
defineProps({
  babysitter: {
    type: Object,
    required: true,
  },
})
</script>

<template>
  <v-card class="h-100" rounded="xl" elevation="1">
    <v-card-item>
      <template #prepend>
        <v-avatar size="56" color="primary" variant="tonal">
          <v-img v-if="babysitter.profilePhoto" :src="babysitter.profilePhoto" cover />
          <span v-else>{{ babysitter.name?.charAt(0) || 'B' }}</span>
        </v-avatar>
      </template>
      <v-card-title>{{ babysitter.name }}</v-card-title>
      <v-card-subtitle>{{ babysitter.city }} · {{ babysitter.district }}</v-card-subtitle>
    </v-card-item>

    <v-card-text>
      <div class="d-flex align-center ga-2 mb-3">
        <v-rating :model-value="babysitter.averageRating" color="amber" half-increments density="compact" readonly size="small" />
        <span>{{ babysitter.averageRating?.toFixed?.(1) || '0.0' }}</span>
      </div>
      <div class="text-truncate-2 mb-3">{{ babysitter.description || 'Professional babysitter profile available.' }}</div>
      <div class="d-flex flex-wrap ga-2 mb-3">
        <v-chip size="small" variant="tonal">{{ babysitter.yearsOfExperience || 0 }} yrs</v-chip>
        <v-chip size="small" variant="tonal">EUR {{ babysitter.hourlyRate || 0 }}/h</v-chip>
        <v-chip size="small" :color="babysitter.approved ? 'success' : 'warning'" variant="tonal">{{ babysitter.approved ? 'Approved' : 'Pending' }}</v-chip>
      </div>
      <div class="d-flex flex-wrap ga-1">
        <v-chip v-for="certification in babysitter.certifications?.slice(0, 3) || []" :key="certification" size="x-small">{{ certification }}</v-chip>
      </div>
    </v-card-text>

    <v-card-actions>
      <v-btn color="primary" variant="flat" :to="`/babysitters/${babysitter.id}`">View details</v-btn>
    </v-card-actions>
  </v-card>
</template>
