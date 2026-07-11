import request from './request'

/**
 * 搜索商品
 */
export function searchProducts(params) {
  return request.get('/search/product', { params })
}

/**
 * 获取搜索引擎状态
 */
export function getSearchEngineStatus() {
  return request.get('/search/engine/status')
}
