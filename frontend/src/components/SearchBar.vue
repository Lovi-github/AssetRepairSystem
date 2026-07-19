<template>
  <div class="search-bar">
    <div class="search-bar-main">
      <el-input
        :model-value="modelValue"
        :placeholder="placeholder"
        clearable
        @input="$emit('update:modelValue', $event)"
        @keyup.enter="$emit('search')"
      >
        <template #append>
          <el-button :icon="Search" @click="$emit('search')" />
        </template>
      </el-input>
      <el-button v-if="showAdvanced" text @click="showPanel = !showPanel">
        {{ showPanel ? '收起筛选' : '高级筛选' }}
      </el-button>
    </div>
    <div v-show="showPanel" class="search-bar-advanced">
      <el-row :gutter="16">
        <el-col :span="6">
          <el-select v-model="filterType" placeholder="资产类型" clearable @change="emitFilter">
            <el-option
              v-for="opt in assetTypeOptions"
              :key="opt.value"
              :label="opt.label"
              :value="opt.value"
            />
          </el-select>
        </el-col>
        <el-col :span="6">
          <el-select v-model="filterStatus" placeholder="状态" clearable @change="emitFilter">
            <el-option
              v-for="opt in statusOptions"
              :key="opt.value"
              :label="opt.label"
              :value="opt.value"
            />
          </el-select>
        </el-col>
        <el-col :span="6">
          <el-select v-model="filterDept" placeholder="部门" clearable @change="emitFilter">
            <el-option
              v-for="dept in departments"
              :key="dept"
              :label="dept"
              :value="dept"
            />
          </el-select>
        </el-col>
        <el-col :span="6">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="保修开始"
            end-placeholder="保修结束"
            style="width: 100%"
            @change="emitFilter"
          />
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { assetTypeLabel, assetStatusLabel } from '@/utils/format'

defineProps<{
  modelValue: string
  placeholder?: string
  showAdvanced?: boolean
  departments?: string[]
}>()

const emit = defineEmits<{
  'update:modelValue': [value: string]
  search: []
  'filter-change': [filters: Record<string, unknown>]
}>()

const showPanel = ref(false)
const filterType = ref('')
const filterStatus = ref('')
const filterDept = ref('')
const dateRange = ref<[Date, Date] | null>(null)

const assetTypeOptions = ['DESKTOP', 'LAPTOP', 'MONITOR', 'KEYBOARD', 'MOUSE'].map((t) => ({
  value: t,
  label: assetTypeLabel(t),
}))

const statusOptions = ['IN_STOCK', 'ASSIGNED', 'PENDING_RECLAIM', 'SCRAPPED'].map((s) => ({
  value: s,
  label: assetStatusLabel(s),
}))

function emitFilter() {
  emit('filter-change', {
    assetType: filterType.value,
    status: filterStatus.value,
    department: filterDept.value,
    dateRange: dateRange.value,
  })
}
</script>

<style scoped>
.search-bar {
  margin-bottom: 16px;
}

.search-bar-main {
  display: flex;
  gap: 8px;
  align-items: center;
}

.search-bar-main .el-input {
  max-width: 400px;
}

.search-bar-advanced {
  margin-top: 12px;
  padding: 16px;
  background-color: #f8fafc;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
}
</style>
