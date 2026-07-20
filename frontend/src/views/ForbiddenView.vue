<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()

const goHome = () => {
  router.push('/')
}
</script>

<template>
  <div class="forbidden-container">
    <el-card class="forbidden-card" shadow="always">
      <div class="forbidden-content">
        <div class="error-code">403</div>
        <div class="error-icon">&#128274;</div>
        <p class="error-message">抱歉，您没有权限访问此页面</p>
        <el-button type="primary" size="large" @click="goHome">
          返回首页
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<style scoped>
.forbidden-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background-color: #f0f4f8;
}

.forbidden-card {
  width: 480px;
}

.forbidden-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 40px 20px;
}

.error-code {
  font-size: 96px;
  font-weight: 700;
  color: #e6a23c;
  line-height: 1;
  margin-bottom: 8px;
}

.error-icon {
  font-size: 48px;
  margin-bottom: 16px;
}

.error-message {
  font-size: 16px;
  color: #606266;
  margin: 0 0 24px;
  text-align: center;
}
</style>
