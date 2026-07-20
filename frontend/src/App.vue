<template>
  <div id="app">
    <!-- 公开页面（登录、注册）: 纯净渲染，无布局 -->
    <router-view v-if="isPublicRoute" />

    <!-- 需要认证的页面: 带管理后台布局 -->
    <el-container v-else>
      <el-header>
        <h1>企业资产管理系统</h1>
        <div class="header-right">
          <span class="user-name">{{ userStore.userInfo?.realName || '用户' }}</span>
          <el-button text size="small" @click="handleLogout">退出登录</el-button>
        </div>
      </el-header>
      <el-container>
        <el-aside width="200px">
          <el-menu router :default-active="$route.path" mode="vertical">
            <el-menu-item index="/">
              <span>🏠 首页</span>
            </el-menu-item>
            <el-menu-item index="/assets">
              <span>📦 资产管理</span>
            </el-menu-item>
            <el-menu-item index="/applications">
              <span>📋 领用申请</span>
            </el-menu-item>
            <el-menu-item index="/allocations" v-if="userStore.isITAdmin">
              <span>📤 发放与归还</span>
            </el-menu-item>
            <el-menu-item index="/replacements" v-if="userStore.isITAdmin">
              <span>🔄 部件替换</span>
            </el-menu-item>
            <el-menu-item index="/repairs" v-if="userStore.isITAdmin">
              <span>🔧 维修记录</span>
            </el-menu-item>
            <el-menu-item index="/inventory" v-if="userStore.isITAdmin">
              <span>📦 零部件库存</span>
            </el-menu-item>
            <el-menu-item index="/statistics" v-if="userStore.isITAdmin">
              <span>📊 数据统计</span>
            </el-menu-item>
          </el-menu>
        </el-aside>
        <el-main>
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

// 公开路由不显示管理后台布局
const isPublicRoute = computed(() => {
  return route.meta?.public === true
})

function handleLogout() {
  localStorage.removeItem('token')
  localStorage.removeItem('userInfo')
  router.push('/login')
}
</script>

<style scoped>
#app {
  height: 100vh;
}

.el-header {
  background-color: #409eff;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
}

.el-header h1 {
  margin: 0;
  font-size: 20px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-name {
  font-size: 14px;
}

.el-aside {
  background-color: #f5f7fa;
  border-right: 1px solid #e4e7ed;
}

.el-main {
  background-color: #f0f2f5;
  padding: 20px;
}
</style>
