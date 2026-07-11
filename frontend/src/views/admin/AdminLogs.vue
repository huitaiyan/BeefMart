<template>
  <div class="page">
    <h2>操作日志</h2>
    <div class="card">
      <div class="filters">
        <input v-model.trim="filterUsername" type="text" placeholder="按用户名搜索" class="search-input" @keyup.enter="fetchList" />
        <select v-model="filterStatus" @change="fetchList">
          <option :value="null">全部状态</option>
          <option :value="1">成功</option>
          <option :value="0">失败</option>
        </select>
        <button class="btn" @click="fetchList">查询</button>
      </div>
      <table class="table">
        <thead>
          <tr>
            <th>ID</th>
            <th>操作人</th>
            <th>模块</th>
            <th>描述</th>
            <th>方法</th>
            <th>IP</th>
            <th>耗时</th>
            <th>状态</th>
            <th>操作时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="log in list" :key="log.id">
            <td>{{ log.id }}</td>
            <td>{{ log.username || '-' }}</td>
            <td>{{ log.module || '-' }}</td>
            <td>{{ log.description || '-' }}</td>
            <td class="method-cell">{{ log.method }}</td>
            <td>{{ log.ip }}</td>
            <td>{{ log.costTime }}ms</td>
            <td>
              <span :class="log.status === 1 ? 'status-success' : 'status-fail'">
                {{ log.status === 1 ? '成功' : '失败' }}
              </span>
            </td>
            <td>{{ formatTime(log.createTime) }}</td>
            <td>
              <button class="btn btn-sm btn-detail" @click="showDetail(log)">详情</button>
            </td>
          </tr>
        </tbody>
      </table>
      <div v-if="list.length === 0 && !loading" class="empty">暂无日志</div>
      <div v-if="loading" class="loading">加载中...</div>
      <div v-if="total > size" class="pager">
        <button :disabled="page <= 1" @click="page--; fetchList()">上一页</button>
        <span>{{ page }} / {{ Math.ceil(total / size) || 1 }}</span>
        <button :disabled="page >= Math.ceil(total / size)" @click="page++; fetchList()">下一页</button>
      </div>
    </div>

    <!-- 详情弹窗 -->
    <div v-if="detailVisible" class="modal" @click.self="detailVisible = false">
      <div class="modal-content">
        <h3>日志详情</h3>
        <div class="detail-body" v-if="detailLog">
          <p><strong>操作人：</strong>{{ detailLog.username || '-' }}</p>
          <p><strong>模块：</strong>{{ detailLog.module }}</p>
          <p><strong>描述：</strong>{{ detailLog.description }}</p>
          <p><strong>方法：</strong>{{ detailLog.method }}</p>
          <p><strong>IP：</strong>{{ detailLog.ip }}</p>
          <p><strong>耗时：</strong>{{ detailLog.costTime }}ms</p>
          <p><strong>状态：</strong>{{ detailLog.status === 1 ? '成功' : '失败' }}</p>
          <p><strong>时间：</strong>{{ formatTime(detailLog.createTime) }}</p>
          <div v-if="detailLog.params">
            <p><strong>请求参数：</strong></p>
            <pre class="code-block">{{ formatJson(detailLog.params) }}</pre>
          </div>
          <div v-if="detailLog.errorMsg">
            <p><strong>错误信息：</strong></p>
            <pre class="code-block error">{{ detailLog.errorMsg }}</pre>
          </div>
        </div>
        <div class="modal-actions">
          <button class="btn btn-secondary" @click="detailVisible = false">关闭</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { adminLogPage } from '../../api/admin'

export default {
  name: 'AdminLogs',
  data() {
    return {
      list: [],
      total: 0,
      page: 1,
      size: 20,
      loading: false,
      filterUsername: '',
      filterStatus: null,
      detailVisible: false,
      detailLog: null
    }
  },
  mounted() {
    this.fetchList()
  },
  methods: {
    formatTime(t) {
      if (!t) return '-'
      const d = new Date(t)
      return isNaN(d.getTime()) ? '-' : d.toLocaleString('zh-CN')
    },
    formatJson(str) {
      try {
        return JSON.stringify(JSON.parse(str), null, 2)
      } catch (e) {
        return str
      }
    },
    async fetchList() {
      this.loading = true
      try {
        const params = { page: this.page, size: this.size }
        if (this.filterUsername) params.username = this.filterUsername
        if (this.filterStatus !== null) params.status = this.filterStatus
        const res = await adminLogPage(params)
        this.list = res.records || []
        this.total = res.total || 0
      } catch (e) {
        console.error(e)
        this.$message.error('获取日志列表失败')
        this.list = []
      } finally {
        this.loading = false
      }
    },
    showDetail(log) {
      this.detailLog = log
      this.detailVisible = true
    }
  }
}
</script>

<style scoped>
.page { padding: 6px; }
.card { margin-top: 12px; background:#fff; border:1px solid #eee; border-radius:10px; padding: 12px; }
.filters { display: flex; gap: 10px; margin-bottom: 12px; align-items: center; flex-wrap: wrap; }
.search-input { padding: 6px 10px; border: 1px solid #ddd; border-radius: 6px; min-width: 180px; }
.filters select { padding: 6px 10px; border: 1px solid #ddd; border-radius: 6px; }
.table { width: 100%; border-collapse: collapse; font-size: 13px; }
.table th, .table td { border-bottom: 1px solid #f0f0f0; padding: 10px 8px; text-align: left; }
.table th { color: #666; font-weight: 600; }
.method-cell { font-family: monospace; font-size: 12px; }
.btn { padding: 8px 14px; border: 1px solid #e74c3c; background: #e74c3c; color: #fff; border-radius: 6px; cursor: pointer; }
.btn:disabled { opacity: 0.6; cursor: not-allowed; }
.btn-secondary { background: #fff; color: #e74c3c; }
.btn-sm { padding: 4px 8px; font-size: 12px; }
.btn-detail { background: #3498db; border-color: #3498db; }
.status-success { color: #27ae60; font-weight: 600; }
.status-fail { color: #e74c3c; font-weight: 600; }
.empty, .loading { text-align: center; padding: 24px; color: #999; }
.pager { display: flex; justify-content: center; align-items: center; gap: 12px; margin-top: 16px; }

.modal { position: fixed; inset: 0; background: rgba(0,0,0,0.4); display: flex; align-items: center; justify-content: center; z-index: 1000; }
.modal-content { background: #fff; border-radius: 10px; padding: 20px; min-width: 480px; max-width: 90vw; max-height: 80vh; overflow-y: auto; }
.modal-content h3 { margin: 0 0 12px; font-size: 16px; }
.detail-body p { margin: 8px 0; font-size: 13px; }
.code-block { background: #f5f5f5; padding: 10px; border-radius: 6px; font-size: 12px; overflow-x: auto; white-space: pre-wrap; word-break: break-all; }
.code-block.error { background: #fff5f5; color: #e74c3c; }
.modal-actions { display: flex; justify-content: flex-end; gap: 10px; margin-top: 16px; }
</style>
