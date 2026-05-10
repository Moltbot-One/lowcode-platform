import request from './request'
import type { Dashboard, Chart, Result, PageResult } from '@/types'

export function getDashboardList(params: {
  page?: number
  pageSize?: number
  name?: string
}): Promise<Result<PageResult<Dashboard>>> {
  return request.get('/dashboards', { params })
}

export function getDashboard(id: string): Promise<Result<Dashboard>> {
  return request.get(`/dashboards/${id}`)
}

export function createDashboard(data: Partial<Dashboard>): Promise<Result<Dashboard>> {
  return request.post('/dashboards', data)
}

export function updateDashboard(id: string, data: Partial<Dashboard>): Promise<Result<Dashboard>> {
  return request.put(`/dashboards/${id}`, data)
}

export function deleteDashboard(id: string): Promise<Result<null>> {
  return request.delete(`/dashboards/${id}`)
}

export function getChartData(chartId: string, params?: Record<string, unknown>): Promise<Result<unknown>> {
  return request.get(`/charts/${chartId}/data`, { params })
}

export function createChart(data: Partial<Chart>): Promise<Result<Chart>> {
  return request.post('/charts', data)
}

export function updateChart(id: string, data: Partial<Chart>): Promise<Result<Chart>> {
  return request.put(`/charts/${id}`, data)
}

export function deleteChart(id: string): Promise<Result<null>> {
  return request.delete(`/charts/${id}`)
}
