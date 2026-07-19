<template>
  <el-tag :type="tagType" size="small">
    {{ label }}
  </el-tag>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { assetStatusLabel, applicationStatusLabel } from '@/utils/format'

const props = defineProps<{
  status: string
  type?: 'asset' | 'application'
}>()

const tagType = computed<'success' | 'warning' | 'info' | 'primary' | 'danger' | ''>(() => {
  if (props.type === 'application') {
    const map: Record<string, 'success' | 'warning' | 'info' | 'primary' | 'danger' | ''> = {
      PENDING: 'warning',
      EXECUTING: '',
      COMPLETED: 'success',
      REJECTED: 'danger',
    }
    return map[props.status] || ''
  }
  const map: Record<string, 'success' | 'warning' | 'info' | 'primary' | 'danger' | ''> = {
    IN_STOCK: 'success',
    ASSIGNED: '',
    PENDING_RECLAIM: 'warning',
    SCRAPPED: 'info',
  }
  return map[props.status] || ''
})

const label = computed(() => {
  if (props.type === 'application') {
    return applicationStatusLabel(props.status)
  }
  return assetStatusLabel(props.status)
})
</script>
