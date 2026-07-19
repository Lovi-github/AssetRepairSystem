import request from './request'
import type { ReplacementCreateForm } from '@/types/replacement'

export function createReplacement(data: ReplacementCreateForm) {
  return request.post('/api/replacements', data)
}

export function getReplacementHistory(assetId: number) {
  return request.get(`/api/replacements/${assetId}`)
}
