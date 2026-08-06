/**
 * 认证相关 API：商家登录、获取当前用户信息、登出
 */
import { request } from './request'

/** 登录请求参数 */
export interface LoginParams {
  username: string
  password: string
}

/** 登录返回数据 */
export interface LoginResult {
  token: string
  merchantId: number
  username: string
  shopName?: string
}

/** 商家用户信息 */
export interface MerchantInfo {
  id: number
  username: string
  shopName: string
  avatar?: string
  phone?: string
  email?: string
}

/** 商家登录 */
export function login(data: LoginParams) {
  return request<LoginResult>({
    url: '/merchant/login',
    method: 'post',
    data
  })
}

/** 获取当前登录商家信息 */
export function getMerchantInfo() {
  return request<MerchantInfo>({
    url: '/merchant/info',
    method: 'get'
  })
}

/** 退出登录 */
export function logout() {
  return request<void>({
    url: '/merchant/logout',
    method: 'post'
  })
}

/** 修改密码 */
export function changePassword(data: { oldPassword: string; newPassword: string }) {
  return request<void>({
    url: '/merchant/password',
    method: 'put',
    data
  })
}
