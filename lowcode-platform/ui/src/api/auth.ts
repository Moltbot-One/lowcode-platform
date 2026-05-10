import request from './request'
import type { LoginRequest, LoginResponse, Result, UserInfo } from '@/types'

export function login(data: LoginRequest): Promise<Result<LoginResponse>> {
  return request.post('/auth/login', data)
}

export function logout(): Promise<Result<null>> {
  return request.post('/auth/logout')
}

export function refreshToken(refreshToken: string): Promise<Result<LoginResponse>> {
  return request.post('/auth/refresh', { refreshToken })
}

export function getUserInfo(): Promise<Result<UserInfo>> {
  return request.get('/auth/user-info')
}
