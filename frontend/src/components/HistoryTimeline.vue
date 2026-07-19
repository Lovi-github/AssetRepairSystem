<template>
  <div class="history-timeline">
    <el-timeline v-if="data.length > 0">
      <el-timeline-item
        v-for="item in data"
        :key="item.id"
        :timestamp="formatDateTime(item.operationTime)"
        placement="top"
      >
        <div class="timeline-item-content">
          <el-tag :type="changeTagType(item.changeType)" size="small">
            {{ changeTypeLabel(item.changeType) }}
          </el-tag>
          <p class="change-content">{{ item.changeContent }}</p>
          <span class="operator">操作人: {{ item.operator.realName }}</span>
        </div>
      </el-timeline-item>
    </el-timeline>
    <el-empty v-else description="暂无变更记录" />
  </div>
</template>

<script setup lang="ts">
import type { ChangeHistoryItem } from '@/types/history'
import { formatDateTime, changeTypeLabel } from '@/utils/format'

defineProps<{
  data: ChangeHistoryItem[]
}>()

function changeTagType(changeType: string): 'success' | 'primary' | 'info' | 'warning' | 'danger' | '' {
  const map: Record<string, 'success' | 'primary' | 'info' | 'warning' | 'danger' | ''> = {
    STOCK_IN: 'success',
    ASSIGN: 'primary',
    RETURN: 'info',
    REPLACEMENT: 'warning',
    REPAIR: 'danger',
    SCRAPPED: 'info',
    INFO_UPDATE: '',
  }
  return map[changeType] || ''
}
</script>

<style scoped>
.timeline-item-content {
  line-height: 1.8;
}

.change-content {
  margin: 4px 0;
  color: #606266;
  font-size: 14px;
}

.operator {
  font-size: 12px;
  color: #909399;
}
</style>
