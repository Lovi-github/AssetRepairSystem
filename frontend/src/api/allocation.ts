import request from './request'
import type { AssignForm, ReturnForm } from '@/types/allocation'

export function assignAsset(data: AssignForm) {
  return request.post('/api/allocations/assign', data)
}

export function returnAsset(data: ReturnForm) {
  return request.post('/api/allocations/return', data)
}

export function getPendingReclaims() {
  return request.get('/api/allocations/pending')
}

export function confirmReclaim(id: number) {
  return request.put(`/api/allocations/${id}/confirm-reclaim`)
}

export function getAllocationHistory(assetId: number) {
  return request.get(`/api/allocations/history/${assetId}`)
}
