<template>
  <div class="statistics-view">
    <h2 class="page-title">统计看板</h2>

    <!-- 统计卡片行 -->
    <el-row :gutter="16" class="stats-row">
      <el-col
        v-for="card in statCards"
        :key="card.key"
        :xs="24" :sm="12" :lg="6"
      >
        <StatCard
          :title="card.title"
          :value="card.value"
          :icon="card.icon"
          :color="card.color"
          :loading="loading"
        />
      </el-col>
    </el-row>

    <!-- 图表区 -->
    <el-row :gutter="16" class="charts-row">
      <!-- 资产类型分布 -->
      <el-col :xs="24" :lg="12" class="chart-col">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <span class="section-title">资产类型分布</span>
          </template>
          <el-skeleton v-if="loading" :rows="5" animated />
          <el-empty v-else-if="typeDistribution.length === 0" description="暂无资产数据" />
          <div v-else class="bar-chart">
            <div
              v-for="item in typeDistribution"
              :key="item.label"
              class="bar-item"
            >
              <span class="bar-label">{{ item.label }}</span>
              <div class="bar-track">
                <div
                  class="bar-fill"
                  :style="{ width: item.percent + '%' }"
                />
              </div>
              <span class="bar-value">{{ item.value }}</span>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 部门资产分布 -->
      <el-col :xs="24" :lg="12" class="chart-col">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <span class="section-title">部门资产分布</span>
          </template>
          <el-skeleton v-if="loading" :rows="5" animated />
          <el-empty v-else-if="deptDistribution.length === 0" description="暂无部门数据" />
          <div v-else class="bar-chart">
            <div
              v-for="item in deptDistribution"
              :key="item.label"
              class="bar-item"
            >
              <span class="bar-label bar-label--dept">{{ item.label }}</span>
              <div class="bar-track">
                <div
                  class="bar-fill bar-fill--purple"
                  :style="{ width: item.percent + '%' }"
                />
              </div>
              <span class="bar-value">{{ item.value }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 低库存预警 -->
    <el-card shadow="never" class="warning-card">
      <template #header>
        <span class="section-title">低库存预警</span>
      </template>
      <el-skeleton v-if="loading" :rows="6" animated />
      <el-empty v-else-if="lowStockItems.length === 0" description="暂无低库存项" />
      <el-table v-else :data="lowStockItems" stripe style="width: 100%">
        <el-table-column prop="componentType" label="部件类型" width="120">
          <template #default="{ row }">
            {{ componentTypeLabel(row.componentType) }}
          </template>
        </el-table-column>
        <el-table-column prop="brand" label="品牌" width="120" />
        <el-table-column prop="model" label="型号" min-width="140" show-overflow-tooltip />
        <el-table-column prop="spec" label="规格" min-width="140" show-overflow-tooltip />
        <el-table-column prop="quantity" label="库存量" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.quantity <= 1 ? 'danger' : 'warning'" size="small" effect="dark">
              {{ row.quantity }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="登记人" width="100">
          <template #default="{ row }">
            {{ row.registeredBy?.realName || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="updatedAt" label="更新时间" width="170">
          <template #default="{ row }">
            {{ formatDateTime(row.updatedAt) }}
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getAssetList } from '@/api/asset'
import { getInventoryList } from '@/api/inventory'
import { getRepairList } from '@/api/repair'
import { assetTypeLabel, formatDateTime } from '@/utils/format'
import StatCard from '@/components/StatCard.vue'
import {
  Monitor,
  CircleCheck,
  User,
  Plus,
  WarningFilled,
} from '@element-plus/icons-vue'
import type { Component } from 'vue'
import type { InventoryItem, ComponentType } from '@/types/inventory'
import type { AssetListItem } from '@/types/asset'

/** 组件类型中文映射 */
const componentTypeLabels: Record<string, string> = {
  KEYBOARD: '键盘',
  MOUSE: '鼠标',
  MEMORY: '内存',
  DISK: '硬盘',
  MOTHERBOARD: '主板',
  CPU: 'CPU',
  GPU: '显卡',
  OTHER: '其他',
}

function componentTypeLabel(type: string): string {
  return componentTypeLabels[type] || type
}

interface StatCardData {
  key: string
  title: string
  value: number
  icon: Component
  color: string
}

interface DistributionItem {
  label: string
  value: number
  percent: number
}

const loading = ref(true)

/* -------- 统计卡片 -------- */
const totalAssets = ref(0)
const inStockAssets = ref(0)
const assignedAssets = ref(0)
const monthlyNew = ref(0)
const repairCount = ref(0)

const statCards = ref<StatCardData[]>([])

/* -------- 图表数据 -------- */
const typeDistribution = ref<DistributionItem[]>([])
const deptDistribution = ref<DistributionItem[]>([])

/* -------- 低库存预警 -------- */
const lowStockItems = ref<InventoryItem[]>([])

const ASSET_TYPES = ['DESKTOP', 'LAPTOP', 'MONITOR', 'KEYBOARD', 'MOUSE'] as const

async function fetchStats() {
  loading.value = true
  try {
    // 1. 并发获取计数统计
    const [
      totalRes,
      inStockRes,
      assignedRes,
      repairRes,
      ...typeResList
    ] = await Promise.all([
      getAssetList({ page: 0, size: 1 }).catch(() => ({ data: { totalElements: 0 } })),
      getAssetList({ page: 0, size: 1, status: 'IN_STOCK' as const }).catch(() => ({ data: { totalElements: 0 } })),
      getAssetList({ page: 0, size: 1, status: 'ASSIGNED' as const }).catch(() => ({ data: { totalElements: 0 } })),
      getRepairList({ page: 0, size: 1 }).catch(() => ({ data: { totalElements: 0 } })),
      // 各类型计数
      ...ASSET_TYPES.map(type =>
        getAssetList({ page: 0, size: 1, assetType: type }).catch(() => ({ data: { totalElements: 0 } }))
      ),
    ])

    totalAssets.value = (totalRes as any).data?.totalElements ?? 0
    inStockAssets.value = (inStockRes as any).data?.totalElements ?? 0
    assignedAssets.value = (assignedRes as any).data?.totalElements ?? 0
    repairCount.value = (repairRes as any).data?.totalElements ?? 0

    // 构建 StatCard 列表
    statCards.value = [
      { key: 'total', title: '资产总数', value: totalAssets.value, icon: Monitor, color: '#409EFF' },
      { key: 'inStock', title: '在库数', value: inStockAssets.value, icon: CircleCheck, color: '#67C23A' },
      { key: 'assigned', title: '已领用数', value: assignedAssets.value, icon: User, color: '#E6A23C' },
      { key: 'monthly', title: '本月新增', value: monthlyNew.value, icon: Plus, color: '#409EFF' },
      { key: 'repair', title: '维修次数', value: repairCount.value, icon: WarningFilled, color: '#F56C6C' },
    ]

    // 2. 资产类型分布
    const typeValues = typeResList.map(
      (res: any) => (res as any).data?.totalElements ?? 0
    )
    const typeMax = Math.max(...typeValues, 1)
    typeDistribution.value = ASSET_TYPES.map((type, i) => ({
      label: assetTypeLabel(type),
      value: typeValues[i],
      percent: Math.round((typeValues[i] / typeMax) * 100),
    }))

    // 3. 部门分布 & 本月新增 — 拉取资产列表进行客户端分组
    const assetListRes = await getAssetList({
      page: 0,
      size: 500,
      sort: 'createdAt,desc',
    }).catch(() => null)

    if (assetListRes) {
      const assets: AssetListItem[] = (assetListRes as any).data?.content ?? []

      // 部门分组
      const deptMap = new Map<string, number>()
      for (const a of assets) {
        const dept = a.department || '未知'
        deptMap.set(dept, (deptMap.get(dept) || 0) + 1)
      }
      const deptMax = Math.max(...deptMap.values(), 1)
      deptDistribution.value = Array.from(deptMap.entries()).map(([label, value]) => ({
        label,
        value,
        percent: Math.round((value / deptMax) * 100),
      }))

      // 本月新增
      const now = new Date()
      const currentYear = now.getFullYear()
      const currentMonth = now.getMonth()
      let monthCount = 0
      for (const a of assets) {
        if (a.createdAt) {
          const d = new Date(a.createdAt)
          if (d.getFullYear() === currentYear && d.getMonth() === currentMonth) {
            monthCount++
          }
        }
      }
      monthlyNew.value = monthCount
      const monthlyCard = statCards.value.find(c => c.key === 'monthly')
      if (monthlyCard) monthlyCard.value = monthCount
    }

    // 4. 低库存预警 (quantity < 3)
    const inventoryRes = await getInventoryList({
      page: 0,
      size: 500,
    }).catch(() => ({ data: { content: [] as InventoryItem[] } }))
    const allItems: InventoryItem[] = (inventoryRes as any).data?.content ?? []
    lowStockItems.value = allItems.filter(item => item.quantity < 3)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchStats()
})
</script>

<style scoped>
.statistics-view {
  max-width: 1200px;
  margin: 0 auto;
  padding: 4px 0;
}

.page-title {
  font-size: 22px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 24px;
}

/* 统计卡片行 */
.stats-row {
  margin-bottom: 24px !important;
}

/* 图表区 */
.charts-row {
  margin-bottom: 24px !important;
}

.chart-col {
  margin-bottom: 16px;
}

.chart-card {
  border-radius: 8px;
  background-color: #fafafa;
}

.chart-card :deep(.el-card__header) {
  border-bottom: 1px solid #ebeef5;
  padding: 16px 20px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

/* 纯 CSS 柱状图 */
.bar-chart {
  padding: 4px 0;
}

.bar-item {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 14px;
}

.bar-item:last-child {
  margin-bottom: 0;
}

.bar-label {
  width: 60px;
  font-size: 13px;
  color: #606266;
  flex-shrink: 0;
  text-align: right;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.bar-label--dept {
  width: 80px;
}

.bar-track {
  flex: 1;
  height: 20px;
  background: #e8eaed;
  border-radius: 10px;
  overflow: hidden;
}

.bar-fill {
  height: 100%;
  background: linear-gradient(90deg, #409eff, #79bbff);
  border-radius: 10px;
  transition: width 0.6s ease;
  min-width: 4px;
}

.bar-fill--purple {
  background: linear-gradient(90deg, #9c27b0, #ce93d8);
}

.bar-value {
  width: 40px;
  font-size: 13px;
  font-weight: 600;
  color: #303133;
  text-align: left;
  flex-shrink: 0;
}

/* 低库存预警卡片 */
.warning-card {
  border-radius: 8px;
  background-color: #fafafa;
}

.warning-card :deep(.el-card__header) {
  border-bottom: 1px solid #ebeef5;
  padding: 16px 20px;
}
</style>
