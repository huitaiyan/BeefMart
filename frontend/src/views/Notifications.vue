<template>
  <div class="notifications">
    <div class="header-row">
      <h2>通知</h2>
      <div class="actions">
        <span class="unread" v-if="unreadCount > 0">未读 {{ unreadCount }}</span>
        <button class="btn" @click="handleMarkAllRead" :disabled="unreadCount === 0">全部已读</button>
        <button class="btn btn-danger" @click="handleDeleteRead" :disabled="!hasReadNotifications">删除已读</button>
        <button class="btn btn-secondary" @click="fetchData">刷新</button>
      </div>
    </div>

    <div v-if="loading" class="loading">加载中...</div>

    <div v-else>
      <div v-if="!notifications.length" class="empty">暂无通知</div>

      <div v-else class="list">
        <div
          class="item"
          v-for="n in notifications"
          :key="n.id"
          :class="{ unread: n.isRead === 0 }"
        >
          <div class="item-top">
            <div class="title clickable" @click="handleItemClick(n)">
              <span class="dot" v-if="n.isRead === 0"></span>
              {{ n.title || '通知' }}
            </div>
            <div class="meta">{{ formatTime(n.createTime) }}</div>
          </div>
          <div class="content clickable" @click="handleItemClick(n)">{{ n.content }}</div>
          <div class="item-actions">
            <button class="link" v-if="n.isRead === 0" @click.stop="handleMarkRead(n)">标记已读</button>
            <span class="read-tag" v-else>已读</span>
            <button class="link danger" @click.stop="handleDeleteNotification(n)">删除</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import {
  getMyNotifications,
  getUnreadNotificationCount,
  markAllNotificationsAsRead,
  markNotificationAsRead,
  deleteNotification,
  deleteReadNotifications
} from '../api/notification'
import eventBus from '../utils/eventBus'
import { startListPolling, stopListPolling } from '../utils/notificationPolling'

export default {
  name: 'Notifications',
  data() {
    return {
      loading: false,
      notifications: [],
      unreadCount: 0
    }
  },
  computed: {
    hasReadNotifications() {
      return this.notifications.some(n => n.isRead === 1)
    }
  },
  mounted() {
    this.fetchData()
    // 消息通知：AJAX 异步轮询刷新列表（本页打开时定时拉取）
    this._stopListPolling = startListPolling((list) => {
      this.notifications = Array.isArray(list) ? list : []
      this.unreadCount = this.notifications.filter(n => n.isRead === 0).length
      eventBus.emit('updateNotificationCount')
    })
  },
  beforeUnmount() {
    if (typeof this._stopListPolling === 'function') this._stopListPolling()
    stopListPolling()
  },
  methods: {
    async fetchData() {
      this.loading = true
      try {
        const [list, count] = await Promise.all([
          getMyNotifications(),
          getUnreadNotificationCount()
        ])
        this.notifications = Array.isArray(list) ? list : (list?.records || [])
        this.unreadCount = Number(count) || 0
        eventBus.emit('updateNotificationCount')
      } catch (e) {
        console.error('获取通知失败:', e)
        this.notifications = []
        this.unreadCount = 0
      } finally {
        this.loading = false
      }
    },
    formatTime(t) {
      if (!t) return ''
      try {
        const d = new Date(t)
        if (Number.isNaN(d.getTime())) return String(t)
        const pad = (n) => String(n).padStart(2, '0')
        return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`
      } catch {
        return String(t)
      }
    },
    async handleMarkRead(n) {
      if (!n?.id) return
      try {
        await markNotificationAsRead(n.id)
        n.isRead = 1
        this.unreadCount = Math.max(0, (Number(this.unreadCount) || 0) - 1)
        eventBus.emit('updateNotificationCount')
      } catch (e) {
        console.error('标记已读失败:', e)
      }
    },
    handleItemClick(n) {
      if (!n?.id) return
      if (n.isRead === 0) {
        markNotificationAsRead(n.id).then(() => {
          n.isRead = 1
          this.unreadCount = Math.max(0, (Number(this.unreadCount) || 0) - 1)
          eventBus.emit('updateNotificationCount')
        }).catch(() => {})
      }
      if (n.linkType === 'order' && n.linkId) {
        this.$router.push('/order/' + n.linkId)
        return
      }
      this.$router.push('/notice/' + n.id)
    },
    async handleMarkAllRead() {
      try {
        await markAllNotificationsAsRead()
        this.notifications = this.notifications.map((x) => ({ ...x, isRead: 1 }))
        this.unreadCount = 0
        eventBus.emit('updateNotificationCount')
      } catch (e) {
        console.error('全部已读失败:', e)
      }
    },
    async handleDeleteNotification(notification) {
      try {
        await deleteNotification(notification.id)
        // 从列表中移除删除的通知
        this.notifications = this.notifications.filter(n => n.id !== notification.id)
        // 如果删除的是未读通知，更新未读计数
        if (notification.isRead === 0) {
          this.unreadCount = Math.max(0, this.unreadCount - 1)
          eventBus.emit('updateNotificationCount')
        }
      } catch (e) {
        console.error('删除通知失败:', e)
      }
    },
    async handleDeleteRead() {
      try {
        const count = await deleteReadNotifications()
        // 从列表中移除所有已读通知
        this.notifications = this.notifications.filter(n => n.isRead === 0)
        eventBus.emit('updateNotificationCount')
      } catch (e) {
        console.error('删除已读通知失败:', e)
      }
    }
  }
}
</script>

<style scoped>
.notifications {
  padding: 10px 0;
}

.header-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.header-row h2 {
  font-size: 18px;
  color: #333;
}

.actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.unread {
  color: #e74c3c;
  font-weight: 600;
}

.btn {
  border: 1px solid #e74c3c;
  background: #e74c3c;
  color: #fff;
  padding: 6px 10px;
  border-radius: 6px;
  cursor: pointer;
  font-size: 13px;
}

.btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-secondary {
  background: #fff;
  color: #e74c3c;
}

.loading,
.empty {
  background: #fff;
  padding: 14px;
  border-radius: 8px;
  color: #666;
}

.list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.item {
  background: #fff;
  border-radius: 10px;
  padding: 12px 12px;
  border: 1px solid #eee;
}

.item.unread {
  border-color: rgba(231, 76, 60, 0.35);
  box-shadow: 0 2px 8px rgba(231, 76, 60, 0.08);
}

.item-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 6px;
}

.title {
  font-weight: 700;
  color: #333;
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #e74c3c;
  display: inline-block;
}

.meta {
  font-size: 12px;
  color: #999;
}

.content {
  color: #555;
  line-height: 1.6;
  white-space: pre-wrap;
}

.clickable {
  cursor: pointer;
}

.clickable:hover {
  color: #e74c3c;
}

.item-actions {
  margin-top: 8px;
  display: flex;
  justify-content: flex-end;
}

.link {
  border: none;
  background: transparent;
  color: #e74c3c;
  cursor: pointer;
  font-size: 13px;
  margin-left: 12px;
}

.link.danger {
  color: #dc3545;
}

.read-tag {
  color: #999;
  font-size: 13px;
  margin-left: 12px;
}

.btn-danger {
  background: #dc3545;
  border-color: #dc3545;
  color: white;
  margin-left: 8px;
}
</style>

