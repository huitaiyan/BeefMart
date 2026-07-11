import request from './request'

// 获取当前用户通知列表
export function getMyNotifications() {
  return request.get('/notifications/user')
}

// 获取单条通知详情（用于公共详情页，仅能查看自己的）
export function getNotificationById(id) {
  return request.get(`/notifications/detail/${id}`)
}

// 获取未读数量
export function getUnreadNotificationCount() {
  return request.get('/notifications/unread-count')
}

// 标记单条已读
export function markNotificationAsRead(id) {
  return request.put(`/notifications/read/${id}`)
}

// 标记全部已读
export function markAllNotificationsAsRead() {
  return request.put('/notifications/read-all')
}

// 删除通知
export function deleteNotification(id) {
  return request.delete(`/notifications/${id}`)
}

// 批量删除已读通知
export function deleteReadNotifications() {
  return request.delete('/notifications/read')
}

