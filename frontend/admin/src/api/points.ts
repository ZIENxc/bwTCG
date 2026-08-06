/**
 * 积分规则 API：积分规则配置、查询
 */
import { request } from './request'

/** 积分规则类型 */
export type PointsRuleType = 'sign_in' | 'activity_join' | 'activity_win' | 'consume' | 'checkin'

/** 积分规则实体 */
export interface PointsRule {
  id: number
  type: PointsRuleType
  name: string
  description?: string
  points: number
  dailyLimit?: number
  enabled: boolean
  updatedAt: number
}

/** 更新积分规则入参 */
export interface PointsRuleForm {
  type: PointsRuleType
  name: string
  description?: string
  points: number
  dailyLimit?: number
  enabled: boolean
}

/** 查询全部积分规则 */
export function getPointsRules() {
  return request<PointsRule[]>({
    url: '/merchant/points/rules',
    method: 'get'
  })
}

/** 更新积分规则 */
export function updatePointsRule(id: number, data: PointsRuleForm) {
  return request<void>({
    url: `/merchant/points/rules/${id}`,
    method: 'put',
    data
  })
}

/** 启用/禁用积分规则 */
export function togglePointsRule(id: number, enabled: boolean) {
  return request<void>({
    url: `/merchant/points/rules/${id}/toggle`,
    method: 'put',
    data: { enabled }
  })
}
