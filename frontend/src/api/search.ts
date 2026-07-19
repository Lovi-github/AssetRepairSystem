import request from './request'
import type { PageParams } from '@/types/common'

export function searchAssets(params: PageParams & {
  keyword?: string
  minWarranty?: string
  registeredStart?: string
  registeredEnd?: string
}) {
  return request.get('/api/search/assets', { params })
}
