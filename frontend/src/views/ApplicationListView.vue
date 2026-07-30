<template>
  <div class="application-list-view">
    <!-- Tabs -->
    <el-tabs v-model="activeTab" class="app-tabs" @tab-change="onTabChange">
      <el-tab-pane label="我的申请" name="my">
        <template #label>
          <span class="tab-label">我的申请</span>
        </template>

        <!-- Toolbar -->
        <div class="toolbar">
          <div class="toolbar-left">
            <el-select
              v-model="statusFilter"
              placeholder="申请状态"
              clearable
              style="width: 140px"
              @change="onStatusFilterChange"
            >
              <el-option
                v-for="opt in statusOptions"
                :key="opt.value"
                :label="opt.label"
                :value="opt.value"
              />
            </el-select>
          </div>
          <div class="toolbar-right">
            <el-button type="primary" @click="goCreate">
              提交申请
            </el-button>
            <el-button :icon="Refresh" @click="refresh" :loading="myLoading">
              刷新
            </el-button>
          </div>
        </div>

        <!-- My Applications Table -->
        <el-table
          :data="myList"
          v-loading="myLoading"
          stripe
          border
          style="width: 100%"
          :empty-text="myLoading ? '加载中...' : '暂无申请记录'"
        >
          <el-table-column
            prop="brandRequested"
            label="品牌需求"
            min-width="120"
            show-overflow-tooltip
          />
          <el-table-column
            prop="specRequested"
            label="规格需求"
            min-width="180"
            show-overflow-tooltip
          />
          <el-table-column label="状态" width="100" align="center">
            <template #default="{ row }">
              <StatusTag :status="row.status" type="application" />
            </template>
          </el-table-column>
          <el-table-column label="申请时间" width="170" align="center">
            <template #default="{ row }">
              {{ formatDateTime(row.createdAt) }}
            </template>
          </el-table-column>
          <el-table-column label="审批人" width="120" align="center">
            <template #default="{ row }">
              {{ row.approver?.realName || '-' }}
            </template>
          </el-table-column>
        </el-table>

        <!-- Pagination -->
        <div v-if="myTotal > 0" class="pagination-wrapper">
          <el-pagination
            v-model:current-page="myPage"
            v-model:page-size="mySize"
            :total="myTotal"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next, jumper"
            background
            @current-change="onMyPageChange"
            @size-change="onMySizeChange"
          />
        </div>
        <el-empty v-else-if="!myLoading" description="暂无申请记录" />
      </el-tab-pane>

      <el-tab-pane v-if="userStore.canApproveApplications" label="待审批" name="pending">
        <template #label>
          <span class="tab-label">待审批</span>
        </template>

        <!-- Pending Applications Table -->
        <el-table
          :data="pendingList"
          v-loading="pendingLoading"
          stripe
          border
          style="width: 100%"
          :empty-text="pendingLoading ? '加载中...' : '暂无待审批申请'"
        >
          <el-table-column label="申请人" width="120" align="center">
            <template #default="{ row }">
              {{ row.applicant.realName }}
            </template>
          </el-table-column>
          <el-table-column label="部门" width="120" align="center">
            <template #default="{ row }">
              {{ row.applicant.department }}
            </template>
          </el-table-column>
          <el-table-column
            prop="brandRequested"
            label="品牌需求"
            min-width="120"
            show-overflow-tooltip
          />
          <el-table-column
            prop="specRequested"
            label="规格需求"
            min-width="180"
            show-overflow-tooltip
          />
          <el-table-column label="申请时间" width="170" align="center">
            <template #default="{ row }">
              {{ formatDateTime(row.createdAt) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180" align="center" fixed="right">
            <template #default="{ row }">
              <el-button
                type="success"
                size="small"
                :loading="approvingId === row.id"
                @click="handleApprove(row)"
              >
                通过
              </el-button>
              <el-button
                type="danger"
                size="small"
                :loading="approvingId === row.id"
                @click="handleReject(row)"
              >
                驳回
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <!-- Pagination -->
        <div v-if="pendingTotal > 0" class="pagination-wrapper">
          <el-pagination
            v-model:current-page="pendingPage"
            v-model:page-size="pendingSize"
            :total="pendingTotal"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next, jumper"
            background
            @current-change="onPendingPageChange"
            @size-change="onPendingSizeChange"
          />
        </div>
        <el-empty v-else-if="!pendingLoading" description="暂无待审批申请" />
      </el-tab-pane>
    </el-tabs>

    <!-- Approve Dialog -->
    <ApproveDialog
      :visible="approveDialogVisible"
      :application="selectedApplication"
      :initial-approved="initialApproved"
      @close="approveDialogVisible = false"
      @approved="onApproved"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Refresh } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getMyApplications, getPendingApplications } from '@/api/application'
import type { ApplicationItem } from '@/types/application'
import { applicationStatusLabel, formatDateTime } from '@/utils/format'
import StatusTag from '@/components/StatusTag.vue'
import ApproveDialog from '@/components/ApproveDialog.vue'

const router = useRouter()
const userStore = useUserStore()

// ---- Tabs ----
const activeTab = ref('my')

// ---- Status filter options ----
const statusOptions = ['PENDING', 'EXECUTING', 'COMPLETED', 'REJECTED'].map((s) => ({
  value: s,
  label: applicationStatusLabel(s),
}))

// ---- My applications ----
const myLoading = ref(false)
const myList = ref<ApplicationItem[]>([])
const myTotal = ref(0)
const myPage = ref(1)
const mySize = ref(10)
const statusFilter = ref('')

async function fetchMyApplications() {
  myLoading.value = true
  try {
    const params: { page: number; size: number; status?: string } = {
      page: myPage.value - 1,
      size: mySize.value,
    }
    if (statusFilter.value) {
      params.status = statusFilter.value
    }
    const res = await getMyApplications(params)
    const pageData = res.data as {
      content: ApplicationItem[]
      totalElements: number
    }
    myList.value = pageData.content || []
    myTotal.value = pageData.totalElements || 0
  } catch {
    myList.value = []
    myTotal.value = 0
  } finally {
    myLoading.value = false
  }
}

function onStatusFilterChange() {
  myPage.value = 1
  fetchMyApplications()
}

function onMyPageChange(p: number) {
  myPage.value = p
  fetchMyApplications()
}

function onMySizeChange(s: number) {
  mySize.value = s
  myPage.value = 1
  fetchMyApplications()
}

// ---- Pending applications ----
const pendingLoading = ref(false)
const pendingList = ref<ApplicationItem[]>([])
const pendingTotal = ref(0)
const pendingPage = ref(1)
const pendingSize = ref(10)

async function fetchPendingApplications() {
  pendingLoading.value = true
  try {
    const params = {
      page: pendingPage.value - 1,
      size: pendingSize.value,
    }
    const res = await getPendingApplications(params)
    const pageData = res.data as {
      content: ApplicationItem[]
      totalElements: number
    }
    pendingList.value = pageData.content || []
    pendingTotal.value = pageData.totalElements || 0
  } catch {
    pendingList.value = []
    pendingTotal.value = 0
  } finally {
    pendingLoading.value = false
  }
}

function onPendingPageChange(p: number) {
  pendingPage.value = p
  fetchPendingApplications()
}

function onPendingSizeChange(s: number) {
  pendingSize.value = s
  pendingPage.value = 1
  fetchPendingApplications()
}

// ---- Approve / Reject ----
const approveDialogVisible = ref(false)
const selectedApplication = ref<ApplicationItem | null>(null)
const initialApproved = ref(true)
const approvingId = ref<number | null>(null)

function handleApprove(row: ApplicationItem) {
  selectedApplication.value = row
  initialApproved.value = true
  approveDialogVisible.value = true
}

async function handleReject(row: ApplicationItem) {
  selectedApplication.value = row
  initialApproved.value = false
  approveDialogVisible.value = true
}

function onApproved() {
  fetchPendingApplications()
  fetchMyApplications()
}

function onTabChange() {
  if (activeTab.value === 'pending') {
    fetchPendingApplications()
  }
}

// ---- Others ----
function goCreate() {
  router.push('/applications/new')
}

function refresh() {
  if (activeTab.value === 'my') {
    fetchMyApplications()
  } else {
    fetchPendingApplications()
  }
}

onMounted(() => {
  fetchMyApplications()
})
</script>

<style scoped>
.application-list-view {
  padding: 0;
}

.app-tabs {
  background-color: transparent;
}

.tab-label {
  font-size: 14px;
  font-weight: 500;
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

:deep(.el-tabs__header) {
  margin-bottom: 20px;
}

:deep(.el-table--striped .el-table__body tr.el-table__row--striped td) {
  background-color: #f8fafc;
}
</style>
