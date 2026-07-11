import request from './request'

// 创建评价
export function createReview(data) {
  return request({
    url: '/review',
    method: 'post',
    data
  })
}

// 获取商品评价列表
export function getProductReviews(productId, page = 1, size = 10) {
  return request({
    url: `/review/product/${productId}`,
    method: 'get',
    params: {
      page,
      size
    }
  })
}

// 获取用户评价列表
export function getReviewsByUser() {
  return request({
    url: '/review/user',
    method: 'get'
  })
}

// 删除评价（reviewId 使用字符串传参，避免大数精度丢失）
export function deleteReview(reviewId) {
  const id = reviewId != null ? String(reviewId) : ''
  return request({
    url: `/review/${id}`,
    method: 'delete'
  })
}

// 检查是否可以评价
export function checkCanReview(orderId, orderItemId) {
  return request({
    url: '/review/can-review',
    method: 'get',
    params: {
      orderId,
      orderItemId
    }
  })
}