import request from './request'
import type { InventoryCreateForm, InventoryUpdateForm } from '@/types/inventory'
import type { PageParams } from '@/types/common'

export function getInventoryList(params: PageParams & {
  componentType?: string
  keyword?: string
  source?: string
}) {
  return request.get('/api/inventory', { params })
}

export function createInventoryItem(data: InventoryCreateForm) {
  return request.post('/api/inventory', data)
}

export function updateInventoryItem(id: number, data: InventoryUpdateForm) {
  return request.put(`/api/inventory/${id}`, data)
}

export function getInventoryTransactions(id: number) {
  return request.get(`/api/inventory/${id}/transactions`)
}
