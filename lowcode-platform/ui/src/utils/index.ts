import dayjs from 'dayjs'

export function formatDate(date: string | Date, format = 'YYYY-MM-DD HH:mm:ss'): string {
  if (!date) return ''
  return dayjs(date).format(format)
}

export function formatNumber(num: number, decimals = 2): string {
  if (num === undefined || num === null) return '0'
  return num.toLocaleString('zh-CN', {
    minimumFractionDigits: 0,
    maximumFractionDigits: decimals,
  })
}

export function deepClone<T>(obj: T): T {
  return JSON.parse(JSON.stringify(obj))
}

export function generateId(): string {
  return Date.now().toString(36) + Math.random().toString(36).substring(2, 9)
}

export function getToken(): string {
  return localStorage.getItem('token') || ''
}

export function setToken(token: string): void {
  localStorage.setItem('token', token)
}

export function removeToken(): void {
  localStorage.removeItem('token')
}

export function getRefreshToken(): string {
  return localStorage.getItem('refreshToken') || ''
}

export function setRefreshToken(token: string): void {
  localStorage.setItem('refreshToken', token)
}

export function removeRefreshToken(): void {
  localStorage.removeItem('refreshToken')
}
