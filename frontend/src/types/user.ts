/** 用户角色 */
export type UserRole = 'EMPLOYEE' | 'DEPT_LEADER' | 'IT_ADMIN'

/** 用户状态 */
export type UserStatus = 'ACTIVE' | 'RESIGNED'

/** 用户信息 */
export interface UserInfo {
  id: number
  username: string
  realName: string
  role: UserRole
  department: string
  email?: string
  phone?: string
  status: UserStatus
  createdAt: string
  updatedAt: string
}

/** 登录请求 */
export interface LoginRequest {
  username: string
  password: string
}

/** 登录响应 */
export interface LoginResponse {
  token: string
  userInfo: UserInfo
}

/** 注册请求 */
export interface RegisterRequest {
  username: string
  password: string
  realName: string
  role: UserRole
  department: string
  email?: string
  phone?: string
}
