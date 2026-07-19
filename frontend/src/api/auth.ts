import request from './request'
import type { LoginRequest, RegisterRequest } from '@/types/user'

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
