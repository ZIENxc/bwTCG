/**
 * 订单管理 API：订单列表、发货、退款审批
 */
import { request, type PageQuery, type PageResult } from './request'

/** 订单状态枚举 */
export enum OrderStatus {
  CANCELED = 0,
  PENDING_PAY = 1,
  PENDING_SHIP = 2,
  SHIPPED = 3,
  COMPLETED = 4
}

/** 订单查询参数 */
export interface OrderQuery extends PageQuery {
  status?: number
  orderNo?: string
  startTime?: number
  endTime?: number
}

/** 订单商品项 */
export interface OrderItem {
  productId: number
  productName: string
  coverImage?: string
  spec?: string
  price: number
  quantity: number
}

/** 订单实体 */
export interface Order {
  id: string
  orderNo: string
  userId: string
  nickname?: string
  items: OrderItem[]
  totalAmount: number
  actualAmount: number
  status: number
  refundStatus: number
  receiver?: string
  phone?: string
  addressText?: string
  trackingNo?: string
  remark?: string
  createdAt: string
  paidAt?: string
  shippedAt?: string
}

/** 发货参数 */
export interface ShipParams {
  trackingNo: string
  company?: string
}

/** 分页查询订单列表 */
export function getOrderList(params: OrderQuery) {
  return request<PageResult<Order>>({
    url: '/merchant/order/list',
    method: 'get',
    params
  })
}

/** 获取订单详情 */
export function getOrderDetail(id: string) {
  return request<Order>({
    url: `/merchant/order/${id}`,
    method: 'get'
  })
}

/** 订单发货 */
export function shipOrder(id: string, data: ShipParams) {
  return request<void>({
    url: `/merchant/order/${id}/ship`,
    method: 'put',
    data
  })
}

/** 同意退款 */
export function approveRefund(id: string) {
  return request<void>({
    url: `/merchant/order/${id}/refund/approve`,
    method: 'put'
  })
}

/** 拒绝退款 */
export function rejectRefund(id: string, reason: string) {
  return request<void>({
    url: `/merchant/order/${id}/refund/reject`,
    method: 'put',
    data: { reason }
  })
}
