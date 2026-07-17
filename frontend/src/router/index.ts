import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/HomeView.vue'),
    meta: { title: '首页' },
  },
  {
    path: '/assets',
    name: 'AssetList',
    component: () => import('@/views/AssetListView.vue'),
    meta: { title: '资产管理' },
  },
  {
    path: '/repairs',
    name: 'RepairList',
    component: () => import('@/views/RepairListView.vue'),
    meta: { title: '报修管理' },
  },
  {
    path: '/statistics',
    name: 'Statistics',
    component: () => import('@/views/StatisticsView.vue'),
    meta: { title: '数据统计' },
  },
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
})

export default router
