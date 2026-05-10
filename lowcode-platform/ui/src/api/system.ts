import request from './request'
import type { UserInfo, Role, Menu, Tenant, Result, PageResult } from '@/types'

export function getUserList(params: {
  page?: number
  pageSize?: number
  username?: string
  nickname?: string
  status?: number
}): Promise<Result<PageResult<UserInfo>>> {
  return request.get('/system/users', { params })
}

export function getUser(id: string): Promise<Result<UserInfo>> {
  return request.get(`/system/users/${id}`)
}

export function createUser(data: Partial<UserInfo> & { password?: string }): Promise<Result<UserInfo>> {
  return request.post('/system/users', data)
}

export function updateUser(id: string, data: Partial<UserInfo>): Promise<Result<UserInfo>> {
  return request.put(`/system/users/${id}`, data)
}

export function deleteUser(id: string): Promise<Result<null>> {
  return request.delete(`/system/users/${id}`)
}

export function resetPassword(id: string, password: string): Promise<Result<null>> {
  return request.post(`/system/users/${id}/reset-password`, { password })
}

export function assignRoles(userId: string, roleIds: string[]): Promise<Result<null>> {
  return request.post(`/system/users/${userId}/roles`, { roleIds })
}

export function getRoleList(params: {
  page?: number
  pageSize?: number
  name?: string
}): Promise<Result<PageResult<Role>>> {
  return request.get('/system/roles', { params })
}

export function getRole(id: string): Promise<Result<Role>> {
  return request.get(`/system/roles/${id}`)
}

export function createRole(data: Partial<Role>): Promise<Result<Role>> {
  return request.post('/system/roles', data)
}

export function updateRole(id: string, data: Partial<Role>): Promise<Result<Role>> {
  return request.put(`/system/roles/${id}`, data)
}

export function deleteRole(id: string): Promise<Result<null>> {
  return request.delete(`/system/roles/${id}`)
}

export function getMenuTree(): Promise<Result<Menu[]>> {
  return request.get('/system/menus/tree')
}

export function createMenu(data: Partial<Menu>): Promise<Result<Menu>> {
  return request.post('/system/menus', data)
}

export function updateMenu(id: string, data: Partial<Menu>): Promise<Result<Menu>> {
  return request.put(`/system/menus/${id}`, data)
}

export function deleteMenu(id: string): Promise<Result<null>> {
  return request.delete(`/system/menus/${id}`)
}

export function getTenantList(params: {
  page?: number
  pageSize?: number
  name?: string
}): Promise<Result<PageResult<Tenant>>> {
  return request.get('/system/tenants', { params })
}

export function getTenant(id: string): Promise<Result<Tenant>> {
  return request.get(`/system/tenants/${id}`)
}

export function createTenant(data: Partial<Tenant>): Promise<Result<Tenant>> {
  return request.post('/system/tenants', data)
}

export function updateTenant(id: string, data: Partial<Tenant>): Promise<Result<Tenant>> {
  return request.put(`/system/tenants/${id}`, data)
}

export function deleteTenant(id: string): Promise<Result<null>> {
  return request.delete(`/system/tenants/${id}`)
}
