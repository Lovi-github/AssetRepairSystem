import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/LoginView.vue'),
    meta: { title: '登录', public: true },
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/RegisterView.vue'),
    meta: { title: '注册', public: true },
  },
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/HomeView.vue'),
    meta: { title: '首页工作台', requiresAuth: true },
  },
  {
    path: '/assets',
    name: 'AssetList',
    component: () => import('@/views/AssetListView.vue'),
    meta: { title: '资产台账', requiresAuth: true },
  },
  {
    path: '/assets/new',
    name: 'AssetCreate',
    component: () => import('@/views/AssetFormView.vue'),
    meta: { title: '新增资产', requiresAuth: true, roles: ['IT_ADMIN'] },
  },
  {
    path: '/assets/:id',
    name: 'AssetDetail',
    component: () => import('@/views/AssetDetailView.vue'),
    meta: { title: '资产详情', requiresAuth: true },
    props: true,
  },
  {
    path: '/assets/:id/edit',
    name: 'AssetEdit',
    component: () => import('@/views/AssetFormView.vue'),
    meta: { title: '编辑资产', requiresAuth: true, roles: ['IT_ADMIN'] },
    props: true,
  },
  {
    path: '/applications',
    name: 'ApplicationList',
    component: () => import('@/views/ApplicationListView.vue'),
    meta: { title: '领用申请', requiresAuth: true },
  },
  {
    path: '/applications/new',
    name: 'ApplicationCreate',
    component: () => import('@/views/ApplicationFormView.vue'),
    meta: { title: '提交申请', requiresAuth: true, roles: ['EMPLOYEE', 'DEPT_LEADER', 'IT_ADMIN'] },
  },
  {
    path: '/allocations',
    name: 'Allocation',
    component: () => import('@/views/AllocationView.vue'),
    meta: { title: '发放与归还', requiresAuth: true, roles: ['IT_ADMIN'] },
  },
  {
    path: '/replacements',
    name: 'Replacement',
    component: () => import('@/views/ReplacementView.vue'),
    meta: { title: '部件替换', requiresAuth: true, roles: ['IT_ADMIN'] },
  },
  {
    path: '/repairs',
    name: 'RepairList',
    component: () => import('@/views/RepairListView.vue'),
    meta: { title: '维修记录', requiresAuth: true, roles: ['IT_ADMIN'] },
  },
  {
    path: '/repairs/new',
    name: 'RepairCreate',
    component: () => import('@/views/RepairFormView.vue'),
    meta: { title: '新增维修', requiresAuth: true, roles: ['IT_ADMIN'] },
  },
  {
    path: '/inventory',
    name: 'Inventory',
    component: () => import('@/views/InventoryView.vue'),
    meta: { title: '零部件库存', requiresAuth: true, roles: ['IT_ADMIN'] },
  },
  {
    path: '/statistics',
    name: 'Statistics',
    component: () => import('@/views/StatisticsView.vue'),
    meta: { title: '统计看板', requiresAuth: true, roles: ['IT_ADMIN'] },
  },
  {
    path: '/403',
    name: 'Forbidden',
    component: () => import('@/views/ForbiddenView.vue'),
    meta: { title: '无权限', requiresAuth: true },
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/',
  },
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
})

// 路由守卫
router.beforeEach((to, _from, next) => {
  const token = localStorage.getItem('token')
  const userInfo = JSON.parse(localStorage.getItem('userInfo') || 'null')

  // 设置页面标题
  if (to.meta?.title) {
    document.title = to.meta.title as string
  }

  // 公开页面直接放行
  if (to.meta.public) {
    if (token && (to.path === '/login' || to.path === '/register')) {
      return next('/')
    }
    return next()
  }

  // 需要认证的页面
  if (!token) {
    return next('/login')
  }

  // 角色权限检查 — IT_ADMIN 是最高权限，可访问所有页面
  if (to.meta.roles && Array.isArray(to.meta.roles)) {
    const userRole = userInfo?.role
    if (userRole && userRole !== 'IT_ADMIN' && !(to.meta.roles as string[]).includes(userRole)) {
      return next('/403')
    }
  }

  next()
})

export default router
