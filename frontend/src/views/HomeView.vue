<template>
  <div class="home-view">
    <!-- 欢迎区 -->
    <div class="welcome-section">
      <h2 class="welcome-title">欢迎回来，{{ userStore.userInfo?.realName || '用户' }}</h2>
      <p class="welcome-date">{{ today }}</p>
    </div>

    <!-- 统计卡片行 -->
    <el-row :gutter="16" class="stats-row">
      <el-col :xs="24" :sm="12" :lg="6">
        <StatCard
          :title="userStore.isITAdmin ? '资产总数' : '我的资产'"
          :value="totalAssets"
          :icon="Monitor"
          color="#409EFF"
          :loading="loading"
        />
      </el-col>
      <el-col v-if="userStore.isITAdmin" :xs="24" :sm="12" :lg="6">
        <StatCard
          title="在库资产"
          :value="inStockAssets"
          :icon="CircleCheck"
          color="#67C23A"
          :loading="loading"
        />
      </el-col>
      <el-col :xs="24" :sm="12" :lg="6">
        <StatCard
          title="已领用资产"
          :value="assignedAssets"
          :icon="User"
          color="#E6A23C"
          :loading="loading"
        />
      </el-col>
      <!-- IT_ADMIN: 待回收资产 -->
      <el-col v-if="userStore.isITAdmin" :xs="24" :sm="12" :lg="6">
        <StatCard
          title="待回收资产"
          :value="pendingReclaim"
          :icon="WarningFilled"
          color="#F56C6C"
          :loading="loading"
        />
      </el-col>
      <!-- IT_ADMIN: 待审批申请 -->
      <el-col v-if="userStore.isITAdmin" :xs="24" :sm="12" :lg="6">
        <StatCard
          title="待审批申请"
          :value="pendingApplications"
          :icon="Document"
          color="#F56C6C"
          :loading="loading"
        />
      </el-col>
      <!-- DEPT_LEADER: 本部门待审批 -->
      <el-col v-if="userStore.isDeptLeader" :xs="24" :sm="12" :lg="6">
        <StatCard
          title="本部门待审批"
          :value="pendingApplications"
          :icon="Document"
          color="#E6A23C"
          :loading="loading"
        />
      </el-col>
    </el-row>

    <!-- IT_ADMIN: 最近登记的资产 -->
    <el-card v-if="userStore.isITAdmin" class="recent-card" shadow="never">
      <template #header>
        <span class="section-title">最近登记的资产</span>
      </template>
      <el-skeleton v-if="loading" :rows="5" animated />
      <template v-else>
        <el-empty v-if="recentAssets.length === 0" description="暂无资产数据" />
        <el-table v-else :data="recentAssets" stripe style="width: 100%">
          <el-table-column prop="assetCode" label="资产编号" width="140" />
          <el-table-column label="类型" width="90">
            <template #default="{ row }">
              {{ assetTypeLabel(row.assetType) }}
            </template>
          </el-table-column>
          <el-table-column prop="brand" label="品牌" width="120" />
          <el-table-column prop="model" label="型号" min-width="140" show-overflow-tooltip />
          <el-table-column label="状态" width="90">
            <template #default="{ row }">
              <StatusTag :status="row.status" />
            </template>
          </el-table-column>
          <el-table-column prop="registeredByName" label="登记人" width="110" />
          <el-table-column label="登记时间" width="170">
            <template #default="{ row }">
              {{ formatDateTime(row.createdAt) }}
            </template>
          </el-table-column>
        </el-table>
      </template>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { getAssetList } from '@/api/asset'
import { getPendingApplications } from '@/api/application'
import { formatDateTime, assetTypeLabel } from '@/utils/format'
import StatCard from '@/components/StatCard.vue'
import StatusTag from '@/components/StatusTag.vue'
import {
  Monitor,
  CircleCheck,
  User,
  WarningFilled,
  Document,
} from '@element-plus/icons-vue'
import type { AssetListItem } from '@/types/asset'

const userStore = useUserStore()

const today = new Date().toLocaleDateString('zh-CN', {
  year: 'numeric',
  month: 'long',
  day: 'numeric',
  weekday: 'long',
})

const loading = ref(true)

const totalAssets = ref(0)
const inStockAssets = ref(0)
const assignedAssets = ref(0)
const pendingReclaim = ref(0)
const pendingApplications = ref(0)
const recentAssets = ref<AssetListItem[]>([])

async function fetchStats() {
  loading.value = true
  try {
    const tasks = [
      getAssetList({ page: 0, size: 1 }).catch(() => ({ data: { totalElements: 0 } })),
      getAssetList({ page: 0, size: 1, status: 'IN_STOCK' }).catch(() => ({ data: { totalElements: 0 } })),
      getAssetList({ page: 0, size: 1, status: 'ASSIGNED' }).catch(() => ({ data: { totalElements: 0 } })),
    ]

    if (userStore.isITAdmin) {
      tasks.push(
        getAssetList({ page: 0, size: 1, status: 'PENDING_RECLAIM' }).catch(() => ({ data: { totalElements: 0 } })),
      )
    }

    if (userStore.isITAdmin || userStore.isDeptLeader) {
      tasks.push(
        getPendingApplications({ page: 0, size: 1 }).catch(() => ({ data: { totalElements: 0 } })),
      )
    }

    const [totalRes, inStockRes, assignedRes, ...rest] = await Promise.all(tasks)

    totalAssets.value = (totalRes as any).data?.totalElements ?? 0
    inStockAssets.value = (inStockRes as any).data?.totalElements ?? 0
    assignedAssets.value = (assignedRes as any).data?.totalElements ?? 0

    if (userStore.isITAdmin) {
      const pendingRes = rest[0]
      pendingReclaim.value = (pendingRes as any).data?.totalElements ?? 0
      pendingApplications.value = (rest[1] as any).data?.totalElements ?? 0
    } else if (userStore.isDeptLeader) {
      pendingApplications.value = (rest[0] as any).data?.totalElements ?? 0
    }

    // 获取最近 5 条资产
    if (userStore.isITAdmin) {
      const recentRes = await getAssetList({ page: 0, size: 5, sort: 'createdAt,desc' }).catch(() => null)
      if (recentRes) {
        recentAssets.value = (recentRes as any).data?.content ?? []
      }
    }
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchStats()
})
</script>

<style scoped>
.home-view {
  max-width: 1200px;
  margin: 0 auto;
}

.welcome-section {
  margin-bottom: 24px;
}

.welcome-title {
  font-size: 22px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 6px;
}

.welcome-date {
  font-size: 14px;
  color: #909399;
  margin: 0;
}

.stats-row {
  margin-bottom: 24px !important;
}

.recent-card {
  border-radius: 8px;
}

.recent-card :deep(.el-card__header) {
  border-bottom: 1px solid #ebeef5;
  padding: 16px 20px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}
</style>
