/**
 * 活动管理 API：活动 CRUD、列表查询、取消活动
 */
import { request, type PageQuery, type PageResult } from './request'

/** 活动状态枚举 */
export enum ActivityStatus {
  DRAFT = 0,
  ENROLLING = 1,
  ONGOING = 2,
  FINISHED = 3,
  CANCELED = 4
}

/** 活动类型 */
export type ActivityType = 'tournament' | 'gathering' | 'release'

/** 活动查询参数 */
export interface ActivityQuery extends PageQuery {
  status?: number
  type?: ActivityType
}

/** 活动实体 */
export interface Activity {
  id: number
  title: string
  type: ActivityType
  description?: string
  coverImage?: string
  location?: string
  enrollStartTime: number
  enrollEndTime: number
  activityStartTime: number
  activityEndTime: number
  maxParticipants?: number
  currentParticipants: number
  fee: number // 单位分
  requiredMatchCount: number // 抽奖所需最低比赛场次
  lotteryDrawn?: number // 是否已开奖(0-未开奖,1-已开奖)
  drawTime?: number // 开奖时间
  status: number
  createdAt: number
}

/** 创建/编辑活动入参 */
export interface ActivityForm {
  id?: number
  title: string
  type: ActivityType
  description?: string
  coverImage?: string
  location?: string
  enrollStartTime: number
  enrollEndTime: number
  activityStartTime: number
  activityEndTime: number
  maxParticipants?: number
  fee: number
  requiredMatchCount?: number // 抽奖所需最低比赛场次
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
export function getActivityDetail(id: number) {
  return request<Activity>({
    url: `/merchant/activity/${id}`,
    method: 'get'
  })
}

/** 创建活动 */
export function createActivity(data: ActivityForm) {
  return request<number>({
    url: '/merchant/activity',
    method: 'post',
    data
  })
}

/** 更新活动 */
export function updateActivity(id: number, data: ActivityForm) {
  return request<void>({
    url: `/merchant/activity/${id}`,
    method: 'put',
    data
  })
}

/** 取消活动 */
export function cancelActivity(id: number) {
  return request<void>({
    url: `/merchant/activity/${id}/cancel`,
    method: 'put'
  })
}

/** 删除活动 */
export function deleteActivity(id: number) {
  return request<void>({
    url: `/merchant/activity/${id}`,
    method: 'delete'
  })
}

/** 开奖接口 */
export function openLottery(activityId: number) {
  return request<WinnerVO[]>({
    url: `/merchant/lottery/draw/${activityId}`,
    method: 'post'
  })
}

/** 中奖者VO */
export interface WinnerVO {
  recordId: number
  userId: number
  username: string
  prizeId: number
  prizeName: string
  prizeImage?: string
  level?: number
  levelDesc?: string
  winTime: number
}

/** 查询中奖名单 */
export function getWinners(activityId: number) {
  return request<WinnerVO[]>({
    url: `/merchant/lottery/winners/${activityId}`,
    method: 'get'
  })
}

/** 查询报名人数 */
export function countRegistrations(activityId: number) {
  return request<number>({
    url: `/merchant/lottery/registrations/count`,
    method: 'get',
    params: { activityId }
  })
}
