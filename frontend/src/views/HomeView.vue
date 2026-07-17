<template>
  <div class="home">
    <h2>欢迎使用企业资产管理系统</h2>
    <el-row :gutter="20" style="margin-top: 30px">
      <el-col :span="6" v-for="card in statCards" :key="card.label">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-number">{{ card.value }}</div>
            <div class="stat-label">{{ card.label }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

const statCards = ref([
  { label: '资产总数', value: 0 },
  { label: '已领用', value: 0 },
  { label: '待维修', value: 0 },
  { label: '已报废', value: 0 },
])
</script>

<style scoped>
.home h2 {
  margin-bottom: 10px;
}
.stat-card {
  text-align: center;
  padding: 20px 0;
}
.stat-number {
  font-size: 32px;
  font-weight: bold;
  color: #409eff;
}
.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 8px;
}
</style>
