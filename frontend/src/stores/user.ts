import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { UserInfo, LoginRequest } from '@/types/user'
import { login as loginApi, getCurrentUser } from '@/api/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref<string>(localStorage.getItem('token') || '')
  const userInfo = ref<UserInfo | null>(
    JSON.parse(localStorage.getItem('userInfo') || 'null')
  )

  const isLoggedIn = computed(() => !!token.value)
  const isITAdmin = computed(() => userInfo.value?.role === 'IT_ADMIN')
  const isDeptLeader = computed(() => userInfo.value?.role === 'DEPT_LEADER')
  const isITDepartmentMember = computed(() => userInfo.value?.department === '信息部')
  const canApproveApplications = computed(
    () => isDeptLeader.value || isITAdmin.value || isITDepartmentMember.value
  )
  const isEmployee = computed(() => userInfo.value?.role === 'EMPLOYEE')

  async function login(credentials: LoginRequest): Promise<void> {
    const res = await loginApi(credentials) as any
    const responseData = res.data || res
    token.value = responseData.token
    userInfo.value = responseData.user || responseData.userInfo
    localStorage.setItem('token', token.value)
    localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
  }

  async function fetchUserInfo(): Promise<void> {
    const res = await getCurrentUser() as any
    userInfo.value = res.data || res
    localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
  }

  function logout() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }

  return {
    token,
    userInfo,
    isLoggedIn,
    isITAdmin,
    isDeptLeader,
    isITDepartmentMember,
    canApproveApplications,
    isEmployee,
    login,
    fetchUserInfo,
    logout,
  }
})
