import request from './request'
import axios from 'axios'

const baseURL = 'http://localhost:8888/api'

// 创建订单
export function createOrder(data) {
  return request({
    url: '/order',
    method: 'post',
    data
  })
}

// 获取订单列表
export function getOrderList(page = 1, size = 10, status = null) {
  return request({
    url: '/order/list',
    method: 'get',
    params: {
      page,
      size,
      status
    }
  })
}

// 获取订单详情
export function getOrderDetail(id) {
  return request({
    url: `/order/${id}`,
    method: 'get'
  })
}

// 取消订单
export function cancelOrder(id) {
  return request({
    url: `/order/${id}/cancel`,
    method: 'put'
  })
}

// 确认收货
export function confirmReceipt(id) {
  return request({
    url: `/order/${id}/confirm`,
    method: 'put'
  })
}

// 支付订单
export function payOrder(id) {
  return request({
    url: `/order/${id}/pay`,
    method: 'put'
  })
}

// 删除订单
export function deleteOrder(id) {
  return request({
    url: `/order/${id}`,
    method: 'delete'
  })
}

// 更新订单地址
export function updateOrderAddress(id, addressId) {
  return request({
    url: `/order/${id}/address`,
    method: 'put',
    params: {
      addressId
    }
  })
}

// 订单详情页：更新/取消优惠券（仅待付款订单）
export function updateOrderCoupon(id, couponId) {
  return request({
    url: `/order/${id}/coupon`,
    method: 'put',
    params: {
      couponId
    }
  })
}

// 订单详情页：更新优惠券（支持叠加，最多2张）
export function updateOrderCoupons(id, couponIds) {
  return request({
    url: `/order/${id}/coupons`,
    method: 'put',
    params: {
      couponIds
    }
  })
}

// 管理员/商家：订单列表
export function getAdminOrderList(params = {}) {
  return request({
    url: '/order/admin/list',
    method: 'get',
    params: { page: 1, size: 10, ...params }
  })
}

// 管理员/商家：发货（请求体：logisticsCompany, logisticsNo, expressStation?, shipperName?, shipperPhone?, shipperAddress?）
export function shipOrder(orderId, data) {
  return request({
    url: `/order/admin/${orderId}/ship`,
    method: 'put',
    data
  })
}

// 导出我的订单
export function exportMyOrders(status) {
  const token = localStorage.getItem('token')
  return axios({
    url: `${baseURL}/order/export`,
    method: 'get',
    params: { status },
    responseType: 'blob',
    headers: { Authorization: `Bearer ${token}` }
  })
}

// 管理员导出所有订单
export function exportAdminOrders(status, keyword) {
  const token = localStorage.getItem('token')
  return axios({
    url: `${baseURL}/order/admin/export`,
    method: 'get',
    params: { status, keyword },
    responseType: 'blob',
    headers: { Authorization: `Bearer ${token}` }
  })
}
