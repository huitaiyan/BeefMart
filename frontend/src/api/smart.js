import request from './request'

// 个性化推荐
export function getPersonalizedRecommendations(params) {
  return request({
    url: '/smart/recommendations',
    method: 'get',
    params
  })
}

// 需求预测
export function predictDemand(params) {
  return request({
    url: '/smart/demand',
    method: 'get',
    params
  })
}

// 价格优化
export function optimizePrice(data) {
  return request({
    url: '/smart/price',
    method: 'post',
    data
  })
}

// 客服机器人问答
export function chatWithRobot(data) {
  return request({
    url: '/smart/chat',
    method: 'post',
    data
  })
}

// 创建促销活动
export function createPromotion(data) {
  return request({
    url: '/smart/promotion',
    method: 'post',
    data
  })
}

// 获取商品推荐理由
export function getRecommendationReason(params) {
  return request({
    url: '/smart/recommendation/reason',
    method: 'get',
    params
  })
}

// 获取促销建议
export function getPromotionSuggestions(params) {
  return request({
    url: '/smart/promotion/suggestions',
    method: 'get',
    params
  })
}

// 获取热门商品
export function getHotProducts(params) {
  return request({
    url: '/smart/hot-products',
    method: 'get',
    params
  })
}

// 获取滞销商品
export function getSlowMovingProducts(params) {
  return request({
    url: '/smart/slow-moving-products',
    method: 'get',
    params
  })
}

// 获取商品评价摘要
export function getReviewSummary(productId) {
  return request({
    url: '/smart/review-summary/' + productId,
    method: 'get'
  })
}

// AI生成商品描述
export function generateProductDescription(productId) {
  return request({
    url: '/smart/product-description/' + productId,
    method: 'get'
  })
}
