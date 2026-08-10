/**
 * 奖品管理 API
 */
import { request, type PageQuery, type PageResult } from '../request'

/** 奖品等级映射 */
export const PRIZE_LEVEL_MAP: Record<number, string> = {
  1: '特等奖',
  2: '一等奖',
  3: '二等奖',
  4: '三等奖',
  5: '参与奖'
}

/** 奖品实体 */
export interface Prize {
  id?: string
  merchantId?: string
  name: string
  image?: string
  description?: string
  stock: number
  winRate?: number
  level: number
  sortOrder?: number
  status: number
  createdAt?: string
  updatedAt?: string
}

/** 奖品查询参数 */
export interface PrizeQuery extends PageQuery {
  name?: string
  level?: number
  status?: number
}

/** 奖品表单（创建/编辑） */
export interface PrizeForm {
  id?: string
  name: string
  image?: string
  description?: string
  stock: number
  winRate?: number
  level: number
  sortOrder?: number
  status: number
}

/** 查询奖品列表 */
export function listPrize(params: PrizeQuery) {
  return request<PageResult<Prize>>({
    url: '/merchant/lottery/prizes',
    method: 'get',
    params
  })
}

/** 查询奖品详情 */
export function getPrize(id: string) {
  return request<Prize>({
    url: `/merchant/lottery/prizes/${id}`,
    method: 'get'
  })
}

/** 新增奖品 */
export function addPrize(data: PrizeForm) {
  return request<Prize>({
    url: '/merchant/lottery/prizes',
    method: 'post',
    data
  })
}

/** 修改奖品 */
export function updatePrize(id: string, data: Partial<PrizeForm>) {
  return request<Prize>({
    url: `/merchant/lottery/prizes/${id}`,
    method: 'put',
    data
  })
}

/** 删除奖品 */
export function delPrize(id: string) {
  return request<void>({
    url: `/merchant/lottery/prizes/${id}`,
    method: 'delete'
  })
}

/** 查询抽奖记录 */
export function listLotteryRecord(params: PrizeQuery) {
  return request<PageResult<Prize>>({
    url: '/merchant/lottery/records',
    method: 'get',
    params
  })
}

/** 核销奖品 */
export function claimPrize(recordId: string, remark?: string) {
  return request<void>({
    url: `/merchant/lottery/claim/${recordId}`,
    method: 'post',
    params: remark ? { remark } : {}
  })
}

/** 获取活动已配置的奖品ID列表 */
export function getConfiguredPrizes(activityId: string) {
  return request<string[]>({
    url: `/merchant/lottery/activity-prizes/${activityId}`,
    method: 'get'
  })
}

/** 配置活动奖品 */
export function configActivityPrizes(activityId: string, prizeIds: string[]) {
  return request<void>({
    url: `/merchant/lottery/activity-prizes/${activityId}`,
    method: 'post',
    data: prizeIds
  })
}

/** 等级对应标签颜色 */
export function levelTagType(level: number): 'danger' | 'warning' | 'success' | 'info' | undefined {
  const map: Record<number, 'danger' | 'warning' | 'success' | 'info' | undefined> = {
    1: 'danger',
    2: 'warning',
    3: 'success',
    4: 'info',
    5: undefined
  }
  return map[level]
}
