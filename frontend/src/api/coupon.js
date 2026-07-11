import request from './request'

// 获取可领取优惠券（领券中心）
export function getAvailableCoupons() {
  return request({
    url: '/coupons/available',
    method: 'get'
  })
}

// 领取优惠券（同一张券只能领取一次）
export function receiveCoupon(couponId) {
  return request({
    url: '/coupons/receive',
    method: 'post',
    params: { couponId }
  })
}

// 获取当前用户全部优惠券
export function getUserCoupons() {
  return request({
    url: '/coupons/user',
    method: 'get'
  })
}

// 按状态获取当前用户优惠券（0未使用/1已使用/2已过期）
export function getUserCouponsByStatus(status) {
  return request({
    url: `/coupons/user/status/${status}`,
    method: 'get'
  })
}

