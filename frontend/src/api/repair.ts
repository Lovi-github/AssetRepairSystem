import request from './request'
import type { RepairCreateForm } from '@/types/repair'
import type { PageParams } from '@/types/common'

export function createRepair(data: RepairCreateForm) {
  return request.post('/api/repairs', data)
}

export function getRepairList(params: PageParams & {
  assetCode?: string
  repairPerson?: string
  startDate?: string
  endDate?: string
}) {
  return request.get('/api/repairs/list', { params })
}

export function getRepairHistory(assetId: number) {
  return request.get(`/api/repairs/${assetId}`)
}
