<template>
  <el-table
    :data="data"
    v-loading="loading"
    border
    stripe
    style="width: 100%"
  >
    <el-table-column prop="assetCode" label="资产编号" min-width="140" />
    <el-table-column label="资产类型" min-width="100">
      <template #default="{ row }">
        {{ assetTypeLabel(row.assetType) }}
      </template>
    </el-table-column>
    <el-table-column prop="brand" label="品牌" min-width="120" />
    <el-table-column prop="model" label="型号" min-width="120" />
    <el-table-column label="领用人" min-width="100">
      <template #default="{ row }">
        {{ row.currentUserName || '-' }}
      </template>
    </el-table-column>
    <el-table-column prop="department" label="部门" min-width="120" />
    <el-table-column label="状态" min-width="100">
      <template #default="{ row }">
        <el-tag :type="statusTagType(row.status)">
          {{ assetStatusLabel(row.status) }}
        </el-tag>
      </template>
    </el-table-column>
    <el-table-column label="领用日期" min-width="110">
      <template #default="{ row }">
        {{ formatDate(row.assignDate) }}
      </template>
    </el-table-column>
    <el-table-column label="保修截止" min-width="110">
      <template #default="{ row }">
        {{ formatDate(row.warrantyEndDate) }}
      </template>
    </el-table-column>
    <el-table-column v-if="showActions" label="操作" min-width="200" fixed="right">
      <template #default="{ row }">
        <el-button text type="primary" size="small" @click="$emit('view', row)">详情</el-button>
        <el-button v-if="userStore.isITAdmin" text type="primary" size="small" @click="$emit('edit', row)">编辑</el-button>
        <el-popconfirm
          v-if="userStore.isITAdmin"
          title="确定删除该资产?"
          confirm-button-text="确定"
          cancel-button-text="取消"
          @confirm="$emit('delete', row)"
        >
          <template #reference>
            <el-button text type="danger" size="small">删除</el-button>
          </template>
        </el-popconfirm>
      </template>
    </el-table-column>
    <template #empty>
      <el-empty description="暂无资产数据" />
    </template>
  </el-table>
</template>

<script setup lang="ts">
import type { AssetListItem } from '@/types/asset'
import { assetTypeLabel, assetStatusLabel, formatDate } from '@/utils/format'
import { useUserStore } from '@/stores/user'

defineProps<{
  data: AssetListItem[]
  loading?: boolean
  showActions?: boolean
}>()

defineEmits<{
  view: [row: AssetListItem]
  edit: [row: AssetListItem]
  delete: [row: AssetListItem]
}>()

const userStore = useUserStore()

function statusTagType(status: string): 'success' | 'primary' | 'warning' | 'info' | '' {
  const map: Record<string, 'success' | 'primary' | 'warning' | 'info' | ''> = {
    IN_STOCK: 'success',
    ASSIGNED: 'primary',
    PENDING_RECLAIM: 'warning',
    SCRAPPED: 'info',
  }
  return map[status] || ''
}
</script>
