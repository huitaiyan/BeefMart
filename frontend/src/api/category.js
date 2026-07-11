import request from './request'

/**
 * 获取分类树（用户端与后台共用，/category/tree 已放行）
 */
export function getCategoryTree() {
  return request.get('/category/tree')
}
