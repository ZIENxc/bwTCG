/**
 * 商品管理 API：商品 CRUD、上下架、规格管理
 */
import { request, type PageQuery, type PageResult } from './request'

/** 商品上下架状态 */
export enum ProductStatus {
  OFF_SHELF = 0,
  ON_SHELF = 1
}

/** 商品分类 */
export type ProductCategory = 'card' | 'accessory' | 'booster' | 'other'

/** 商品规格项 */
export interface ProductSpec {
  id?: string
  specName: string
  price: number // 单位分
  stock: number
  skuCode?: string
}

/** 商品查询参数 */
export interface ProductQuery extends PageQuery {
  status?: number
  category?: ProductCategory
}

/** 商品实体（对应后端 Product 实体） */
export interface Product {
  id: string
  merchantId?: string
  categoryId?: number
  name: string
  coverImage?: string
  images?: string[]
  description?: string
  basePrice: number
  totalStock: number
  status: number
  isMultiSpec?: number
  purchaseLimit?: number
  supportExpress?: number
  supportPickup?: number
  pointsPaymentMode?: number
  maxPointsPerItem?: number
  specs?: ProductSpec[]
  createdAt?: string
  updatedAt?: string
}

/** 创建/编辑商品入参（字段名与后端 Product 实体对齐） */
export interface ProductForm {
  id?: string
  name: string
  categoryId?: number
  description?: string
  coverImage?: string
  images?: string[]
  basePrice: number
  totalStock: number
  isMultiSpec?: number
  purchaseLimit?: number
  supportExpress?: number
  supportPickup?: number
  pointsPaymentMode?: number
  maxPointsPerItem?: number
  specs: ProductSpec[]
}

/** 分页查询商品列表 */
export function getProductList(params: ProductQuery) {
  return request<PageResult<Product>>({
    url: '/merchant/product/list',
    method: 'get',
    params
  })
}

/** 获取商品详情 */
export function getProductDetail(id: string) {
  return request<Product>({
    url: `/merchant/product/${id}`,
    method: 'get'
  })
}

/** 创建商品 */
export function createProduct(data: ProductForm) {
  return request<Product>({
    url: '/merchant/product',
    method: 'post',
    data
  })
}

/** 更新商品 */
export function updateProduct(id: string, data: ProductForm) {
  return request<void>({
    url: `/merchant/product/${id}`,
    method: 'put',
    data
  })
}

/** 上架/下架商品 */
export function updateProductStatus(id: string, status: ProductStatus) {
  return request<void>({
    url: `/merchant/product/${id}/status`,
    method: 'put',
    data: { status }
  })
}

/** 删除商品 */
export function deleteProduct(id: string) {
  return request<void>({
    url: `/merchant/product/${id}`,
    method: 'delete'
  })
}
