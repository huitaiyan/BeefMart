import request from './request'

// 添加浏览历史
export function addHistory(productId) {
  return request({
    url: `/history/${productId}`,
    method: 'post'
  })
}

// 获取浏览历史列表
export function getHistory() {
  return request({
    url: '/history',
    method: 'get'
  })
}

// 删除单个浏览历史
export function removeHistory(id) {
  return request({
    url: `/history/${id}`,
    method: 'delete'
  })
}

// 清空浏览历史
export function clearHistory() {
  return request({
    url: '/history',
    method: 'delete'
  })
}
