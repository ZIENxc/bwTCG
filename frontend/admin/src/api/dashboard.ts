/**
 * 数据概览 API：商家首页统计
 */
import { request } from './request'

/** 概览统计数据 */
export interface DashboardStats {
  todayEnrollments: number
  pendingShipOrders: number
  weekActivities: number
  todaySales: number
  totalProducts: number
  totalMembers: number
  refundingOrders: number
  weekCheckins: number
}

/** 趋势数据点 */
export interface TrendPoint {
  date: string
  value: number
}

/** 获取概览统计 */
export function getDashboardStats() {
  return request<DashboardStats>({
    url: '/merchant/dashboard/stats',
    method: 'get'
  })
}

/** 获取近 7 天报名趋势 */
export function getEnrollmentTrend() {
  return request<TrendPoint[]>({
    url: '/merchant/dashboard/enrollment-trend',
    method: 'get'
  })
}

/** 获取近 7 天销售趋势 */
export function getSalesTrend() {
  return request<TrendPoint[]>({
    url: '/merchant/dashboard/sales-trend',
    method: 'get'
  })
}
