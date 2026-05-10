import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login as loginApi, logout as logoutApi, getUserInfo as getUserInfoApi } from '@/api/auth'
import { getToken, setToken, removeToken, setRefreshToken, removeRefreshToken } from '@/utils'
import type { UserInfo, LoginRequest } from '@/types'
import router from '@/router'

export const useUserStore = defineStore('user', () => {
  const token = ref(getToken())
  const userInfo = ref<UserInfo | null>(null)
  const permissions = ref<string[]>([])
  const menus = ref<unknown[]>([])

  async function login(data: LoginRequest) {
    const res = await loginApi(data)
    token.value = res.data.accessToken
    setToken(res.data.accessToken)
    setRefreshToken(res.data.refreshToken)
  }

  async function getUserInfo() {
    const res = await getUserInfoApi()
    userInfo.value = res.data
    permissions.value = res.data.permissions || []
    menus.value = res.data.menus || []
  }

  async function logout() {
    try {
      await logoutApi()
    } finally {
      token.value = ''
      userInfo.value = null
      permissions.value = []
      menus.value = []
      removeToken()
      removeRefreshToken()
      router.push('/login')
    }
  }

  function resetState() {
    token.value = ''
    userInfo.value = null
    permissions.value = []
    menus.value = []
    removeToken()
    removeRefreshToken()
  }

  return {
    token,
    userInfo,
    permissions,
    menus,
    login,
    getUserInfo,
    logout,
    resetState,
  }
})
