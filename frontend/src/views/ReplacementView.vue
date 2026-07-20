<template>
  <div v-loading="pageLoading" class="replacement-view">
    <!-- Asset selection + Replacement form -->
    <el-card class="replacement-card">
      <template #header>
        <span class="card-title">部件替换</span>
      </template>

      <!-- Asset selector -->
      <div class="asset-selector">
        <label class="section-label">选择目标资产</label>
        <el-select
          v-model="selectedAsset"
          :remote-method="searchAsset"
          remote
          filterable
          clearable
          placeholder="输入资产编号或名称搜索"
          style="width: 100%"
          value-key="id"
          @change="onAssetChange"
        >
          <el-option
            v-for="item in assetOptions"
            :key="item.id"
            :label="`${item.assetCode} - ${assetTypeLabel(item.assetType)}`"
            :value="item"
          >
            <span>{{ item.assetCode }}</span>
            <span style="float: right; color: #909399; font-size: 12px">{{ assetTypeLabel(item.assetType) }}</span>
          </el-option>
        </el-select>
      </div>

      <!-- Asset spec summary -->
      <el-card v-if="selectedAsset" shadow="never" class="spec-summary">
        <template #header>
          <span class="summary-title">当前规格摘要</span>
        </template>
        <div class="spec-grid">
          <template v-if="hasSpec">
            <div v-if="specCpu" class="spec-item">
              <span class="spec-label">CPU：</span><span>{{ specCpu }}</span>
            </div>
            <div v-if="specMemory" class="spec-item">
              <span class="spec-label">内存：</span><span>{{ specMemory }}</span>
            </div>
            <div v-if="specDisk" class="spec-item">
              <span class="spec-label">硬盘：</span><span>{{ specDisk }}</span>
            </div>
            <div v-if="specMotherboard" class="spec-item">
              <span class="spec-label">主板：</span><span>{{ specMotherboard }}</span>
            </div>
            <div v-if="specGpu" class="spec-item">
              <span class="spec-label">显卡：</span><span>{{ specGpu }}</span>
            </div>
          </template>
          <el-empty v-else description="无规格信息" :image-size="60" />
        </div>
      </el-card>

      <!-- Replacement form -->
      <el-form
        v-if="selectedAsset"
        ref="formRef"
        :model="form"
        :rules="formRules"
        label-width="120px"
        label-position="right"
        class="replacement-form"
      >
        <el-divider content-position="left">替换信息</el-divider>

        <el-form-item label="替换部件" prop="componentType">
          <el-select v-model="form.componentType" placeholder="请选择替换的部件类型" style="width: 100%">
            <el-option
              v-for="opt in componentTypeOptions"
              :key="opt.value"
              :label="opt.label"
              :value="opt.value"
            />
          </el-select>
        </el-form-item>

        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="旧部件描述" prop="oldComponent">
              <el-input
                v-model="form.oldComponent"
                type="textarea"
                :rows="3"
                placeholder="描述被替换的旧部件情况"
                maxlength="500"
                show-word-limit
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="新部件描述" prop="newComponent">
              <el-input
                v-model="form.newComponent"
                type="textarea"
                :rows="3"
                placeholder="描述新部件信息"
                maxlength="500"
                show-word-limit
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="旧件处理" prop="disposal">
          <el-radio-group v-model="form.disposal">
            <el-radio value="SCRAPPED">报废处理</el-radio>
            <el-radio value="RECYCLED">回收入库</el-radio>
          </el-radio-group>
        </el-form-item>

        <!-- Recycled inventory fields -->
        <template v-if="form.disposal === 'RECYCLED'">
          <el-divider content-position="left">回收入库信息</el-divider>
          <el-row :gutter="24">
            <el-col :span="8">
              <el-form-item label="部件类型" prop="inventoryComponentType">
                <el-select v-model="form.inventoryComponentType" placeholder="请选择" style="width: 100%">
                  <el-option
                    v-for="opt in inventoryComponentTypeOptions"
                    :key="opt.value"
                    :label="opt.label"
                    :value="opt.value"
                  />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="品牌" prop="inventoryBrand">
                <el-input v-model="form.inventoryBrand" placeholder="品牌" maxlength="100" />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="型号" prop="inventoryModel">
                <el-input v-model="form.inventoryModel" placeholder="型号" maxlength="100" />
              </el-form-item>
            </el-col>
          </el-row>
        </template>

        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="备注信息" maxlength="500" show-word-limit />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="handleSubmit">提交替换</el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- Replacement history -->
    <el-card v-if="selectedAsset" class="history-card">
      <template #header>
        <span class="card-title">替换历史</span>
      </template>
      <div v-loading="historyLoading">
        <el-table
          v-if="historyData.length > 0"
          :data="historyData"
          border
          stripe
          style="width: 100%"
        >
          <el-table-column label="操作时间" width="170">
            <template #default="{ row }">{{ formatDateTime(row.operationTime || row.createdAt) }}</template>
          </el-table-column>
          <el-table-column prop="oldComponent" label="旧部件" min-width="140" />
          <el-table-column prop="newComponent" label="新部件" min-width="140" />
          <el-table-column label="旧件处理" width="100">
            <template #default="{ row }">{{ disposalLabel(row.disposal) }}</template>
          </el-table-column>
          <el-table-column label="操作人" width="120">
            <template #default="{ row }">{{ row.operator?.realName || '-' }}</template>
          </el-table-column>
          <el-table-column label="备注" min-width="120">
            <template #default="{ row }">{{ row.remark || '-' }}</template>
          </el-table-column>
        </el-table>
        <el-empty v-else description="暂无替换历史" />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { getAssetList } from '@/api/asset'
import { createReplacement, getReplacementHistory } from '@/api/replacement'
import type { AssetListItem } from '@/types/asset'
import type { ReplacementItem, ReplacementCreateForm } from '@/types/replacement'
import type { FormInstance, FormRules } from 'element-plus'
import { assetTypeLabel, formatDateTime } from '@/utils/format'

const pageLoading = ref(false)
const formRef = ref<FormInstance>()

// Asset search
const assetOptions = ref<AssetListItem[]>([])
const selectedAsset = ref<AssetListItem | null>(null)

const assetData = computed(() => selectedAsset.value as Record<string, any> | null)
const specCpu = computed(() => assetData.value?.specCpu ?? '')
const specMemory = computed(() => assetData.value?.specMemory ?? '')
const specDisk = computed(() => assetData.value?.specDisk ?? '')
const specMotherboard = computed(() => assetData.value?.specMotherboard ?? '')
const specGpu = computed(() => assetData.value?.specGpu ?? '')
const hasSpec = computed(() => !!(specCpu.value || specMemory.value || specDisk.value || specMotherboard.value || specGpu.value))

async function searchAsset(query: string) {
  if (!query || query.trim() === '') {
    assetOptions.value = []
    return
  }
  try {
    const res = await getAssetList({ page: 0, size: 20, keyword: query.trim() })
    const data = res.data as any
    assetOptions.value = data.content || data || []
  } catch {
    assetOptions.value = []
  }
}

function onAssetChange(val: AssetListItem | null) {
  if (!val) {
    selectedAsset.value = null
    historyData.value = []
    resetForm()
    return
  }
  selectedAsset.value = val
  fetchHistory(val.id)
}

// Component type options (ComponentType enum)
const componentTypeOptions: { value: string; label: string }[] = [
  { value: 'KEYBOARD', label: '键盘' },
  { value: 'MOUSE', label: '鼠标' },
  { value: 'MEMORY', label: '内存' },
  { value: 'DISK', label: '硬盘' },
  { value: 'MOTHERBOARD', label: '主板' },
  { value: 'CPU', label: 'CPU' },
  { value: 'GPU', label: '显卡' },
  { value: 'OTHER', label: '其他' },
]

const inventoryComponentTypeOptions = componentTypeOptions.filter((o) => o.value !== 'OTHER')

// Form state
interface ReplacementForm {
  componentType: string
  oldComponent: string
  newComponent: string
  disposal: 'SCRAPPED' | 'RECYCLED'
  inventoryComponentType: string
  inventoryBrand: string
  inventoryModel: string
  remark: string
}

const initialForm: ReplacementForm = {
  componentType: '',
  oldComponent: '',
  newComponent: '',
  disposal: 'SCRAPPED',
  inventoryComponentType: '',
  inventoryBrand: '',
  inventoryModel: '',
  remark: '',
}

const form = reactive<ReplacementForm>({ ...initialForm })

const formRules: FormRules = {
  oldComponent: [{ required: true, message: '请输入旧部件描述', trigger: 'blur' }],
  newComponent: [{ required: true, message: '请输入新部件描述', trigger: 'blur' }],
  inventoryComponentType: [
    {
      validator: (_rule: any, value: string, callback: Function) => {
        if (form.disposal === 'RECYCLED' && !value) {
          callback(new Error('请选择回收部件类型'))
        } else {
          callback()
        }
      },
      trigger: 'change',
    },
  ],
  inventoryBrand: [
    {
      validator: (_rule: any, value: string, callback: Function) => {
        if (form.disposal === 'RECYCLED' && !value) {
          callback(new Error('请输入品牌'))
        } else {
          callback()
        }
      },
      trigger: 'blur',
    },
  ],
  inventoryModel: [
    {
      validator: (_rule: any, value: string, callback: Function) => {
        if (form.disposal === 'RECYCLED' && !value) {
          callback(new Error('请输入型号'))
        } else {
          callback()
        }
      },
      trigger: 'blur',
    },
  ],
}

const submitting = ref(false)

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid || !selectedAsset.value) return

  submitting.value = true
  try {
    const payload: Record<string, any> = {
      assetId: selectedAsset.value.id,
      oldComponent: form.oldComponent,
      newComponent: form.newComponent,
      disposal: form.disposal,
      componentType: form.componentType,
      remark: form.remark || undefined,
    }
    if (form.disposal === 'RECYCLED') {
      payload.inventoryComponentType = form.inventoryComponentType
      payload.inventoryBrand = form.inventoryBrand
      payload.inventoryModel = form.inventoryModel
    }
    await createReplacement(payload as ReplacementCreateForm)
    ElMessage.success('部件替换记录已提交，不可修改')
    await fetchHistory(selectedAsset.value.id)
    resetForm()
  } catch {
    // Error handled by axios interceptor
  } finally {
    submitting.value = false
  }
}

function resetForm() {
  Object.assign(form, { ...initialForm, disposal: form.disposal === 'RECYCLED' ? 'SCRAPPED' : form.disposal })
  formRef.value?.clearValidate()
}

// Replacement history
const historyData = ref<ReplacementItem[]>([])
const historyLoading = ref(false)

async function fetchHistory(assetId: number) {
  historyLoading.value = true
  try {
    const res = await getReplacementHistory(assetId)
    historyData.value = (res.data as ReplacementItem[]) || []
  } catch {
    historyData.value = []
  } finally {
    historyLoading.value = false
  }
}

function disposalLabel(disposal: string): string {
  const map: Record<string, string> = {
    SCRAPPED: '报废',
    RECYCLED: '回收',
  }
  return map[disposal] || disposal
}
</script>

<style scoped>
.replacement-view {
  max-width: 960px;
  margin: 0 auto;
}

.replacement-card,
.history-card {
  margin-bottom: 20px;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.asset-selector {
  margin-bottom: 16px;
}

.section-label {
  display: block;
  margin-bottom: 8px;
  font-size: 14px;
  font-weight: 500;
  color: #606266;
}

.spec-summary {
  margin-bottom: 16px;
  background: #fafafa;
  border: 1px solid #e4e7ed;
}

.spec-summary :deep(.el-card__header) {
  padding: 10px 16px;
  border-bottom: 1px solid #e4e7ed;
}

.summary-title {
  font-size: 14px;
  font-weight: 500;
  color: #606266;
}

.spec-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 8px 24px;
  padding: 4px 0;
}

.spec-item {
  font-size: 13px;
  color: #303133;
  line-height: 1.8;
}

.spec-label {
  color: #909399;
}

.replacement-form {
  margin-top: 8px;
}

.el-divider {
  margin: 16px 0;
}
</style>
