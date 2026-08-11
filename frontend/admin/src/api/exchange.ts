/**
 * 兑换管理 API：积分兑换商品 CRUD、上下架
 */
import { request, type PageQuery, type PageResult } from './request'

/** 兑换商品实体 */
export interface ExchangeProduct {
  id: string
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
  id?: string
  name: string
  coverImage?: string
  description?: string
  pointsCost: number
  stock: number
}

/** 积分兑换订单 */
export interface ExchangeOrder {
  id: string
  exchangeNo: string
  nickname?: string
  productName: string
  productImage?: string
  pointsCost: number
  quantity: number
  status: number
  receiver?: string
  phone?: string
  addressText?: string
  remark?: string
  createdAt: string
}

export interface ExchangeOrderQuery extends PageQuery {
  status?: number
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
  return request<string>({
    url: '/merchant/exchange',
    method: 'post',
    data
  })
}

/** 更新兑换商品 */
export function updateExchangeProduct(id: string, data: ExchangeForm) {
  return request<void>({
    url: `/merchant/exchange/${id}`,
    method: 'put',
    data
  })
}

/** 删除兑换商品 */
export function deleteExchangeProduct(id: string) {
  return request<void>({
    url: `/merchant/exchange/${id}`,
    method: 'delete'
  })
}

/** 上下架兑换商品 */
export function toggleExchangeStatus(id: string, status: number) {
  return request<void>({
    url: `/merchant/exchange/${id}/status`,
    method: 'put',
    data: { status }
  })
}

/** 查询积分兑换订单 */
export function getExchangeOrders(params: ExchangeOrderQuery) {
  return request<PageResult<ExchangeOrder>>({
    url: '/merchant/exchange/orders',
    method: 'get',
    params
  })
}

/** 兑换订单发货 */
export function shipExchangeOrder(id: string) {
  return request<void>({
    url: `/merchant/exchange/orders/${id}/ship`,
    method: 'put'
  })
}
