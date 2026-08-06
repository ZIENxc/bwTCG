/**
 * 兑换管理 API：积分兑换商品 CRUD、上下架
 */
import { request, type PageQuery, type PageResult } from './request'

/** 兑换商品实体 */
export interface ExchangeProduct {
  id: number
  name: string
  coverImage?: string
  description?: string
  pointsCost: number
  stock: number
  exchangedCount: number
  status: number // 0 下架 1 上架
  createdAt: number
}

/** 兑换商品表单 */
export interface ExchangeForm {
  id?: number
  name: string
  coverImage?: string
  description?: string
  pointsCost: number
  stock: number
}

/** 查询兑换商品列表 */
export function getExchangeList(params: PageQuery) {
  return request<PageResult<ExchangeProduct>>({
    url: '/merchant/exchange/list',
    method: 'get',
    params
  })
}

/** 创建兑换商品 */
export function createExchangeProduct(data: ExchangeForm) {
  return request<number>({
    url: '/merchant/exchange',
    method: 'post',
    data
  })
}

/** 更新兑换商品 */
export function updateExchangeProduct(id: number, data: ExchangeForm) {
  return request<void>({
    url: `/merchant/exchange/${id}`,
    method: 'put',
    data
  })
}

/** 删除兑换商品 */
export function deleteExchangeProduct(id: number) {
  return request<void>({
    url: `/merchant/exchange/${id}`,
    method: 'delete'
  })
}

/** 上下架兑换商品 */
export function toggleExchangeStatus(id: number, status: number) {
  return request<void>({
    url: `/merchant/exchange/${id}/status`,
    method: 'put',
    data: { status }
  })
}
