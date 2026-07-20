import request from './request'

/** 远程搜索用户（按姓名或用户名模糊匹配） */
export function searchUsers(keyword: string) {
  return request.get('/api/auth/users/search', { params: { keyword } })
}

/** 获取所有活跃用户 */
export function getActiveUsers() {
  return request.get('/api/auth/users/active')
}
