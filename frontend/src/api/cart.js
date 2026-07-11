import request from './request'

// 获取购物车列表
export function getCartList() {
  return request({
    url: '/cart/list',
    method: 'get'
  })
}

// 添加商品到购物车
export function addToCart(productId, quantity, skuId = null) {
  return request({
    url: '/cart/add',
    method: 'post',
    params: {
      productId,
      skuId,
      quantity
    }
  })
}

// 更新购物车商品数量
export function updateCartItem(cartItemId, quantity) {
  return request({
    url: '/cart/update',
    method: 'put',
    params: {
      cartItemId,
      quantity
    }
  })
}

// 删除购物车商品
export function deleteCartItem(cartItemId) {
  return request({
    url: `/cart/delete/${cartItemId}`,
    method: 'delete'
  })
}

// 清空购物车
export function clearCart() {
  return request({
    url: '/cart/clear',
    method: 'delete'
  })
}

// 获取购物车商品数量
export function getCartCount() {
  return request({
    url: '/cart/count',
    method: 'get'
  })
}
