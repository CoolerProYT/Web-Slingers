<script setup lang="ts">
import { computed } from 'vue'
import { data, seconds } from '../webslinger'

const props = defineProps<{ name: keyof typeof data.stats; ticks?: boolean }>()

const value = computed(() => {
  const raw = data.stats[props.name]
  return props.ticks ? seconds(raw) : `${raw}`
})
</script>

<template>
  <span>{{ value }}</span>
</template>
