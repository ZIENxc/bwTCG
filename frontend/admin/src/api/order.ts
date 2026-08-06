/**
 * 订单管理 API：订单列表、发货、退款审批
 */
import { request, type PageQuery, type PageResult } from './request'

/** 订单状态枚举 */
export enum OrderStatus {
  PENDING_PAY = 0,
  PAID = 1,
  PENDING_SHIP = 2,
  SHIPPED = 3,
  COMPLETED = 4,
  CANCELED = 5,
  REFUNDING = 6,
  REFUNDED = 7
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
  id: number
  orderNo: string
  userId: number
  nickname?: string
  items: OrderItem[]
  totalAmount: number
  actualAmount: number
  status: number
  receiver?: string
  phone?: string
  address?: string
  trackingNo?: string
  remark?: string
  createdAt: number
  paidAt?: number
  shippedAt?: number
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
export function getOrderDetail(id: number) {
  return request<Order>({
    url: `/merchant/order/${id}`,
    method: 'get'
  })
}

/** 订单发货 */
export function shipOrder(id: number, data: ShipParams) {
  return request<void>({
    url: `/merchant/order/${id}/ship`,
    method: 'put',
    data
  })
}

/** 同意退款 */
export function approveRefund(id: number) {
  return request<void>({
    url: `/merchant/order/${id}/refund/approve`,
    method: 'put'
  })
}

/** 拒绝退款 */
export function rejectRefund(id: number, reason: string) {
  return request<void>({
    url: `/merchant/order/${id}/refund/reject`,
    method: 'put',
    data: { reason }
  })
}
