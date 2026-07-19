import request from './request'
import type { PageParams } from '@/types/common'
import type { ApplicationCreateForm, ApproveForm } from '@/types/application'

export function createApplication(data: ApplicationCreateForm) {
  return request.post('/api/applications', data)
}

export function getMyApplications(params: PageParams & { status?: string }) {
  return request.get('/api/applications/my', { params })
}

export function getPendingApplications(params: PageParams) {
  return request.get('/api/applications/pending', { params })
}

export function approveApplication(id: number, data: ApproveForm) {
  return request.put(`/api/applications/${id}/approve`, data)
}

export function executeApplication(id: number, data: { assetId: number }) {
  return request.put(`/api/applications/${id}/execute`, data)
}
