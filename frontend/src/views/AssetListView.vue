<template>
  <div class="asset-list-view">
    <!-- Search & Filter -->
    <div class="filter-section">
      <div class="filter-row">
        <SearchBar
          v-model="keyword"
          placeholder="搜索资产编号 / 品牌 / 型号"
          :show-advanced="false"
          @search="handleSearch"
        />
        <el-checkbox
          v-model="warrantyExpiring"
          :disabled="loading"
          @change="handleSearch"
        >
          保修即将到期
        </el-checkbox>
        <el-button text @click="showAdvanced = !showAdvanced">
          {{ showAdvanced ? '收起筛选' : '高级筛选' }}
          <el-icon>
            <ArrowUp v-if="showAdvanced" />
            <ArrowDown v-else />
          </el-icon>
        </el-button>
      </div>

      <div v-show="showAdvanced" class="advanced-filters">
        <el-select
          v-model="filterType"
          placeholder="资产类型"
          clearable
          style="width: 160px"
          @change="handleSearch"
        >
          <el-option
            v-for="opt in assetTypeOptions"
            :key="opt.value"
            :label="opt.label"
            :value="opt.value"
          />
        </el-select>
        <el-select
          v-model="filterStatus"
          placeholder="状态"
          clearable
          style="width: 140px"
          @change="handleSearch"
        >
          <el-option
            v-for="opt in statusOptions"
            :key="opt.value"
            :label="opt.label"
            :value="opt.value"
          />
        </el-select>
        <el-input
          v-model="filterDept"
          placeholder="部门"
          clearable
          style="width: 200px"
          @change="handleSearch"
        />
      </div>

      <!-- Active filter tags -->
      <div v-if="activeFilters.length > 0" class="filter-tags">
        <el-tag
          v-for="tag in activeFilters"
          :key="tag.key"
          closable
          size="small"
          :type="tag.type"
          @close="removeFilter(tag.key)"
        >
          {{ tag.label }}: {{ tag.text }}
        </el-tag>
        <el-link type="primary" :underline="false" @click="clearAllFilters">
          清除全部
        </el-link>
      </div>
    </div>

    <!-- Toolbar -->
    <div class="toolbar">
      <div class="toolbar-left">
        <el-button v-if="userStore.isITAdmin" type="primary" @click="goCreate">
          <el-icon><Plus /></el-icon>
          新增资产
        </el-button>
      </div>
      <div class="toolbar-right">
        <el-button :icon="Refresh" @click="refresh" :loading="loading">刷新</el-button>
      </div>
    </div>

    <!-- Table -->
    <AssetTable
      :data="list"
      :loading="loading"
      :show-actions="true"
      @view="goDetail"
      @edit="goEdit"
      @delete="handleDelete"
    />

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
import { ref, computed, watch, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus, Refresh, ArrowUp, ArrowDown } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getAssetList, deleteAsset } from '@/api/asset'
import type { AssetListItem } from '@/types/asset'
import { assetTypeLabel, assetStatusLabel } from '@/utils/format'
import SearchBar from '@/components/SearchBar.vue'
import AssetTable from '@/components/AssetTable.vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

// ---- Filters ----
const keyword = ref('')
const filterType = ref('')
const filterStatus = ref('')
const filterDept = ref('')
const warrantyExpiring = ref(false)
const showAdvanced = ref(false)

// ---- Pagination ----
const page = ref(1)
const size = ref(10)

// ---- Data ----
const loading = ref(false)
const list = ref<AssetListItem[]>([])
const total = ref(0)

// ---- Computed ----
const assetTypeOptions = ['DESKTOP', 'LAPTOP', 'MONITOR', 'KEYBOARD', 'MOUSE'].map((t) => ({
  value: t,
  label: assetTypeLabel(t),
}))

const statusOptions = ['IN_STOCK', 'ASSIGNED', 'PENDING_RECLAIM', 'SCRAPPED'].map((s) => ({
  value: s,
  label: assetStatusLabel(s),
}))

interface FilterTag {
  key: string
  label: string
  text: string
  type: 'primary' | 'warning' | 'success' | 'info' | 'danger' | ''
}

const activeFilters = computed<FilterTag[]>(() => {
  const tags: FilterTag[] = []
  if (keyword.value) {
    tags.push({ key: 'keyword', label: '关键词', text: keyword.value, type: '' })
  }
  if (filterType.value) {
    tags.push({ key: 'assetType', label: '类型', text: assetTypeLabel(filterType.value), type: 'primary' })
  }
  if (filterStatus.value) {
    tags.push({ key: 'status', label: '状态', text: assetStatusLabel(filterStatus.value), type: 'warning' })
  }
  if (filterDept.value) {
    tags.push({ key: 'department', label: '部门', text: filterDept.value, type: 'info' })
  }
  if (warrantyExpiring.value) {
    tags.push({ key: 'warranty', label: '保修', text: '即将到期', type: 'danger' })
  }
  return tags
})

// ---- Methods ----
function initFromUrl() {
  const q = route.query
  if (q.keyword) keyword.value = q.keyword as string
  if (q.page) page.value = Number(q.page)
  if (q.size) size.value = Number(q.size)
}

function syncUrl() {
  const query: Record<string, string | number> = {}
  if (keyword.value) query.keyword = keyword.value
  if (page.value > 1) query.page = page.value
  if (size.value !== 10) query.size = size.value
  router.replace({ query: Object.keys(query).length ? query : undefined })
}

async function fetchData() {
  loading.value = true
  try {
    const params: {
      page: number
      size: number
      keyword?: string
      assetType?: string
      status?: string
      department?: string
      warrantyExpiring?: boolean
    } = {
      page: page.value - 1,
      size: size.value,
    }
    if (keyword.value) params.keyword = keyword.value
    if (filterType.value) params.assetType = filterType.value
    if (filterStatus.value) params.status = filterStatus.value
    if (filterDept.value) params.department = filterDept.value
    if (warrantyExpiring.value) params.warrantyExpiring = true

    const res = await getAssetList(params)
    const pageData = res.data as {
      content: AssetListItem[]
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
  syncUrl()
  fetchData()
}

function refresh() {
  fetchData()
}

function onPageChange(p: number) {
  page.value = p
  syncUrl()
  fetchData()
}

function onSizeChange(s: number) {
  size.value = s
  page.value = 1
  syncUrl()
  fetchData()
}

function removeFilter(key: string) {
  switch (key) {
    case 'keyword':
      keyword.value = ''
      break
    case 'assetType':
      filterType.value = ''
      break
    case 'status':
      filterStatus.value = ''
      break
    case 'department':
      filterDept.value = ''
      break
    case 'warranty':
      warrantyExpiring.value = false
      break
  }
  handleSearch()
}

function clearAllFilters() {
  keyword.value = ''
  filterType.value = ''
  filterStatus.value = ''
  filterDept.value = ''
  warrantyExpiring.value = false
  handleSearch()
}

function goDetail(row: AssetListItem) {
  router.push(`/assets/${row.id}`)
}

function goEdit(row: AssetListItem) {
  router.push(`/assets/${row.id}/edit`)
}

function goCreate() {
  router.push('/assets/new')
}

async function handleDelete(row: AssetListItem) {
  try {
    await deleteAsset(row.id)
    ElMessage.success('资产已删除')
    fetchData()
  } catch {
    // Error handled by axios interceptor
  }
}

// ---- Watch URL query changes from browser nav ----
watch(
  () => route.query,
  () => {
    initFromUrl()
    fetchData()
  },
)

// ---- Init ----
onMounted(() => {
  initFromUrl()
  fetchData()
})
</script>

<style scoped>
.asset-list-view {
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

.advanced-filters {
  margin-top: 12px;
  padding: 16px;
  background-color: #f8fafc;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.filter-tags {
  margin-top: 8px;
  display: flex;
  align-items: center;
  gap: 6px;
  flex-wrap: wrap;
}

.filter-tags .el-tag {
  margin-right: 0;
}

.filter-tags .el-link {
  margin-left: 4px;
  font-size: 12px;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.toolbar-left,
.toolbar-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
