import request from './request'

// 添加地址
export function addAddress(addressData) {
  return request({
    url: '/address',
    method: 'post',
    data: addressData
  })
}

// 更新地址
export function updateAddress(addressId, addressData) {
  return request({
    url: `/address/${addressId}`,
    method: 'put',
    data: addressData
  })
}

// 删除地址
export function deleteAddress(addressId) {
  return request({
    url: `/address/${addressId}`,
    method: 'delete'
  })
}

// 获取地址列表
export function getAddressList() {
  return request({
    url: '/address',
    method: 'get'
  })
}

// 获取默认地址
export function getDefaultAddress() {
  return request({
    url: '/address/default',
    method: 'get'
  })
}

// 设置默认地址
export function setDefaultAddress(addressId) {
  return request({
    url: `/address/${addressId}/default`,
    method: 'put'
  })
}
