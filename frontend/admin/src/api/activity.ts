/**
 * 活动管理 API：活动 CRUD、列表查询、取消活动
 */
import { request, type PageQuery, type PageResult } from './request'

/** 活动状态枚举 */
export enum ActivityStatus {
  CANCELED = 0,
  ENROLLING = 1,
  ONGOING = 2,
  FINISHED = 3
}

/** 活动类型：1-赛事活动，2-抽奖活动 */
export const ACTIVITY_TYPE = {
  TOURNAMENT: 1,
  LOTTERY: 2
} as const

/** 活动类型文案 */
export const ACTIVITY_TYPE_TEXT: Record<number, string> = {
  1: '赛事活动',
  2: '抽奖活动'
}

/** 活动查询参数 */
export interface ActivityQuery extends PageQuery {
  status?: number
}

/** 活动实体 */
export interface Activity {
  id: string
  title: string
  type: number
  description?: string
  coverImage?: string
  format?: number
  location?: string
  latitude?: number
  longitude?: number
  enrollStartTime: number
  enrollEndTime: number
  activityStartTime: number
  activityEndTime: number
  maxParticipants?: number
  currentParticipants: number
  /** 报名费用，单位：分 */
  feeCents: number
  checkInPoints: number
  requiredMatchCount: number
  countForLottery?: number
  prizeInfo?: string
  lotteryDrawn?: number
  drawTime?: number
  status: number
  createdAt?: string
}

/** 创建/编辑活动入参 */
export interface ActivityForm {
  id?: string
  title: string
  type: number
  description?: string
  coverImage?: string
  format?: number
  location?: string
  latitude?: number
  longitude?: number
  enrollStartTime: number
  enrollEndTime: number
  /** 活动开始时间（赛事活动必填） */
  activityStartTime?: number
  /** 活动结束时间（赛事活动必填，抽奖活动可不填） */
  activityEndTime?: number
  maxParticipants?: number
  /** 报名费用，单位：分 */
  feeCents: number
  /** 用户线下签到成功后获得的积分 */
  checkInPoints?: number
  requiredMatchCount?: number
  countForLottery?: boolean
  prizeInfo?: string
  /** 开奖时间（抽奖活动必填，到时间自动开奖） */
  drawTime?: number
}

/** 分页查询活动列表 */
export function getActivityList(params: ActivityQuery) {
  return request<PageResult<Activity>>({
    url: '/merchant/activity/list',
    method: 'get',
    params
  })
}

/** 获取活动详情 */
export function getActivityDetail(id: string) {
  return request<Activity>({
    url: `/merchant/activity/${id}`,
    method: 'get'
  })
}

/** 创建活动 */
export function createActivity(data: ActivityForm) {
  return request<string>({
    url: '/merchant/activity',
    method: 'post',
    data
  })
}

/** 更新活动 */
export function updateActivity(id: string, data: ActivityForm) {
  return request<void>({
    url: `/merchant/activity/${id}`,
    method: 'put',
    data
  })
}

/** 取消活动 */
export function cancelActivity(id: string) {
  return request<void>({
    url: `/merchant/activity/${id}/cancel`,
    method: 'put'
  })
}

/** 删除活动 */
export function deleteActivity(id: string) {
  return request<void>({
    url: `/merchant/activity/${id}`,
    method: 'delete'
  })
}

/** 恢复已逻辑删除的活动。 */
export function restoreActivity(id: string) {
  return request<void>({
    url: `/merchant/activity/${id}/restore`,
    method: 'put'
  })
}

/** 开奖接口 */
export function openLottery(activityId: string) {
  return request<WinnerVO[]>({
    url: `/merchant/lottery/draw/${activityId}`,
    method: 'post'
  })
}

/** 中奖者VO */
export interface WinnerVO {
  recordId: string
  userId: string
  username: string
  prizeId: string
  prizeName: string
  prizeImage?: string
  prizeLevel?: number
  prizeLevelDesc?: string
  winTime?: string
}

/** 查询中奖名单 */
export function getWinners(activityId: string) {
  return request<WinnerVO[]>({
    url: `/merchant/lottery/winners/${activityId}`,
    method: 'get'
  })
}

/** 查询报名人数 */
export function countRegistrations(activityId: string) {
  return request<number>({
    url: `/merchant/lottery/registrations/count`,
    method: 'get',
    params: { activityId }
  })
}
