import request from './request'
import type { AssetForm } from '@/types/asset'
import type { PageParams } from '@/types/common'

export function getAssetList(params: PageParams & {
  keyword?: string
  assetType?: string
  status?: string
  department?: string
  warrantyExpiring?: boolean
}) {
  return request.get('/api/assets', { params })
}

export function getAssetDetail(id: number) {
  return request.get(`/api/assets/${id}`)
}

export function createAsset(data: AssetForm) {
  return request.post('/api/assets', data)
}

export function updateAsset(id: number, data: Partial<AssetForm>) {
  return request.put(`/api/assets/${id}`, data)
}

export function deleteAsset(id: number) {
  return request.delete(`/api/assets/${id}`)
}
