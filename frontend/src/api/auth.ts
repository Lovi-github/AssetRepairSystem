import request from './request'
import type { LoginRequest, RegisterRequest, UserInfo } from '@/types/user'

export function login(data: LoginRequest) {
  return request.post('/api/auth/login', data)
}

export function register(data: RegisterRequest) {
  return request.post('/api/auth/register', data)
}

export function getCurrentUser() {
  return request.get('/api/auth/me')
}

export function resign() {
  return request.post('/api/auth/resign')
}

/** 搜索用户（按用户名或真实姓名模糊匹配） */
export function searchUsers(keyword?: string): Promise<{ code: number; data: UserInfo[]; message: string }> {
  return request.get('/api/auth/users/search', { params: keyword ? { keyword } : {} })
}

/** 获取所有活跃用户 */
export function getActiveUsers(): Promise<{ code: number; data: UserInfo[]; message: string }> {
  return request.get('/api/auth/users/active')
}
