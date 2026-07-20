<template>
  <div class="allocation-view">
    <el-card shadow="never">
      <template #header>
        <el-tabs v-model="activeTab" class="allocation-tabs">
          <el-tab-pane label="资产发放" name="assign" />
          <el-tab-pane label="资产归还" name="return" />
          <el-tab-pane label="待回收列表" name="reclaim" />
        </el-tabs>
      </template>

      <!-- ============ 资产发放 ============ -->
      <div v-show="activeTab === 'assign'" v-loading="assignSubmitting" class="tab-body">
        <el-form
          ref="assignFormRef"
          :model="assignForm"
          :rules="assignRules"
          label-width="100px"
          class="allocation-form"
        >
          <el-form-item label="选择资产" prop="assetId">
            <el-select
              v-model="assignForm.assetId"
              filterable
              remote
              reserve-keyword
              clearable
              placeholder="搜索资产编号 / 品牌 / 型号"
              :remote-method="searchInStockAssets"
              :loading="assetSearchLoading"
              @focus="searchInStockAssets('')"
            >
              <el-option
                v-for="item in inStockAssets"
                :key="item.id"
                :label="`${item.assetCode} - ${item.brand} ${item.model}`"
                :value="item.id"
              />
              <template #empty>
                <el-empty v-if="!assetSearchLoading" description="暂无在库资产" />
              </template>
            </el-select>
          </el-form-item>

          <el-form-item label="选择领用人" prop="userId">
            <el-select
              v-model="assignForm.userId"
              filterable
              remote
              reserve-keyword
              clearable
              placeholder="搜索姓名"
              :remote-method="searchUsers"
              :loading="userSearchLoading"
              @focus="searchUsers('')"
            >
              <el-option
                v-for="item in userOptions"
                :key="item.id"
                :label="`${item.realName}${item.department ? ' - ' + item.department : ''}`"
                :value="item.id"
              />
              <template #empty>
                <el-empty v-if="!userSearchLoading" description="未找到用户" />
              </template>
            </el-select>
          </el-form-item>

          <el-form-item label="发放日期" prop="assignDate">
            <el-date-picker
              v-model="assignForm.assignDate"
              type="date"
              placeholder="选择发放日期"
              value-format="YYYY-MM-DD"
              style="width: 100%"
            />
          </el-form-item>

          <el-form-item label="签字照片">
            <ImageUpload v-model="assignForm.signImage" />
          </el-form-item>

          <el-form-item>
            <el-button type="primary" :loading="assignSubmitting" @click="handleAssign">
              确认发放
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- ============ 资产归还 ============ -->
      <div v-show="activeTab === 'return'" v-loading="returnSubmitting" class="tab-body">
        <el-form
          ref="returnFormRef"
          :model="returnForm"
          :rules="returnRules"
          label-width="100px"
          class="allocation-form"
        >
          <el-form-item label="选择资产" prop="assetId">
            <el-select
              v-model="returnForm.assetId"
              filterable
              remote
              reserve-keyword
              clearable
              placeholder="搜索已领用资产"
              :remote-method="searchAssignedAssets"
              :loading="assetSearchLoading"
              @focus="searchAssignedAssets('')"
            >
              <el-option
                v-for="item in assignedAssets"
                :key="item.id"
                :label="`${item.assetCode} - ${item.brand} ${item.model}${item.currentUserName ? ' (' + item.currentUserName + ')' : ''}`"
                :value="item.id"
              />
              <template #empty>
                <el-empty v-if="!assetSearchLoading" description="暂无已领用资产" />
              </template>
            </el-select>
          </el-form-item>

          <el-form-item label="归还日期" prop="returnDate">
            <el-date-picker
              v-model="returnForm.returnDate"
              type="date"
              placeholder="选择归还日期"
              value-format="YYYY-MM-DD"
              style="width: 100%"
            />
          </el-form-item>

          <el-form-item label="备注">
            <el-input
              v-model="returnForm.remark"
              type="textarea"
              :rows="3"
              placeholder="归还备注（可选）"
              maxlength="500"
              show-word-limit
            />
          </el-form-item>

          <el-form-item>
            <el-button type="primary" :loading="returnSubmitting" @click="handleReturn">
              确认归还
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- ============ 待回收列表 ============ -->
      <div v-show="activeTab === 'reclaim'" v-loading="reclaimLoading" class="tab-body">
        <div class="reclaim-toolbar">
          <span class="reclaim-count">共 {{ pendingReclaims.length }} 条待回收记录</span>
          <el-button size="small" :icon="Refresh" :loading="reclaimLoading" @click="fetchPendingReclaims">
            刷新
          </el-button>
        </div>

        <el-table
          v-if="pendingReclaims.length > 0"
          :data="pendingReclaims"
          stripe
          border
          style="width: 100%"
        >
          <el-table-column label="资产编号" width="180">
            <template #default="scope">
              {{ scope.row.asset?.assetCode ?? '-' }}
            </template>
          </el-table-column>
          <el-table-column label="型号" min-width="200">
            <template #default="scope">
              {{ scope.row.asset?.assetCode ?? '-' }}
            </template>
          </el-table-column>
          <el-table-column label="原领用人" width="150">
            <template #default="scope">
              {{ scope.row.user?.realName ?? '-' }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="140" fixed="right">
            <template #default="scope">
              <el-button
                type="primary"
                size="small"
                :loading="reclaimingId === scope.row.asset?.id"
                :disabled="reclaimingId !== null"
                @click="handleConfirmReclaim(scope.row)"
              >
                确认回收
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <el-empty v-else-if="!reclaimLoading" description="暂无待回收资产" />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, watch, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'
import { assignAsset, returnAsset, getPendingReclaims, confirmReclaim } from '@/api/allocation'
import { searchUsers as searchUsersApi } from '@/api/user'
import { getAssetList } from '@/api/asset'
import type { AssetListItem } from '@/types/asset'
import type { UserInfo } from '@/types/user'
import ImageUpload from '@/components/ImageUpload.vue'

// ---- Tab ----
const activeTab = ref('assign')

// ---- Asset search ----
const assetSearchLoading = ref(false)
const inStockAssets = ref<AssetListItem[]>([])
const assignedAssets = ref<AssetListItem[]>([])

async function searchInStockAssets(query: string) {
  assetSearchLoading.value = true
  try {
    const res = await getAssetList({
      page: 0,
      size: 20,
      status: 'IN_STOCK',
      keyword: query || undefined,
    })
    const pageData = res.data as { content: AssetListItem[] }
    inStockAssets.value = pageData.content || []
  } catch {
    inStockAssets.value = []
  } finally {
    assetSearchLoading.value = false
  }
}

async function searchAssignedAssets(query: string) {
  assetSearchLoading.value = true
  try {
    const res = await getAssetList({
      page: 0,
      size: 20,
      status: 'ASSIGNED',
      keyword: query || undefined,
    })
    const pageData = res.data as { content: AssetListItem[] }
    assignedAssets.value = pageData.content || []
  } catch {
    assignedAssets.value = []
  } finally {
    assetSearchLoading.value = false
  }
}

// ---- User search ----
const userSearchLoading = ref(false)
const userOptions = ref<UserInfo[]>([])

async function searchUsers(query: string) {
  userSearchLoading.value = true
  try {
    const res = await searchUsersApi(query || '')
    const data = res.data as UserInfo[]
    userOptions.value = data || []
  } catch {
    userOptions.value = []
  } finally {
    userSearchLoading.value = false
  }
}

// ---- Assign form ----
const assignFormRef = ref<FormInstance>()
const assignSubmitting = ref(false)
const assignForm = reactive({
  assetId: null as number | null,
  userId: null as number | null,
  assignDate: '',
  signImage: '',
})

const assignRules: FormRules = {
  assetId: [{ required: true, message: '请选择资产', trigger: 'change' }],
  userId: [{ required: true, message: '请选择领用人', trigger: 'change' }],
  assignDate: [{ required: true, message: '请选择发放日期', trigger: 'change' }],
}

async function handleAssign() {
  const valid = await assignFormRef.value?.validate().catch(() => false)
  if (!valid) return

  assignSubmitting.value = true
  try {
    await assignAsset({
      assetId: assignForm.assetId!,
      userId: assignForm.userId!,
      assignDate: assignForm.assignDate,
      signImage: assignForm.signImage || undefined,
    })
    ElMessage.success('资产发放成功')
    assignFormRef.value?.resetFields()
    assignForm.signImage = ''
    searchInStockAssets('')
  } catch {
    /* handled by interceptor */
  } finally {
    assignSubmitting.value = false
  }
}

// ---- Return form ----
const returnFormRef = ref<FormInstance>()
const returnSubmitting = ref(false)
const returnForm = reactive({
  assetId: null as number | null,
  returnDate: '',
  remark: '',
})

const returnRules: FormRules = {
  assetId: [{ required: true, message: '请选择资产', trigger: 'change' }],
  returnDate: [{ required: true, message: '请选择归还日期', trigger: 'change' }],
}

async function handleReturn() {
  const valid = await returnFormRef.value?.validate().catch(() => false)
  if (!valid) return

  returnSubmitting.value = true
  try {
    await returnAsset({
      assetId: returnForm.assetId!,
      returnDate: returnForm.returnDate,
      remark: returnForm.remark || undefined,
    })
    ElMessage.success('资产归还成功')
    returnFormRef.value?.resetFields()
    searchAssignedAssets('')
  } catch {
    /* handled by interceptor */
  } finally {
    returnSubmitting.value = false
  }
}

// ---- Pending reclaim ----
const reclaimLoading = ref(false)
const pendingReclaims = ref<Record<string, any>[]>([])
const reclaimingId = ref<number | null>(null)

async function fetchPendingReclaims() {
  reclaimLoading.value = true
  try {
    const res = await getPendingReclaims()
    pendingReclaims.value = (res.data as any[]) || []
  } catch {
    pendingReclaims.value = []
  } finally {
    reclaimLoading.value = false
  }
}

async function handleConfirmReclaim(row: Record<string, any>) {
  const assetId = row.asset?.id as number | undefined
  if (!assetId) {
    ElMessage.warning('资产信息不完整')
    return
  }

  reclaimingId.value = assetId
  try {
    await confirmReclaim(assetId)
    ElMessage.success('回收确认成功')
    await fetchPendingReclaims()
  } catch {
    /* handled by interceptor */
  } finally {
    reclaimingId.value = null
  }
}

// ---- Tab switch ----
watch(activeTab, (tab) => {
  if (tab === 'assign') {
    searchInStockAssets('')
    searchUsers('')
  } else if (tab === 'return') {
    searchAssignedAssets('')
  } else if (tab === 'reclaim') {
    fetchPendingReclaims()
  }
})

// ---- Init ----
onMounted(() => {
  searchInStockAssets('')
  searchUsers('')
  fetchPendingReclaims()
})
</script>

<style scoped>
.allocation-view {
  max-width: 880px;
  margin: 0 auto;
}

.allocation-view :deep(.el-card__header) {
  padding-bottom: 0;
  border-bottom: none;
}

.allocation-tabs {
  margin-bottom: -1px;
}

.tab-body {
  min-height: 320px;
  padding: 8px 0;
}

.allocation-form {
  max-width: 520px;
  margin-top: 16px;
}

.reclaim-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.reclaim-count {
  font-size: 14px;
  color: #606266;
}

/* 护眼色 - eye-friendly green tone */
.allocation-view :deep(.el-card) {
  background-color: #f9fbf7;
  border-color: #e2ebe2;
}

.allocation-view :deep(.el-table) {
  --el-table-border-color: #e2ebe2;
  --el-table-header-bg-color: #f0f7f0;
}

.allocation-view :deep(.el-table th.el-table__cell) {
  background-color: #f0f7f0;
  color: #2c3e2c;
}

.allocation-view :deep(.el-form-item__label) {
  color: #3a5a3a;
}

.allocation-view :deep(.el-tabs__item.is-active) {
  color: #5b8c5a;
}

.allocation-view :deep(.el-tabs__active-bar) {
  background-color: #5b8c5a;
}
</style>
