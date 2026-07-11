import request from './request'

// 获取商品详情
export function getProductDetail(id) {
  return request({
    url: `/product/${id}`,
    method: 'get'
  })
}

// 分页查询商品
export function getProductPage(params) {
  return request({
    url: '/product/page',
    method: 'get',
    params
  })
}

// 根据分类ID查询商品
export function getProductsByCategoryId(categoryId) {
  return request({
    url: `/product/category/${categoryId}`,
    method: 'get'
  })
}

// 根据关键词搜索商品
export function searchProducts(keyword) {
  return request({
    url: '/product/search',
    method: 'get',
    params: {
      keyword
    }
  })
}

// 根据牛肉部位查询商品
export function getProductsByPart(part) {
  return request({
    url: `/product/part/${part}`,
    method: 'get'
  })
}

// 根据等级查询商品
export function getProductsByGrade(grade) {
  return request({
    url: `/product/grade/${grade}`,
    method: 'get'
  })
}

// 获取热门商品
export function getHotProducts(params = { limit: 5 }) {
  return request({
    url: '/product/hot',
    method: 'get',
    params
  })
}

// 获取推荐商品
export function getRecommendedProducts(params) {
  return request({
    url: '/product/recommended',
    method: 'get',
    params
  })
}

// 根据ID列表获取商品（首页推荐，按管理员配置 home_recommend_ids）
export function getProductsByIds(ids) {
  const idsStr = Array.isArray(ids) ? ids.join(',') : (ids || '')
  return request({
    url: '/product/by-ids',
    method: 'get',
    params: { ids: idsStr }
  })
}