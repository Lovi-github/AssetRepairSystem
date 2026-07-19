import request from './request'

export function getChangeHistory(assetId: number) {
  return request.get(`/api/history/${assetId}`)
}
