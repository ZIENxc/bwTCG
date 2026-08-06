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
  id?: number
  name: string
  value: string
  price: number // 单位分
  stock: number
  sku?: string
}

/** 商品查询参数 */
export interface ProductQuery extends PageQuery {
  status?: number
  category?: ProductCategory
}

/** 商品实体 */
export interface Product {
  id: number
  name: string
  category: ProductCategory
  description?: string
  coverImage?: string
  images?: string[]
  price: number
  stock: number
  sales: number
  status: number
  specs?: ProductSpec[]
  createdAt: number
}

/** 创建/编辑商品入参 */
export interface ProductForm {
  id?: number
  name: string
  category: ProductCategory
  description?: string
  coverImage?: string
  images?: string[]
  price: number
  stock: number
  specs?: ProductSpec[]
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
export function getProductDetail(id: number) {
  return request<Product>({
    url: `/merchant/product/${id}`,
    method: 'get'
  })
}

/** 创建商品 */
export function createProduct(data: ProductForm) {
  return request<number>({
    url: '/merchant/product',
    method: 'post',
    data
  })
}

/** 更新商品 */
export function updateProduct(id: number, data: ProductForm) {
  return request<void>({
    url: `/merchant/product/${id}`,
    method: 'put',
    data
  })
}

/** 上架/下架商品 */
export function updateProductStatus(id: number, status: ProductStatus) {
  return request<void>({
    url: `/merchant/product/${id}/status`,
    method: 'put',
    data: { status }
  })
}

/** 删除商品 */
export function deleteProduct(id: number) {
  return request<void>({
    url: `/merchant/product/${id}`,
    method: 'delete'
  })
}
