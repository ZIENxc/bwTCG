/**
 * 用户状态管理：token、商家信息、登录/登出逻辑
 */
import { defineStore } from 'pinia'
import { ref } from 'vue'
import {
  login as loginApi,
  getMerchantInfo,
  logout as logoutApi,
  type LoginParams,
  type MerchantInfo
} from '@/api/auth'
import { getToken, setToken, removeToken } from '@/utils/auth'

export const useUserStore = defineStore('user', () => {
  // token 状态
  const token = ref<string>(getToken() || '')
  // 商家用户信息
  const userInfo = ref<MerchantInfo | null>(null)

  /**
   * 登录：调用接口换取 token 并持久化
   */
  async function login(params: LoginParams): Promise<void> {
    const res = await loginApi(params)
    token.value = res.token
    setToken(res.token)
  }

  /**
   * 拉取当前商家信息
   */
  async function fetchUserInfo(): Promise<MerchantInfo> {
    const info = await getMerchantInfo()
    userInfo.value = info
    return info
  }

  /**
   * 登出：清除本地状态并通知后端
   */
  async function logout(): Promise<void> {
    try {
      await logoutApi()
    } finally {
      // 即使后端调用失败也要清理本地状态
      resetState()
    }
  }

  /** 清除本地登录状态 */
  function resetState(): void {
    token.value = ''
    userInfo.value = null
    removeToken()
  }

  return {
    token,
    userInfo,
    login,
    fetchUserInfo,
    logout,
    resetState
  }
})
