<template>
  <div class="notice-detail">
    <div v-if="loading" class="loading">加载中...</div>
    <div v-else-if="err" class="err">{{ err }}</div>
    <div v-else class="card">
      <h1 class="title">{{ notice.title || '公告' }}</h1>
      <div class="meta" v-if="notice.createTime">{{ formatTime(notice.createTime) }}</div>
      <div class="content">{{ notice.content || '' }}</div>
      <div class="actions">
        <router-link to="/notifications" class="btn">返回通知列表</router-link>
      </div>
    </div>
  </div>
</template>

<script>
import { getNotificationById } from '../api/notification'

export default {
  name: 'NoticeDetail',
  data() {
    return {
      notice: {},
      loading: true,
      err: ''
    }
  },
  methods: {
    formatTime(t) {
      if (!t) return ''
      try {
        const d = new Date(t)
        if (Number.isNaN(d.getTime())) return String(t)
        return d.toLocaleString('zh-CN')
      } catch {
        return String(t)
      }
    },
    async fetch() {
      const id = this.$route.params.id
      if (!id) {
        this.err = '无效的公告ID'
        this.loading = false
        return
      }
      this.loading = true
      this.err = ''
      try {
        const r = await getNotificationById(id)
        this.notice = r || {}
      } catch (e) {
        this.err = (e.response && e.response.status === 404) ? '公告不存在或无权查看' : (e.message || '加载失败')
        this.notice = {}
      } finally {
        this.loading = false
      }
    }
  },
  watch: {
    '$route.params.id'() {
      this.fetch()
    }
  },
  mounted() {
    this.fetch()
  }
}
</script>

<style scoped>
.notice-detail { padding: 20px 0; }
.loading, .err { text-align: center; padding: 40px; color: #666; }
.err { color: #e74c3c; }
.card {
  background: #fff;
  border-radius: 10px;
  padding: 24px;
  max-width: 720px;
  margin: 0 auto;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}
.title { font-size: 22px; color: #333; margin-bottom: 12px; }
.meta { font-size: 13px; color: #999; margin-bottom: 20px; }
.content { font-size: 15px; line-height: 1.8; color: #444; white-space: pre-wrap; }
.actions { margin-top: 24px; }
.btn {
  display: inline-block;
  padding: 10px 20px;
  border: 1px solid #e74c3c;
  color: #e74c3c;
  border-radius: 6px;
  text-decoration: none;
  font-size: 14px;
}
.btn:hover { background: #e74c3c; color: #fff; }
</style>
