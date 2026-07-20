<template>
  <div v-loading="loading" class="repair-list-view">
    <!-- Filter -->
    <div class="filter-section">
      <div class="filter-row">
        <el-input
          v-model="filterAssetCode"
          placeholder="资产编号"
          clearable
          style="width: 180px"
          @change="handleSearch"
        />
        <el-input
          v-model="filterRepairPerson"
          placeholder="维修人"
          clearable
          style="width: 160px"
          @change="handleSearch"
        />
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="维修日期起"
          end-placeholder="维修日期止"
          value-format="YYYY-MM-DD"
          style="width: 280px"
          @change="handleSearch"
        />
        <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
        <el-button :icon="Refresh" @click="resetFilters">重置</el-button>
      </div>
    </div>

    <!-- Toolbar -->
    <div class="toolbar">
      <el-button type="primary" @click="goCreate">
        <el-icon><Plus /></el-icon>
        新增维修
      </el-button>
    </div>

    <!-- Table -->
    <el-empty v-if="!loading && list.length === 0" description="暂无维修记录" />
    <el-table
      v-else
      :data="list"
      stripe
      highlight-current-row
      style="width: 100%"
      @row-click="goDetail"
    >
      <el-table-column prop="asset.assetCode" label="资产编号" min-width="140" />
      <el-table-column prop="faultDescription" label="故障描述" min-width="200" show-overflow-tooltip />
      <el-table-column prop="repairContent" label="维修内容" min-width="200" show-overflow-tooltip />
      <el-table-column prop="replacedParts" label="更换部件" min-width="140" show-overflow-tooltip />
      <el-table-column prop="repairPerson" label="维修人" width="120" />
      <el-table-column label="维修日期" width="120">
        <template #default="{ row }">
          {{ formatDate(row.repairDate) }}
        </template>
      </el-table-column>
      <el-table-column prop="repairResult" label="维修结果" width="120" />
    </el-table>

    <!-- Pagination -->
    <div v-if="total > 0" class="pagination-wrapper">
      <el-pagination
        v-model:current-page="page"
        v-model:page-size="size"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        background
        @current-change="onPageChange"
        @size-change="onSizeChange"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import { getRepairList } from '@/api/repair'
import type { RepairItem } from '@/types/repair'
import { formatDate } from '@/utils/format'

const router = useRouter()

const loading = ref(false)
const list = ref<RepairItem[]>([])
const total = ref(0)
const page = ref(1)
const size = ref(10)

const filterAssetCode = ref('')
const filterRepairPerson = ref('')
const dateRange = ref<[string, string] | null>(null)

async function fetchData() {
  loading.value = true
  try {
    const params: Record<string, unknown> = {
      page: page.value - 1,
      size: size.value,
    }
    if (filterAssetCode.value) params.assetCode = filterAssetCode.value
    if (filterRepairPerson.value) params.repairPerson = filterRepairPerson.value
    if (dateRange.value) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }

    const res = await getRepairList(params as any)
    const pageData = res.data as {
      content: RepairItem[]
      totalElements: number
    }
    list.value = pageData.content || []
    total.value = pageData.totalElements || 0
  } catch {
    list.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  page.value = 1
  fetchData()
}

function resetFilters() {
  filterAssetCode.value = ''
  filterRepairPerson.value = ''
  dateRange.value = null
  page.value = 1
  fetchData()
}

function onPageChange(p: number) {
  page.value = p
  fetchData()
}

function onSizeChange(s: number) {
  size.value = s
  page.value = 1
  fetchData()
}

function goCreate() {
  router.push('/repairs/new')
}

function goDetail(row: RepairItem) {
  router.push(`/assets/${row.asset.id}`)
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.repair-list-view {
  padding: 0;
}

.filter-section {
  margin-bottom: 16px;
}

.filter-row {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
