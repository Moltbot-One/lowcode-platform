import request from './request'
import type { DataModel, DataField, Result, PageResult } from '@/types'

export function getDataModelList(params: {
  page?: number
  pageSize?: number
  name?: string
  applicationId?: string
}): Promise<Result<PageResult<DataModel>>> {
  return request.get('/data-models', { params })
}

export function getDataModel(id: string): Promise<Result<DataModel>> {
  return request.get(`/data-models/${id}`)
}

export function createDataModel(data: Partial<DataModel>): Promise<Result<DataModel>> {
  return request.post('/data-models', data)
}

export function updateDataModel(id: string, data: Partial<DataModel>): Promise<Result<DataModel>> {
  return request.put(`/data-models/${id}`, data)
}

export function deleteDataModel(id: string): Promise<Result<null>> {
  return request.delete(`/data-models/${id}`)
}

export function publishDataModel(id: string): Promise<Result<null>> {
  return request.post(`/data-models/${id}/publish`)
}

export function getFields(modelId: string): Promise<Result<DataField[]>> {
  return request.get(`/data-models/${modelId}/fields`)
}

export function addField(modelId: string, data: Partial<DataField>): Promise<Result<DataField>> {
  return request.post(`/data-models/${modelId}/fields`, data)
}

export function updateField(modelId: string, id: string, data: Partial<DataField>): Promise<Result<DataField>> {
  return request.put(`/data-models/${modelId}/fields/${id}`, data)
}

export function deleteField(modelId: string, id: string): Promise<Result<null>> {
  return request.delete(`/data-models/${modelId}/fields/${id}`)
}
