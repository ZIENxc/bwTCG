/**
 * Axios 实例封装：
 * - 请求拦截器：自动携带 Bearer Token
 * - 响应拦截器：统一解包 { code, message, data }，错误集中处理
 * - 401 自动跳转登录
 */
import axios, {
  type AxiosInstance,
  type AxiosRequestConfig,
  type InternalAxiosRequestConfig
} from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getToken, removeToken } from '@/utils/auth'

/** 后端统一响应结构 */
export interface ApiResponse<T = unknown> {
  code: number
  message: string
  data: T
  timestamp: number
}

/** 分页查询通用参数 */
export interface PageQuery {
  page: number
  size: number
  keyword?: string
}

/** 分页响应结构 */
export interface PageResult<T = unknown> {
  records: T[]
  total: number
  page: number
  size: number
}

const service: AxiosInstance = axios.create({
  baseURL: '/api',
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json;charset=utf-8'
  }
})

// 请求拦截器：注入 Token
service.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    const token = getToken()
    if (token && config.headers) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

// 是否已经触发登录失效弹窗，避免重复弹窗
let isReloginShown = false

// 响应拦截器：统一解包与错误处理
service.interceptors.response.use(
  (response) => {
    const res = response.data as ApiResponse
    // 二进制流直接返回原始数据
    if (response.config.responseType === 'blob') {
      return response
    }
    // 业务成功
    if (res.code === 200) {
      return res.data as any
    }
    // 401 未授权或 Token 失效
    if (res.code === 401) {
      handleUnauthorized()
      return Promise.reject(new Error(res.message || '登录已失效'))
    }
    // 其他业务错误
    ElMessage.error(res.message || '请求失败')
    return Promise.reject(new Error(res.message || 'Error'))
  },
  (error) => {
    const status = error.response?.status
    if (status === 401) {
      handleUnauthorized()
    } else if (status === 403) {
      ElMessage.error('没有权限执行此操作')
    } else if (status === 500) {
      ElMessage.error('服务器开小差了，请稍后重试')
    } else if (error.message?.includes('timeout')) {
      ElMessage.error('请求超时，请检查网络')
    } else {
      ElMessage.error(error.message || '网络异常')
    }
    return Promise.reject(error)
  }
)

/** 处理登录失效：清除 Token 并跳转登录页 */
function handleUnauthorized(): void {
  if (isReloginShown) return
  isReloginShown = true
  ElMessageBox.confirm('登录状态已失效，请重新登录', '提示', {
    confirmButtonText: '重新登录',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(() => {
      removeToken()
      // 跳转登录页并记录来源地址
      window.location.href = `/login?redirect=${encodeURIComponent(window.location.pathname)}`
    })
    .finally(() => {
      isReloginShown = false
    })
}

/**
 * 通用请求方法封装，返回解包后的 data
 */
export function request<T = unknown>(config: AxiosRequestConfig): Promise<T> {
  return service.request(config) as Promise<T>
}

export default service
