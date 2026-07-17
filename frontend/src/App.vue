<template>
  <div id="app">
    <el-container>
      <el-header>
        <h1>企业资产管理系统</h1>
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
            <el-menu-item index="/repairs">
              <span>🔧 报修管理</span>
            </el-menu-item>
            <el-menu-item index="/statistics">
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
// App root component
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
  padding: 0 20px;
}

.el-header h1 {
  margin: 0;
  font-size: 20px;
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
