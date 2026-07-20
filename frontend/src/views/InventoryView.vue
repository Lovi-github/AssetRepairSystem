<template>
  <div class="inventory-view">
    <!-- Filter Section -->
    <div class="filter-section">
      <div class="filter-row">
        <el-select
          v-model="filterComponentType"
          placeholder="部件类型"
          clearable
          style="width: 160px"
          @change="handleSearch"
        >
          <el-option
            v-for="opt in componentTypeOptions"
            :key="opt.value"
            :label="opt.label"
            :value="opt.value"
          />
        </el-select>
        <el-input
          v-model="keyword"
          placeholder="搜索品牌 / 型号 / 规格"
          clearable
          style="width: 240px"
          @keyup.enter="handleSearch"
          @clear="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-select
          v-model="filterSource"
          placeholder="来源"
          clearable
          style="width: 140px"
          @change="handleSearch"
        >
          <el-option
            v-for="opt in sourceOptions"
            :key="opt.value"
            :label="opt.label"
            :value="opt.value"
          />
        </el-select>
      </div>
    </div>

    <!-- Toolbar -->
    <div class="toolbar">
      <div class="toolbar-left">
        <el-button type="primary" @click="openCreateDialog">
          <el-icon><Plus /></el-icon>
          新购入入库
        </el-button>
      </div>
      <div class="toolbar-right">
        <el-button :icon="Refresh" @click="refresh" :loading="loading">刷新</el-button>
      </div>
    </div>

    <!-- Table -->
    <el-table
      :data="list"
      v-loading="loading"
      stripe
      highlight-current-row
      @row-click="handleRowClick"
    >
      <el-table-column label="部件类型" width="120">
        <template #default="{ row }">
          {{ componentTypeLabel(row.componentType) }}
        </template>
      </el-table-column>
      <el-table-column prop="brand" label="品牌" width="130" />
      <el-table-column prop="model" label="型号" width="130" />
      <el-table-column prop="spec" label="规格" min-width="160" show-overflow-tooltip />
      <el-table-column prop="quantity" label="数量" width="80" align="center">
        <template #default="{ row }">
          <el-tag :type="row.quantity > 0 ? 'success' : 'danger'" size="small">
            {{ row.quantity }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="来源" width="110">
        <template #default="{ row }">
          <el-tag :type="row.source === 'PURCHASED' ? '' : 'warning'" size="small">
            {{ inventorySourceLabel(row.source) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="来源资产" width="140">
        <template #default="{ row }">
          {{ row.sourceAsset?.assetCode || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="登记人" width="100">
        <template #default="{ row }">
          {{ row.registeredBy?.realName || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="入库时间" width="170">
        <template #default="{ row }">
          {{ formatDateTime(row.createdAt) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="100" fixed="right">
        <template #default="{ row }">
          <el-button text size="small" type="primary" @click.stop="openEditDialog(row)">
            编辑
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- Empty -->
    <el-empty v-if="!loading && list.length === 0" description="暂无库存数据" />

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

    <!-- Create Dialog -->
    <el-dialog v-model="showCreateDialog" title="新购入入库" width="560px" @close="resetCreateForm">
      <el-form
        ref="createFormRef"
        :model="createForm"
        :rules="createRules"
        label-width="100px"
      >
        <el-form-item label="部件类型" prop="componentType">
          <el-select v-model="createForm.componentType" placeholder="请选择" style="width: 100%">
            <el-option
              v-for="opt in componentTypeOptions"
              :key="opt.value"
              :label="opt.label"
              :value="opt.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="品牌" prop="brand">
          <el-input v-model="createForm.brand" placeholder="请输入品牌" maxlength="100" />
        </el-form-item>
        <el-form-item label="型号" prop="model">
          <el-input v-model="createForm.model" placeholder="请输入型号" maxlength="100" />
        </el-form-item>
        <el-form-item label="规格" prop="spec">
          <el-input v-model="createForm.spec" placeholder="请输入规格" maxlength="200" />
        </el-form-item>
        <el-form-item label="数量" prop="quantity">
          <el-input-number
            v-model="createForm.quantity"
            :min="1"
            :max="999999"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="来源" prop="source">
          <el-select v-model="createForm.source" style="width: 100%">
            <el-option
              v-for="opt in sourceOptions"
              :key="opt.value"
              :label="opt.label"
              :value="opt.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input
            v-model="createForm.remark"
            type="textarea"
            :rows="3"
            placeholder="选填"
            maxlength="500"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="handleCreate" :loading="submitting">确认入库</el-button>
      </template>
    </el-dialog>

    <!-- Edit Dialog -->
    <el-dialog v-model="showEditDialog" title="编辑库存" width="480px">
      <el-form
        ref="editFormRef"
        :model="editForm"
        :rules="editRules"
        label-width="100px"
      >
        <el-form-item label="数量" prop="quantity">
          <el-input-number
            v-model="editForm.quantity"
            :min="1"
            :max="999999"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="规格" prop="spec">
          <el-input v-model="editForm.spec" placeholder="请输入规格" maxlength="200" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input
            v-model="editForm.remark"
            type="textarea"
            :rows="3"
            placeholder="选填"
            maxlength="500"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEditDialog = false">取消</el-button>
        <el-button type="primary" @click="handleEdit" :loading="editing">保存</el-button>
      </template>
    </el-dialog>

    <!-- Transaction Dialog -->
    <el-dialog
      v-model="showTransactionDialog"
      :title="transactionTitle"
      width="680px"
    >
      <div v-loading="transactionLoading">
        <el-timeline v-if="transactions.length > 0">
          <el-timeline-item
            v-for="(t, i) in transactions"
            :key="i"
            :timestamp="formatDateTime(t.operationTime || t.createdAt)"
            placement="top"
          >
            <div class="transaction-item">
              <div class="transaction-header">
                <el-tag size="small" :type="getTransactionTagType(t)">
                  {{ t.changeTypeLabel || changeTypeLabel(t.changeType) }}
                </el-tag>
                <span class="transaction-operator">
                  {{ t.operator?.realName || t.operatorName || '-' }}
                </span>
              </div>
              <div class="transaction-content">
                {{ t.changeContent || t.description || t.remark || '-' }}
              </div>
            </div>
          </el-timeline-item>
        </el-timeline>
        <el-empty v-else description="暂无库存动态" />
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { Plus, Refresh, Search } from '@element-plus/icons-vue'
import { getInventoryList, createInventoryItem, updateInventoryItem, getInventoryTransactions } from '@/api/inventory'
import type { InventoryItem, InventoryCreateForm, InventoryUpdateForm } from '@/types/inventory'
import { componentTypeLabel, inventorySourceLabel, formatDateTime, changeTypeLabel } from '@/utils/format'

// ---- Filter State ----
const keyword = ref('')
const filterComponentType = ref('')
const filterSource = ref('')

// ---- Pagination ----
const page = ref(1)
const size = ref(10)
const total = ref(0)

// ---- Data ----
const loading = ref(false)
const list = ref<InventoryItem[]>([])

// ---- Options ----
const componentTypeOptions = [
  { value: 'KEYBOARD', label: '键盘' },
  { value: 'MOUSE', label: '鼠标' },
  { value: 'MEMORY', label: '内存' },
  { value: 'DISK', label: '硬盘' },
  { value: 'MOTHERBOARD', label: '主板' },
  { value: 'CPU', label: 'CPU' },
  { value: 'GPU', label: '显卡' },
  { value: 'OTHER', label: '其他' },
]

const sourceOptions = [
  { value: 'PURCHASED', label: '采购入库' },
  { value: 'RECYCLED', label: '回收入库' },
]

// ---- Create Dialog ----
const showCreateDialog = ref(false)
const submitting = ref(false)
const createFormRef = ref<FormInstance>()
const createForm = ref<InventoryCreateForm>({
  componentType: 'KEYBOARD',
  brand: '',
  model: '',
  spec: '',
  quantity: 1,
  source: 'PURCHASED',
  remark: '',
})

const createRules: FormRules = {
  componentType: [{ required: true, message: '请选择部件类型', trigger: 'change' }],
  brand: [{ required: true, message: '请输入品牌', trigger: 'blur' }],
  model: [{ required: true, message: '请输入型号', trigger: 'blur' }],
  spec: [{ required: true, message: '请输入规格', trigger: 'blur' }],
  quantity: [{ required: true, message: '请输入数量', trigger: 'blur' }],
  source: [{ required: true, message: '请选择来源', trigger: 'change' }],
}

function resetCreateForm() {
  createForm.value = {
    componentType: 'KEYBOARD',
    brand: '',
    model: '',
    spec: '',
    quantity: 1,
    source: 'PURCHASED',
    remark: '',
  }
  createFormRef.value?.clearValidate()
}

function openCreateDialog() {
  resetCreateForm()
  showCreateDialog.value = true
}

async function handleCreate() {
  const valid = await createFormRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    await createInventoryItem(createForm.value)
    ElMessage.success('入库成功')
    showCreateDialog.value = false
    fetchData()
  } catch {
    // Error handled by axios interceptor
  } finally {
    submitting.value = false
  }
}

// ---- Edit Dialog ----
const showEditDialog = ref(false)
const editing = ref(false)
const editFormRef = ref<FormInstance>()
const editingItem = ref<InventoryItem | null>(null)
const editForm = ref<InventoryUpdateForm>({
  quantity: 1,
  spec: '',
  remark: '',
})

const editRules: FormRules = {
  quantity: [{ required: true, message: '请输入数量', trigger: 'blur' }],
}

function openEditDialog(row: InventoryItem) {
  editingItem.value = row
  editForm.value = {
    quantity: row.quantity,
    spec: row.spec,
    remark: row.remark,
  }
  editFormRef.value?.clearValidate()
  showEditDialog.value = true
}

async function handleEdit() {
  if (!editingItem.value) return
  const valid = await editFormRef.value?.validate().catch(() => false)
  if (!valid) return
  editing.value = true
  try {
    await updateInventoryItem(editingItem.value.id, editForm.value)
    ElMessage.success('更新成功')
    showEditDialog.value = false
    editingItem.value = null
    fetchData()
  } catch {
    // Error handled by axios interceptor
  } finally {
    editing.value = false
  }
}

// ---- Transaction Dialog ----
const showTransactionDialog = ref(false)
const transactionLoading = ref(false)
const transactions = ref<any[]>([])
const selectedItem = ref<InventoryItem | null>(null)

const transactionTitle = computed(() => {
  if (!selectedItem.value) return '库存动态'
  return `库存动态 — ${componentTypeLabel(selectedItem.value.componentType)} ${selectedItem.value.brand} ${selectedItem.value.model}`
})

function getTransactionTagType(t: any): string {
  const type = t.changeType || ''
  if (type === 'STOCK_IN') return 'success'
  if (type === 'ASSIGN' || type === 'RETURN') return 'primary'
  if (type === 'REPLACEMENT') return 'warning'
  if (type === 'REPAIR' || type === 'SCRAPPED') return 'danger'
  return 'info'
}

async function handleRowClick(row: InventoryItem) {
  selectedItem.value = row
  showTransactionDialog.value = true
  transactionLoading.value = true
  transactions.value = []
  try {
    const res = await getInventoryTransactions(row.id)
    const data = res.data
    transactions.value = Array.isArray(data) ? data : (data?.content || [])
  } catch {
    transactions.value = []
  } finally {
    transactionLoading.value = false
  }
}

// ---- Fetch Data ----
async function fetchData() {
  loading.value = true
  try {
    const params: {
      page: number
      size: number
      keyword?: string
      componentType?: string
      source?: string
    } = {
      page: page.value - 1,
      size: size.value,
    }
    if (keyword.value) params.keyword = keyword.value
    if (filterComponentType.value) params.componentType = filterComponentType.value
    if (filterSource.value) params.source = filterSource.value

    const res = await getInventoryList(params)
    const pageData = res.data as {
      content: InventoryItem[]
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

function refresh() {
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

// ---- Init ----
onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.inventory-view {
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

.transaction-item {
  padding: 4px 0;
}

.transaction-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
}

.transaction-operator {
  font-size: 12px;
  color: #909399;
}

.transaction-content {
  font-size: 13px;
  color: #606266;
  line-height: 1.5;
}
</style>
