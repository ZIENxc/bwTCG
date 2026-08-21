/**
 * 签到核销 API：报名名单查询、扫码/手动核销
 */
import { request, type PageQuery, type PageResult } from './request'

/** 报名状态 */
export enum EnrollmentStatus {
  REGISTERED = 0,
  CHECKED_IN = 1,
  ABSENT = 2
}

/** 报名查询参数 */
export interface EnrollmentQuery extends PageQuery {
  activityId: number
  status?: number
}

/** 报名记录实体 */
export interface Enrollment {
  id: string
  activityId: string
  activityTitle?: string
  userId: string
  nickname: string
  phone?: string
  checkCode: string
  enrollmentStatus: number
  paymentStatus?: number
  enrolledAt?: number
  checkedInAt?: number
}

/** 核销结果 */
export interface CheckinResult {
  success: boolean
  enrollment?: Enrollment
  message: string
}

/** 查询活动报名名单 */
export function getEnrollmentList(params: EnrollmentQuery) {
  return request<PageResult<Enrollment>>({
    url: '/merchant/checkin/enrollments',
    method: 'get',
    params
  })
}

/** 通过核销码核销 */
export function checkinByCode(activityId: number, checkCode: string) {
  return request<CheckinResult>({
    url: '/merchant/checkin/verify',
    method: 'post',
    data: { activityId, checkCode }
  })
}

/** 通过报名记录 ID 手动核销 */
export function checkinById(enrollmentId: number) {
  return request<CheckinResult>({
    url: `/merchant/checkin/${enrollmentId}`,
    method: 'put'
  })
}

/** 查询活动签到统计 */
export function getCheckinStats(activityId: number) {
  return request<{ total: number; checked: number; unchecked: number; checkinRate: number }>({
    url: '/merchant/checkin/stats',
    method: 'get',
    params: { activityId }
  })
}

/** 撤销核销 */
export function revokeCheckin(enrollmentId: number) {
  return request<void>({
    url: `/merchant/checkin/${enrollmentId}/revoke`,
    method: 'put'
  })
}
