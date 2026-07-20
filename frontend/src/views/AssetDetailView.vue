<template>
  <div class="asset-detail-view">
    <!-- Loading -->
    <div v-loading="loading" class="detail-container">
      <!-- Error state -->
      <el-result v-if="errorText" icon="error" :title="errorText" sub-title="资产可能不存在或已被删除">
        <template #extra>
          <el-button type="primary" @click="router.push('/assets')">返回列表</el-button>
        </template>
      </el-result>

      <template v-if="asset && !errorText">
        <!-- Title -->
        <div class="detail-title">
          <h2>{{ asset.assetCode }}</h2>
          <StatusTag :status="asset.status" type="asset" />
        </div>

        <!-- Descriptions -->
        <el-descriptions :column="2" border class="detail-descriptions">
          <el-descriptions-item label="资产编号" :span="1">{{ asset.assetCode }}</el-descriptions-item>
          <el-descriptions-item label="资产类型">{{ assetTypeLabel(asset.assetType) }}</el-descriptions-item>
          <el-descriptions-item label="品牌">{{ asset.brand }}</el-descriptions-item>
          <el-descriptions-item label="型号">{{ asset.model }}</el-descriptions-item>
          <el-descriptions-item label="CPU">{{ asset.specCpu || '-' }}</el-descriptions-item>
          <el-descriptions-item label="内存">{{ asset.specMemory || '-' }}</el-descriptions-item>
          <el-descriptions-item label="硬盘">{{ asset.specDisk || '-' }}</el-descriptions-item>
          <el-descriptions-item label="主板">{{ asset.specMotherboard || '-' }}</el-descriptions-item>
          <el-descriptions-item label="显卡">{{ asset.specGpu || '-' }}</el-descriptions-item>
          <el-descriptions-item label="部门">{{ asset.department }}</el-descriptions-item>
          <el-descriptions-item label="领用人">{{ asset.currentUser?.realName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="领用日期">{{ formatDate(asset.assignDate || '') }}</el-descriptions-item>
          <el-descriptions-item label="签字状态">
            <el-tag :type="asset.signStatus === 'SIGNED' ? 'success' : 'info'" size="small">
              {{ asset.signStatus === 'SIGNED' ? '已签字' : '未签字' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="登记人">{{ asset.registeredBy?.realName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="登记时间">{{ formatDateTime(asset.registeredDate || '') }}</el-descriptions-item>
          <el-descriptions-item label="生产日期">{{ formatDate(asset.productionDate || '') }}</el-descriptions-item>
          <el-descriptions-item label="保修截止">{{ formatDate(asset.warrantyEndDate || '') }}</el-descriptions-item>
          <el-descriptions-item label="系统编号">{{ asset.assetCode }}</el-descriptions-item>
          <el-descriptions-item label="签收照片">
            <el-image
              v-if="asset.signImage"
              :src="fullImageUrl(asset.signImage)"
              :preview-src-list="[fullImageUrl(asset.signImage)]"
              fit="contain"
              style="max-width: 200px; max-height: 120px; cursor: pointer"
              class="sign-image"
            />
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="备注" :span="2">{{ asset.remark || '-' }}</el-descriptions-item>
        </el-descriptions>

        <!-- Action buttons -->
        <div v-if="userStore.isITAdmin" class="detail-actions">
          <el-button type="primary" :icon="Edit" @click="goEdit">编辑</el-button>
          <el-popconfirm title="确定删除该资产?" confirm-button-text="确定" cancel-button-text="取消" @confirm="handleDelete">
            <template #reference>
              <el-button type="danger" :icon="Delete">删除</el-button>
            </template>
          </el-popconfirm>
        </div>

        <!-- Tabs -->
        <el-tabs v-model="activeTab" class="detail-tabs" @tab-change="onTabChange">
          <el-tab-pane label="变更历史" name="history">
            <div v-loading="historyLoading">
              <HistoryTimeline :data="historyData" />
            </div>
          </el-tab-pane>
          <el-tab-pane label="维修记录" name="repair">
            <div v-loading="repairLoading">
              <template v-if="repairData.length > 0">
                <el-table :data="repairData" border stripe style="width: 100%">
                  <el-table-column label="维修日期" width="120">
                    <template #default="{ row }">{{ formatDate(row.repairDate) }}</template>
                  </el-table-column>
                  <el-table-column prop="faultDescription" label="故障描述" min-width="150" />
                  <el-table-column prop="repairContent" label="维修内容" min-width="150" />
                  <el-table-column prop="repairPerson" label="维修人" width="100" />
                  <el-table-column prop="repairResult" label="结果" width="80" />
                </el-table>
              </template>
              <el-empty v-else description="暂无维修记录" />
            </div>
          </el-tab-pane>
          <el-tab-pane label="分配记录" name="allocation">
            <div v-loading="allocationLoading">
              <template v-if="allocationData.length > 0">
                <el-table :data="allocationData" border stripe style="width: 100%">
                  <el-table-column label="操作日期" width="120">
                    <template #default="{ row }">{{ formatDate(row.operationDate) }}</template>
                  </el-table-column>
                  <el-table-column label="类型" width="80">
                    <template #default="{ row }">{{ allocationTypeLabel(row.type) }}</template>
                  </el-table-column>
                  <el-table-column label="用户" width="120">
                    <template #default="{ row }">{{ row.user?.realName || '-' }}</template>
                  </el-table-column>
                  <el-table-column label="操作人" width="120">
                    <template #default="{ row }">{{ row.handler?.realName || '-' }}</template>
                  </el-table-column>
                  <el-table-column prop="remark" label="备注" min-width="120" />
                </el-table>
              </template>
              <el-empty v-else description="暂无分配记录" />
            </div>
          </el-tab-pane>
        </el-tabs>
      </template>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Edit, Delete } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getAssetDetail, deleteAsset } from '@/api/asset'
import { getChangeHistory } from '@/api/history'
import { getRepairHistory } from '@/api/repair'
import { getAllocationHistory } from '@/api/allocation'
import type { AssetDetail } from '@/types/asset'
import type { ChangeHistoryItem } from '@/types/history'
import type { RepairItem } from '@/types/repair'
import type { AllocationItem } from '@/types/allocation'
import { assetTypeLabel, formatDate, formatDateTime } from '@/utils/format'
import StatusTag from '@/components/StatusTag.vue'
import HistoryTimeline from '@/components/HistoryTimeline.vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const assetId = computed(() => Number(route.params.id))

const loading = ref(false)
const errorText = ref('')
const asset = ref<AssetDetail | null>(null)

const activeTab = ref('history')

const historyData = ref<ChangeHistoryItem[]>([])
const historyLoading = ref(false)

const repairData = ref<RepairItem[]>([])
const repairLoading = ref(false)

const allocationData = ref<AllocationItem[]>([])
const allocationLoading = ref(false)

function fullImageUrl(path: string): string {
  if (!path) return ''
  if (path.startsWith('http')) return path
  const baseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080'
  return `${baseUrl}${path}`
}

function allocationTypeLabel(type: string): string {
  const map: Record<string, string> = {
    ASSIGN: '发放',
    RETURN: '归还',
    RECLAIM: '回收',
  }
  return map[type] || type
}

async function fetchAsset() {
  loading.value = true
  errorText.value = ''
  try {
    const res = await getAssetDetail(assetId.value)
    asset.value = res.data as AssetDetail
  } catch {
    errorText.value = '加载失败'
    asset.value = null
  } finally {
    loading.value = false
  }
}

async function fetchHistory() {
  historyLoading.value = true
  try {
    const res = await getChangeHistory(assetId.value)
    historyData.value = (res.data as ChangeHistoryItem[]) || []
  } catch {
    historyData.value = []
  } finally {
    historyLoading.value = false
  }
}

async function fetchRepair() {
  repairLoading.value = true
  try {
    const res = await getRepairHistory(assetId.value)
    repairData.value = (res.data as RepairItem[]) || []
  } catch {
    repairData.value = []
  } finally {
    repairLoading.value = false
  }
}

async function fetchAllocation() {
  allocationLoading.value = true
  try {
    const res = await getAllocationHistory(assetId.value)
    allocationData.value = (res.data as AllocationItem[]) || []
  } catch {
    allocationData.value = []
  } finally {
    allocationLoading.value = false
  }
}

function onTabChange(name: string) {
  if (name === 'history' && historyData.value.length === 0) {
    fetchHistory()
  } else if (name === 'repair' && repairData.value.length === 0) {
    fetchRepair()
  } else if (name === 'allocation' && allocationData.value.length === 0) {
    fetchAllocation()
  }
}

function goEdit() {
  router.push(`/assets/${assetId.value}/edit`)
}

async function handleDelete() {
  try {
    await deleteAsset(assetId.value)
    ElMessage.success('资产已删除')
    router.push('/assets')
  } catch {
    // handled by interceptor
  }
}

watch(
  () => route.params.id,
  (newId) => {
    if (newId) {
      asset.value = null
      historyData.value = []
      repairData.value = []
      allocationData.value = []
      activeTab.value = 'history'
      fetchAsset()
    }
  },
)

onMounted(() => {
  fetchAsset()
})
</script>

<style scoped>
.asset-detail-view {
  padding: 0;
}

.detail-container {
  min-height: 300px;
}

.detail-title {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
}

.detail-title h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

.detail-descriptions {
  margin-bottom: 20px;
}

.sign-image {
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  background: #fafafa;
}

.detail-actions {
  display: flex;
  gap: 12px;
  margin-bottom: 24px;
}

.detail-tabs {
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  padding: 16px;
}

:deep(.el-descriptions__title) {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}
</style>
