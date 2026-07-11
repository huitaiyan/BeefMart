<template>
  <div class="page">
    <h2>基本信息设置</h2>
    <div class="card">
      <div class="form">
        <div class="row">
          <label>站点名称</label>
          <input v-model="form.site_name" type="text" placeholder="如：牛肉销售平台">
        </div>
        <div class="row">
          <label>站点描述</label>
          <input v-model="form.site_description" type="text" placeholder="如：专业的牛肉销售平台">
        </div>
        <div class="row">
          <label>客服电话</label>
          <input v-model="form.service_phone" type="text" placeholder="选填">
        </div>
        <div class="row">
          <label>客服微信</label>
          <input v-model="form.service_wechat" type="text" placeholder="选填">
        </div>
        <div class="row">
          <label>全局公告</label>
          <textarea v-model="form.global_notice" rows="3" placeholder="选填，首页顶部可展示"></textarea>
        </div>
        <div class="row row-inline">
          <label>
            <input v-model="form.global_notice_enabled" type="checkbox" true-value="1" false-value="0">
            启用全局公告
          </label>
        </div>
        <div class="row">
          <label>ICP 备案号</label>
          <input v-model="form.icp_no" type="text" placeholder="选填，页脚展示">
        </div>
        <div class="row">
          <label>公安备案号</label>
          <input v-model="form.police_no" type="text" placeholder="选填，页脚展示">
        </div>
        <div class="actions">
          <button class="btn" :disabled="saving" @click="load">刷新</button>
          <button class="btn btn-primary" :disabled="saving" @click="save">保存</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { getConfigBasic, putConfigBasic } from '../../api/admin'

const EMPTY = {
  site_name: '',
  site_description: '',
  service_phone: '',
  service_wechat: '',
  global_notice: '',
  global_notice_enabled: '0',
  icp_no: '',
  police_no: ''
}

export default {
  name: 'AdminSystemBasic',
  data() {
    return {
      form: { ...EMPTY },
      saving: false
    }
  },
  mounted() {
    this.load()
  },
  methods: {
    async load() {
      try {
        const res = await getConfigBasic()
        const d = res && res.data ? res.data : res
        if (d && typeof d === 'object') {
          this.form = { ...EMPTY, ...d }
          if (this.form.global_notice_enabled !== '1') this.form.global_notice_enabled = '0'
        }
      } catch (e) {
        console.error(e)
        this.$message.error('加载失败')
      }
    },
    async save() {
      this.saving = true
      try {
        await putConfigBasic({ ...this.form })
        this.$message.success('保存成功')
      } catch (e) {
        this.$message.error(e.response?.data?.message || e.message || '保存失败')
      } finally {
        this.saving = false
      }
    }
  }
}
</script>

<style scoped>
.page { padding: 6px; }
.card { margin-top: 12px; background:#fff; border:1px solid #eee; border-radius:10px; padding: 16px; }
.tip { color:#666; font-size: 13px; margin-bottom: 16px; }
.tip code { background:#f5f5f5; padding: 2px 6px; border-radius: 4px; }
.form .row { margin-bottom: 14px; }
.form label { display: block; margin-bottom: 6px; font-size: 13px; color:#333; }
.form .row-inline label { display: flex; align-items: center; gap: 8px; }
.form input[type="text"], .form textarea { width: 100%; max-width: 480px; padding: 8px 10px; border: 1px solid #ddd; border-radius: 6px; box-sizing: border-box; }
.form textarea { resize: vertical; }
.actions { display: flex; gap: 10px; margin-top: 20px; }
.btn { padding: 8px 16px; border: 1px solid #ddd; background:#fff; border-radius: 6px; cursor: pointer; }
.btn:disabled { opacity: 0.6; cursor: not-allowed; }
.btn-primary { background:#e74c3c; color:#fff; border-color:#e74c3c; }
</style>
