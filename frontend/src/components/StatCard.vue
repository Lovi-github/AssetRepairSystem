<template>
  <el-card shadow="hover" class="stat-card">
    <div class="stat-card-inner">
      <div class="icon-wrap" :style="{ backgroundColor: color + '1a' }">
        <el-icon :size="24" :color="color">
          <component :is="icon" />
        </el-icon>
      </div>
      <div class="info-wrap">
        <div class="value" :style="{ color }">
          <el-skeleton v-if="loading" :rows="1" animated class="skeleton-value" />
          <template v-else>{{ displayValue }}</template>
        </div>
        <div class="label">{{ title }}</div>
      </div>
    </div>
  </el-card>
</template>

<script setup lang="ts">
import { computed, type Component } from 'vue'

const props = withDefaults(defineProps<{
  title: string
  value: number | string
  icon: Component
  color?: string
  loading?: boolean
}>(), {
  color: '#409EFF',
  loading: false,
})

const displayValue = computed(() => {
  const num = Number(props.value)
  if (isNaN(num)) return String(props.value)
  if (num > 9999) {
    return (num / 1000).toFixed(1) + 'k'
  }
  return String(num)
})
</script>

<style scoped>
.stat-card {
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}
.stat-card:hover {
  transform: translateY(-2px);
}
.stat-card :deep(.el-card__body) {
  padding: 20px;
}
.stat-card-inner {
  display: flex;
  align-items: center;
  gap: 16px;
}
.icon-wrap {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.info-wrap {
  flex: 1;
  min-width: 0;
}
.value {
  font-size: 28px;
  font-weight: 700;
  line-height: 1.2;
}
.label {
  font-size: 13px;
  color: #909399;
  margin-top: 4px;
}
.skeleton-value {
  width: 60px;
  height: 28px;
}
</style>
