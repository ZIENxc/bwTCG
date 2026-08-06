/**
 * 格式化工具：时间、价格、状态等通用格式化方法
 */
import dayjs from 'dayjs'

/** 默认日期时间格式 */
const DATETIME_FORMAT = 'YYYY-MM-DD HH:mm:ss'
const DATE_FORMAT = 'YYYY-MM-DD'

/**
 * 格式化时间戳为日期时间字符串
 * @param timestamp 毫秒时间戳
 * @param format 格式模板
 */
export function formatDateTime(
  timestamp: number | string | undefined | null,
  format: string = DATETIME_FORMAT
): string {
  if (!timestamp) return '-'
  return dayjs(Number(timestamp) || timestamp).format(format)
}

/** 格式化为日期（不含时分秒） */
export function formatDate(timestamp: number | string | undefined | null): string {
  return formatDateTime(timestamp, DATE_FORMAT)
}

/**
 * 价格格式化：分 -> 元
 * 后端金额单位为分，前端展示为元，保留两位小数
 */
export function formatPrice(cents: number | undefined | null): string {
  if (cents === undefined || cents === null) return '0.00'
  return (cents / 100).toFixed(2)
}

/**
 * 元转分：表单输入元 -> 提交给后端的分
 */
export function yuanToFen(yuan: number | string): number {
  const num = typeof yuan === 'string' ? parseFloat(yuan) : yuan
  if (isNaN(num)) return 0
  return Math.round(num * 100)
}

/**
 * 数字千分位格式化
 */
export function formatNumber(num: number | undefined | null): string {
  if (num === undefined || num === null) return '0'
  return num.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ',')
}

/**
 * 订单状态文案映射
 */
export const ORDER_STATUS_TEXT: Record<number, string> = {
  0: '待付款',
  1: '已付款',
  2: '待发货',
  3: '已发货',
  4: '已完成',
  5: '已取消',
  6: '退款中',
  7: '已退款'
}

/** 订单状态标签类型 */
export const ORDER_STATUS_TYPE: Record<number, string> = {
  0: 'info',
  1: 'warning',
  2: 'warning',
  3: 'primary',
  4: 'success',
  5: 'info',
  6: 'danger',
  7: 'danger'
}

/**
 * 活动状态文案映射
 */
export const ACTIVITY_STATUS_TEXT: Record<number, string> = {
  0: '草稿',
  1: '报名中',
  2: '进行中',
  3: '已结束',
  4: '已取消'
}

export const ACTIVITY_STATUS_TYPE: Record<number, string> = {
  0: 'info',
  1: 'success',
  2: 'warning',
  3: 'info',
  4: 'danger'
}

/**
 * 商品上下架状态
 */
export const PRODUCT_STATUS_TEXT: Record<number, string> = {
  0: '下架',
  1: '上架'
}

/**
 * 通用状态标签渲染
 */
export function getStatusText(map: Record<number, string>, status: number): string {
  return map[status] ?? '未知'
}
