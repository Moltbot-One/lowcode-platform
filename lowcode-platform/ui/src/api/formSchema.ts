import request from './request'
import type { FormSchema, Result, PageResult } from '@/types'

export function getFormSchemaList(params: {
  page?: number
  pageSize?: number
  name?: string
  applicationId?: string
}): Promise<Result<PageResult<FormSchema>>> {
  return request.get('/form-schemas', { params })
}

export function getFormSchema(id: string): Promise<Result<FormSchema>> {
  return request.get(`/form-schemas/${id}`)
}

export function createFormSchema(data: Partial<FormSchema>): Promise<Result<FormSchema>> {
  return request.post('/form-schemas', data)
}

export function updateFormSchema(id: string, data: Partial<FormSchema>): Promise<Result<FormSchema>> {
  return request.put(`/form-schemas/${id}`, data)
}

export function deleteFormSchema(id: string): Promise<Result<null>> {
  return request.delete(`/form-schemas/${id}`)
}

export function publishFormSchema(id: string): Promise<Result<null>> {
  return request.post(`/form-schemas/${id}/publish`)
}
