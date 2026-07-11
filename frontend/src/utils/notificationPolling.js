/**
 * 消息通知 - AJAX 异步轮询服务
 * 通过定时 AJAX 请求拉取未读数量与列表，实现“消息推送接收”效果（无 WebSocket 时的替代方案）
 */
import { getUnreadNotificationCount, getMyNotifications } from '../api/notification'
import eventBus from './eventBus'

const POLL_UNREAD_INTERVAL = 15000   // 未读数轮询间隔（毫秒）
const POLL_LIST_INTERVAL = 20000     // 通知列表轮询间隔（毫秒）

let unreadTimer = null
let listTimer = null
let listCallback = null

/**
 * 是否已登录（有 token 才发 AJAX）
 */
function hasToken() {
  const t = typeof localStorage !== 'undefined' ? localStorage.getItem('token') : null
  return t && t !== '' && t !== 'null' && t !== 'undefined'
}

/**
 * 单次 AJAX 拉取未读数量并通知
 */
async function fetchUnreadCountAsync() {
  if (!hasToken()) return
  try {
    const count = await getUnreadNotificationCount()
    const n = Number(count) != null && !Number.isNaN(Number(count)) ? Number(count) : 0
    eventBus.emit('notificationUnreadCount', n)
    eventBus.emit('updateNotificationCount')
  } catch (e) {
    // 静默失败，不阻塞页面
  }
}

/**
 * 单次 AJAX 拉取通知列表并回调（用于通知列表页自动刷新）
 */
async function fetchListAsync() {
  if (!hasToken() || typeof listCallback !== 'function') return
  try {
    const list = await getMyNotifications()
    const arr = Array.isArray(list) ? list : (list && list.records) || []
    listCallback(arr)
  } catch (e) {
    // 静默失败
  }
}

/**
 * 启动未读数 AJAX 轮询（App 顶部角标）
 */
export function startUnreadPolling() {
  stopUnreadPolling()
  if (!hasToken()) return
  fetchUnreadCountAsync()
  unreadTimer = setInterval(fetchUnreadCountAsync, POLL_UNREAD_INTERVAL)
}

/**
 * 停止未读数轮询
 */
export function stopUnreadPolling() {
  if (unreadTimer) {
    clearInterval(unreadTimer)
    unreadTimer = null
  }
}

/**
 * 在通知列表页注册：定时 AJAX 刷新列表
 * @param {Function} callback 收到列表后执行 (list) => {}
 * @returns 停止函数
 */
export function startListPolling(callback) {
  listCallback = typeof callback === 'function' ? callback : null
  stopListPolling()
  if (!hasToken() || !listCallback) return () => {}
  fetchListAsync()
  listTimer = setInterval(fetchListAsync, POLL_LIST_INTERVAL)
  return function stop() {
    stopListPolling()
  }
}

export function stopListPolling() {
  if (listTimer) {
    clearInterval(listTimer)
    listTimer = null
  }
  listCallback = null
}

/**
 * 手动触发一次未读数拉取（AJAX）
 */
export function fetchUnreadOnce() {
  return fetchUnreadCountAsync()
}
