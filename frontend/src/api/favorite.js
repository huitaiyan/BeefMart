import request from './request'

// 获取收藏列表
export function getFavorites() {
  return request({
    url: '/favorites',
    method: 'get'
  })
}

// 添加收藏
export function addFavorite(productId) {
  return request({
    url: `/favorites/${productId}`,
    method: 'post'
  })
}

// 取消收藏
export function removeFavorite(productId) {
  return request({
    url: `/favorites/${productId}`,
    method: 'delete'
  })
}

// 检查商品是否已收藏
export function checkFavorite(productId) {
  return request({
    url: `/favorites/check/${productId}`,
    method: 'get'
  })
}
