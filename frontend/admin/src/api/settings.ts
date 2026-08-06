/**
 * 商家设置 API：店铺信息维护
 */
import { request } from './request'

/** 店铺信息 */
export interface ShopInfo {
  shopName: string
  logo?: string
  phone?: string
  email?: string
  address?: string
  introduction?: string
  businessHours?: string
}

/** 获取店铺信息 */
export function getShopInfo() {
  return request<ShopInfo>({
    url: '/merchant/shop/info',
    method: 'get'
  })
}

/** 更新店铺信息 */
export function updateShopInfo(data: ShopInfo) {
  return request<void>({
    url: '/merchant/shop/info',
    method: 'put',
    data
  })
}

/** 获取 COS 临时上传凭证 */
export function getCosCredential() {
  return request<{
    tmpSecretId: string
    tmpSecretKey: string
    sessionToken: string
    startTime: number
    expiredTime: number
  }>({
    url: '/merchant/upload/cos-credential',
    method: 'get'
  })
}
