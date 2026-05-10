import request from './request'
import type { ProcessDefinition, ProcessInstance, ProcessTask, Result, PageResult } from '@/types'

export function getProcessDefinitions(params: {
  page?: number
  pageSize?: number
  name?: string
  applicationId?: string
}): Promise<Result<PageResult<ProcessDefinition>>> {
  return request.get('/process/definitions', { params })
}

export function getProcessDefinition(id: string): Promise<Result<ProcessDefinition>> {
  return request.get(`/process/definitions/${id}`)
}

export function createProcessDefinition(data: Partial<ProcessDefinition>): Promise<Result<ProcessDefinition>> {
  return request.post('/process/definitions', data)
}

export function updateProcessDefinition(id: string, data: Partial<ProcessDefinition>): Promise<Result<ProcessDefinition>> {
  return request.put(`/process/definitions/${id}`, data)
}

export function deleteProcessDefinition(id: string): Promise<Result<null>> {
  return request.delete(`/process/definitions/${id}`)
}

export function publishProcessDefinition(id: string): Promise<Result<null>> {
  return request.post(`/process/definitions/${id}/publish`)
}

export function getProcessInstances(params: {
  page?: number
  pageSize?: number
  status?: string
}): Promise<Result<PageResult<ProcessInstance>>> {
  return request.get('/process/instances', { params })
}

export function getProcessTasks(params: {
  page?: number
  pageSize?: number
  assignee?: string
  status?: string
}): Promise<Result<PageResult<ProcessTask>>> {
  return request.get('/process/tasks', { params })
}

export function completeTask(taskId: string, data?: Record<string, unknown>): Promise<Result<null>> {
  return request.post(`/process/tasks/${taskId}/complete`, data)
}
