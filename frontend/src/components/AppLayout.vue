<template>
  <el-container class="app-layout">
    <el-aside :width="sidebarWidth" class="app-aside">
      <div class="sidebar-header">
        <span v-show="!appStore.sidebarCollapsed" class="sidebar-title">资产维修系统</span>
        <span v-show="appStore.sidebarCollapsed" class="sidebar-title-collapsed">资</span>
      </div>
      <el-menu
        :default-active="route.path"
        :collapse="appStore.sidebarCollapsed"
        :router="true"
        class="sidebar-menu"
      >
        <template v-for="item in menuItems" :key="item.path">
          <el-menu-item :index="item.path">
            <el-icon><component :is="item.icon" /></el-icon>
            <template #title>{{ item.title }}</template>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="app-header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="appStore.toggleSidebar()">
            <Fold v-if="!appStore.sidebarCollapsed" />
            <Expand v-else />
          </el-icon>
        </div>
        <div class="header-right">
          <span class="user-name">{{ userStore.userInfo?.realName }}</span>
          <el-tag :type="roleTagType" size="small">{{ roleLabel(userStore.userInfo?.role || '') }}</el-tag>
          <el-button text type="primary" @click="handleLogout">退出登录</el-button>
        </div>
      </el-header>
      <el-main class="app-main">
        <el-breadcrumb class="app-breadcrumb" separator="/">
          <el-breadcrumb-item
            v-for="(item, index) in breadcrumbItems"
            :key="index"
            :to="{ path: item.path }"
          >
            {{ item.title }}
          </el-breadcrumb-item>
        </el-breadcrumb>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { computed, type Component } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useAppStore } from '@/stores/app'
import { roleLabel } from '@/utils/format'
import {
  HomeFilled, Monitor, Document, Connection, Setting, Tools,
  DataAnalysis, Box, Expand, Fold,
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const appStore = useAppStore()

interface MenuItem {
  path: string
  title: string
  icon: Component
}

const adminMenus: MenuItem[] = [
  { path: '/', title: '首页工作台', icon: HomeFilled },
  { path: '/assets', title: '资产台账', icon: Monitor },
  { path: '/applications', title: '领用审批', icon: Document },
  { path: '/allocations', title: '发放归还', icon: Connection },
  { path: '/replacements', title: '部件替换', icon: Tools },
  { path: '/repairs', title: '维修记录', icon: Setting },
  { path: '/inventory', title: '零部件库存', icon: Box },
  { path: '/statistics', title: '统计看板', icon: DataAnalysis },
]

const deptLeaderMenus: MenuItem[] = [
  { path: '/', title: '首页工作台', icon: HomeFilled },
  { path: '/assets', title: '资产台账', icon: Monitor },
  { path: '/applications', title: '领用申请', icon: Document },
]

const employeeMenus: MenuItem[] = [
  { path: '/', title: '首页工作台', icon: HomeFilled },
  { path: '/assets', title: '我的资产', icon: Monitor },
  { path: '/applications/new', title: '提交申请', icon: Document },
]

const menuItems = computed<MenuItem[]>(() => {
  if (userStore.isITAdmin) return adminMenus
  if (userStore.isDeptLeader) return deptLeaderMenus
  return employeeMenus
})

const sidebarWidth = computed(() =>
  appStore.sidebarCollapsed ? '64px' : '220px'
)

const roleTagType = computed<'danger' | 'warning' | 'primary'>(() => {
  const role = userStore.userInfo?.role
  if (role === 'IT_ADMIN') return 'danger'
  if (role === 'DEPT_LEADER') return 'warning'
  return 'primary'
})

const breadcrumbItems = computed(() => {
  return route.matched
    .filter((record) => record.meta?.title)
    .map((record) => ({
      title: (record.meta?.title as string) || '',
      path: record.path,
    }))
})

function handleLogout() {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.app-layout {
  height: 100vh;
}

.app-aside {
  background-color: #f0f4f8;
  border-right: 1px solid #e4e7ed;
  transition: width 0.3s ease;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.sidebar-header {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-bottom: 1px solid #e4e7ed;
  font-weight: bold;
  font-size: 16px;
  color: #303133;
  flex-shrink: 0;
}

.sidebar-title-collapsed {
  font-size: 20px;
}

.sidebar-menu {
  border-right: none;
  background-color: transparent;
  overflow-y: auto;
  flex: 1;
}

.sidebar-menu .el-menu-item.is-active {
  background-color: #d9ecff !important;
}

.sidebar-menu .el-menu-item:hover {
  background-color: #e8f4fd;
}

.app-header {
  background-color: #fff;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  height: 60px;
}

.header-left {
  display: flex;
  align-items: center;
}

.collapse-btn {
  font-size: 20px;
  cursor: pointer;
  color: #606266;
}

.collapse-btn:hover {
  color: #409eff;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-name {
  font-size: 14px;
  color: #303133;
}

.app-main {
  background-color: #f0f2f5;
  padding: 20px;
  overflow-y: auto;
}

.app-breadcrumb {
  margin-bottom: 16px;
}
</style>
