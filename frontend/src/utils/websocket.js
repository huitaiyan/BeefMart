/**
 * WebSocket 连接管理
 * 用于实时接收通知推送，断线自动重连
 */
import eventBus from './eventBus'

let ws = null
let reconnectTimer = null
let heartbeatTimer = null
let reconnectCount = 0
const MAX_RECONNECT = 10
const RECONNECT_INTERVAL = 3000
const HEARTBEAT_INTERVAL = 30000

/**
 * 获取 WebSocket 连接地址
 */
function getWsUrl() {
  const token = localStorage.getItem('token')
  if (!token || token === 'null' || token === 'undefined') return null
  const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
  const host = 'localhost:8888'
  return `${protocol}//${host}/api/ws/notification?token=${token}`
}

/**
 * 建立 WebSocket 连接
 */
export function connectWebSocket() {
  const url = getWsUrl()
  if (!url) return

  // 如果已有连接，先关闭
  if (ws) {
    ws.close()
    ws = null
  }

  try {
    ws = new WebSocket(url)

    ws.onopen = () => {
      console.log('WebSocket 连接成功')
      reconnectCount = 0
      startHeartbeat()
    }

    ws.onmessage = (event) => {
      const data = event.data
      if (data === 'pong') return

      try {
        const msg = JSON.parse(data)
        // 收到通知推送，触发事件
        if (msg.type === 'notification' || msg.type === 'announcement') {
          eventBus.emit('wsNotification', msg)
          // 刷新未读数
          eventBus.emit('updateNotificationCount')
          // 显示浏览器通知
          if (window.$message && msg.title) {
            window.$message.info(msg.title)
          }
        }
      } catch (e) {
        // 非 JSON 消息，忽略
      }
    }

    ws.onclose = (event) => {
      console.log('WebSocket 连接关闭:', event.code)
      stopHeartbeat()
      ws = null
      // 非主动关闭时尝试重连
      if (event.code !== 1000) {
        tryReconnect()
      }
    }

    ws.onerror = (error) => {
      console.error('WebSocket 错误:', error)
    }
  } catch (e) {
    console.error('WebSocket 连接失败:', e.message)
    tryReconnect()
  }
}

/**
 * 断开 WebSocket 连接
 */
export function disconnectWebSocket() {
  stopHeartbeat()
  stopReconnect()
  if (ws) {
    ws.close(1000, '用户登出')
    ws = null
  }
}

/**
 * 尝试重连
 */
function tryReconnect() {
  if (reconnectCount >= MAX_RECONNECT) {
    console.log('WebSocket 重连次数已达上限')
    return
  }
  stopReconnect()
  reconnectCount++
  console.log(`WebSocket 尝试重连 (${reconnectCount}/${MAX_RECONNECT})...`)
  reconnectTimer = setTimeout(() => {
    connectWebSocket()
  }, RECONNECT_INTERVAL)
}

function stopReconnect() {
  if (reconnectTimer) {
    clearTimeout(reconnectTimer)
    reconnectTimer = null
  }
}

/**
 * 心跳保活
 */
function startHeartbeat() {
  stopHeartbeat()
  heartbeatTimer = setInterval(() => {
    if (ws && ws.readyState === WebSocket.OPEN) {
      ws.send('ping')
    }
  }, HEARTBEAT_INTERVAL)
}

function stopHeartbeat() {
  if (heartbeatTimer) {
    clearInterval(heartbeatTimer)
    heartbeatTimer = null
  }
}
