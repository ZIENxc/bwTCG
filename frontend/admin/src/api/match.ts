/**
 * 战绩录入 API：活动排名录入、查询
 */
import { request } from './request'

/** 单条排名记录 */
export interface MatchRank {
  rank: number
  userId: number
  nickname: string
  enrollmentId?: number
  points: number
}

/** 战绩录入入参 */
export interface MatchResultForm {
  activityId: number
  ranks: MatchRank[]
}

/** 战绩记录实体 */
export interface MatchRecord {
  id: number
  activityId: number
  activityTitle?: string
  ranks: MatchRank[]
  createdAt: number
}

/** 查询活动战绩 */
export function getMatchResult(activityId: number) {
  return request<MatchRecord>({
    url: `/merchant/match/${activityId}`,
    method: 'get'
  })
}

/** 录入/更新战绩 */
export function saveMatchResult(data: MatchResultForm) {
  return request<number>({
    url: '/merchant/match',
    method: 'post',
    data
  })
}

/** 查询已结束活动列表（用于战绩录入选择） */
export function getFinishedActivities() {
  return request<Array<{ id: number; title: string }>>({
    url: '/merchant/match/activities',
    method: 'get'
  })
}

/** 生成商家实时参赛动态码 */
export function getDynamicCode(activityId: number) {
  return request<{
    code: string
    qrContent: string
    qrCodeUrl: string
    expiresAt: number
  }>({
    url: '/merchant/match/dynamic-code',
    method: 'get',
    params: { activityId }
  })
}
