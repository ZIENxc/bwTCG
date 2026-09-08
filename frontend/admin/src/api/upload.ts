import { request } from './request'

/** 通过后端上传图片，避免向浏览器下发云存储密钥。 */
export function uploadImage(file: File) {
  const data = new FormData()
  data.append('file', file)
  return request<{ url: string }>({
    url: '/merchant/upload',
    method: 'post',
    data,
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}
