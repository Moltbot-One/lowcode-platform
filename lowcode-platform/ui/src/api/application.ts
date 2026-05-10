import request from './request'
import type { Application, Page, Result, PageResult } from '@/types'

export function getApplicationList(params: {
  page?: number
  pageSize?: number
  name?: string
  status?: string
}): Promise<Result<PageResult<Application>>> {
  return request.get('/applications', { params })
}

export function getApplication(id: string): Promise<Result<Application>> {
  return request.get(`/applications/${id}`)
}

export function createApplication(data: Partial<Application>): Promise<Result<Application>> {
  return request.post('/applications', data)
}

export function updateApplication(id: string, data: Partial<Application>): Promise<Result<Application>> {
  return request.put(`/applications/${id}`, data)
}

export function deleteApplication(id: string): Promise<Result<null>> {
  return request.delete(`/applications/${id}`)
}

export function publishApplication(id: string): Promise<Result<null>> {
  return request.post(`/applications/${id}/publish`)
}

export function stopApplication(id: string): Promise<Result<null>> {
  return request.post(`/applications/${id}/stop`)
}

export function getPages(applicationId: string): Promise<Result<Page[]>> {
  return request.get(`/applications/${applicationId}/pages`)
}

export function createPage(applicationId: string, data: Partial<Page>): Promise<Result<Page>> {
  return request.post(`/applications/${applicationId}/pages`, data)
}

export function updatePage(applicationId: string, id: string, data: Partial<Page>): Promise<Result<Page>> {
  return request.put(`/applications/${applicationId}/pages/${id}`, data)
}

export function deletePage(applicationId: string, id: string): Promise<Result<null>> {
  return request.delete(`/applications/${applicationId}/pages/${id}`)
}
