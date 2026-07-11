<template>
  <div class="page">
    <div class="header">
      <h2>用户管理</h2>
      <div class="actions">
        <input class="input" v-model="keyword" placeholder="搜索用户名/姓名/手机号/邮箱" />
        <button class="btn" @click="doSearch">搜索</button>
        <button class="btn btn-secondary" @click="openCreate">新增用户</button>
      </div>
    </div>

    <div v-if="loading" class="card">加载中...</div>

    <div v-else class="card">
      <table class="table">
        <thead>
          <tr>
            <th>ID</th>
            <th>头像</th>
            <th>用户名</th>
            <th>姓名</th>
            <th>手机号</th>
            <th>角色</th>
            <th>状态</th>
            <th>创建时间</th>
            <th style="width: 160px;">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="u in users" :key="u.id">
            <td>{{ u.id }}</td>
            <td>
              <div class="avatar-display" v-if="u.avatar">
                <img :src="u.avatar" alt="用户头像" style="width: 40px; height: 40px; border-radius: 50%; object-fit: cover;" />
              </div>
              <div class="avatar-placeholder" v-else>
                <span style="display: inline-block; width: 40px; height: 40px; border-radius: 50%; background-color: #f0f0f0; text-align: center; line-height: 40px; color: #999;">无</span>
              </div>
            </td>
            <td>{{ u.username }}</td>
            <td>{{ u.name }}</td>
            <td>{{ maskPhone(u.phone) }}</td>
            <td>
              <span class="tag" :class="u.role === 1 ? 'tag-admin' : 'tag-user'">
                {{ u.role === 1 ? '管理员' : '用户' }}
              </span>
            </td>
            <td>
              <span class="tag" :class="(u.status === 1) ? 'tag-cancelled' : 'tag-normal'">
                {{ (u.status === 1) ? '已注销' : '正常' }}
              </span>
            </td>
            <td>{{ u.createTime }}</td>
            <td>
              <template v-if="u.status === 1">
                <span class="muted">已注销，不可操作</span>
              </template>
              <template v-else>
                <button class="link" @click="openVerifyThenEdit(u)">编辑</button>
                <button class="link" @click="openResetPwd(u)">重置密码</button>
                <button class="link danger" @click="openDelete(u)">注销</button>
              </template>
            </td>
          </tr>
        </tbody>
      </table>

      <div class="pager">
        <button class="btn btn-secondary" :disabled="page <= 1" @click="prev">上一页</button>
        <span>第 {{ page }} / {{ totalPages }} 页</span>
        <button class="btn btn-secondary" :disabled="page >= totalPages" @click="next">下一页</button>
      </div>
    </div>

    <!-- 新增用户 -->
    <div v-if="showCreate" class="modal-mask" @click.self="closeCreate">
      <div class="modal">
        <h3>新增用户</h3>
        <div class="form">
          <div style="text-align:center;margin-bottom:12px;">
            <div v-if="createForm.avatar" style="display:inline-block;">
              <img :src="createForm.avatar" style="width:80px;height:80px;border-radius:50%;object-fit:cover;" />
              <br/><button class="btn btn-secondary small" @click="createForm.avatar=''">移除</button>
            </div>
            <div v-else>
              <input type="file" accept="image/*" @change="handleCreateAvatar" ref="createAvatarInput" style="display:none;" />
              <button class="btn btn-secondary" @click="$refs.createAvatarInput.click()">上传头像</button>
            </div>
          </div>
          <label>用户名 <span style="color:#e74c3c">*</span></label>
          <input class="input" v-model="createForm.username" placeholder="必填" />
          <label>密码 <span style="color:#e74c3c">*</span></label>
          <input class="input" type="password" v-model="createForm.password" placeholder="必填" />
          <label>姓名</label><input class="input" v-model="createForm.name" />
          <label>手机号</label><input class="input" v-model="createForm.phone" />
          <label>邮箱</label><input class="input" v-model="createForm.email" />
          <label>角色</label>
          <select class="input" v-model.number="createForm.role">
            <option :value="0">用户</option><option :value="1">管理员</option>
          </select>
        </div>
        <div class="footer">
          <button class="btn btn-secondary" @click="closeCreate">取消</button>
          <button class="btn" @click="doCreate" :disabled="createSubmitting">{{ createSubmitting ? '创建中...' : '创建' }}</button>
        </div>
      </div>
    </div>

    <div v-if="showEdit" class="modal-mask" @click.self="closeEdit">
      <div class="modal">
        <h3>编辑用户</h3>
        <div class="form">
          <!-- Avatar upload section -->
          <div class="user-avatar-section" style="text-align: center; margin-bottom: 16px;">
            <div class="avatar-display" v-if="editForm.avatar" style="display: inline-block;">
              <img :src="editForm.avatar" alt="用户头像" style="width: 100px; height: 100px; border-radius: 50%; object-fit: cover;" />
              <button class="btn btn-secondary small" @click="editForm.avatar = ''" style="margin-top: 8px;">移除</button>
            </div>
            <div class="avatar-upload-area" v-else style="display: inline-block;">
              <input type="file" accept="image/*" @change="handleAvatarUpload('edit', $event)" style="display: none;" ref="editAvatarInput" />
              <button class="btn btn-secondary" @click="$refs.editAvatarInput.click()">上传头像</button>
            </div>
          </div>
          
          <!-- Username input (editable) -->
          <label>用户名</label>
          <input class="input" v-model="editForm.username" />
          
          <label>姓名</label>
          <input class="input" v-model="editForm.name" />
          <label>手机号</label>
          <input class="input" v-model="editForm.phone" />
          <label>邮箱</label>
          <input class="input" v-model="editForm.email" />
          <label>角色</label>
          <select class="input" v-model.number="editForm.role">
            <option :value="0">用户</option>
            <option :value="1">管理员</option>
          </select>

        </div>
        <div class="footer">
          <button class="btn btn-secondary" @click="closeEdit">取消</button>
          <button class="btn" @click="saveEdit">保存</button>
        </div>
      </div>
    </div>

    <!-- 修改用户前验证：被修改用户手机验证码 + 管理员密码 -->
    <div v-if="showVerify" class="modal-mask" @click.self="closeVerify">
      <div class="modal">
        <h3>验证身份</h3>
        <p class="hint">修改用户信息前需完成验证：输入正确验证码，并输入管理员密码。</p>
        <div class="form">
          <div class="code-row" style="display: flex; gap: 8px; align-items: center;">
            <div style="flex: 1;">
              <label>验证码</label>
              <input class="input" v-model="verifyCode" placeholder="请输入验证码" maxlength="4" />
            </div>
            <div style="margin-top: 20px;">
              <span class="displayed-code" @click="generateVerifyCode" title="点击刷新验证码" style="cursor: pointer; user-select: none; padding: 8px 16px; background-color: #f8f9fa; border: 1px solid #e74c3c; border-radius: 4px; color: #e74c3c; font-weight: bold; font-size: 16px; letter-spacing: 4px; min-width: 100px; text-align: center; display: inline-block;">{{ displayedVerifyCode }}</span>
            </div>
          </div>
          <label>管理员密码</label>
          <input class="input" type="password" v-model="verifyAdminPassword" placeholder="请输入当前管理员密码" />
        </div>
        <div class="footer">
          <button class="btn btn-secondary" @click="closeVerify">取消</button>
          <button class="btn" @click="doVerifyThenEdit">确认</button>
        </div>
      </div>
    </div>

    <div v-if="showPwd" class="modal-mask" @click.self="closeResetPwd">
      <div class="modal">
        <h3>重置密码</h3>
        <div class="form">
          <div class="hint">用户：{{ pwdUser?.username }}</div>
          <label>用户手机号</label>
          <input class="input" :value="maskPhone(pwdUser?.phone)" disabled />
          <div class="code-row" style="display: flex; gap: 8px; align-items: center;">
            <div style="flex: 1;">
              <label>验证码</label>
              <input class="input" v-model="verificationCode" placeholder="请输入验证码" maxlength="4" />
            </div>
            <div style="margin-top: 20px;">
              <span class="displayed-code" @click="generateCode" title="点击刷新验证码" style="cursor: pointer; user-select: none; padding: 8px 16px; background-color: #f8f9fa; border: 1px solid #e74c3c; border-radius: 4px; color: #e74c3c; font-weight: bold; font-size: 16px; letter-spacing: 4px; min-width: 100px; text-align: center; display: inline-block;">{{ displayedCode }}</span>
            </div>
          </div>
          <label>新密码</label>
          <input class="input" type="password" v-model="newPassword" placeholder="请输入新密码" />
          <label>管理员密码</label>
          <input class="input" type="password" v-model="adminPassword" placeholder="请输入当前管理员密码" />
        </div>
        <div class="footer">
          <button class="btn btn-secondary" @click="closeResetPwd">取消</button>
          <button class="btn" @click="doResetPwd">确定</button>
        </div>
      </div>
    </div>

    <!-- 注销用户（三层验证） -->
    <div v-if="showDelete" class="modal-mask" @click.self="closeDelete">
      <div class="modal">
        <h3>注销用户</h3>
        <div class="warn-box">⚠️ 此操作不可撤销，已注销用户将无法登录</div>
        <div class="form">
          <p style="margin:0;font-size:13px;">即将注销：<b>{{ deleteUser?.username }}</b>（{{ deleteUser?.name || '-' }}）</p>
          <label>输入用户手机号确认 <span style="color:#e74c3c">*</span></label>
          <input class="input" v-model="deleteConfirmPhone" placeholder="请输入用户的手机号" />
          <label>管理员密码 <span style="color:#e74c3c">*</span></label>
          <input class="input" type="password" v-model="deleteAdminPwd" placeholder="请输入您的管理员密码" />
          <label>验证码 <span style="color:#e74c3c">*</span></label>
          <div style="display:flex;gap:8px;align-items:center;">
            <input class="input" style="flex:1;min-width:0;" v-model="deleteCode" placeholder="输入右侧验证码" maxlength="4" />
            <span class="verify-code" @click="genDeleteCode">{{ deleteDisplayCode }}</span>
          </div>
        </div>
        <div class="footer">
          <button class="btn btn-secondary" @click="closeDelete">取消</button>
          <button class="btn btn-danger" @click="confirmDelete" :disabled="deleteSubmitting">{{ deleteSubmitting ? '注销中...' : '确认注销' }}</button>
        </div>
      </div>
    </div>

  </div>
</template>

<script>
import { adminUserPage, adminCreateUser, adminUpdateUser, adminResetUserPassword, adminVerifyEditUser, adminDeleteUser, uploadImageToOss } from '../../api/admin'

export default {
  name: 'AdminUsers',
  data() {
    return {
      loading: false,
      keyword: '',
      page: 1,
      size: 10,
      total: 0,
      users: [],
      showCreate: false,
      createForm: { username: '', password: '', name: '', phone: '', email: '', role: 0, avatar: '' },
      createSubmitting: false,
      showEdit: false,
      editForm: { id: null, username: '', name: '', phone: '', email: '', role: 0, avatar: '' },
      currentUser: null,
      showPwd: false,
      pwdUser: null,
      newPassword: '',
      verificationCode: '',
      showVerify: false,
      verifyUser: null,
      verifyCode: '',
      displayedVerifyCode: '',
      displayedCode: '',
      verifyAdminPassword: '',
      adminPassword: '',
      showDelete: false,
      deleteUser: null,
      deleteConfirmPhone: '',
      deleteAdminPwd: '',
      deleteCode: '',
      deleteDisplayCode: '',
      deleteSubmitting: false
    }
  },
  computed: {
    totalPages() {
      const t = Math.ceil((Number(this.total) || 0) / this.size)
      return t <= 0 ? 1 : t
    }
  },
  mounted() {
    this.fetchData()
  },
  methods: {
    // 手机号掩码处理：将第四位到第七位替换为****
    maskPhone(phone) {
      if (!phone || typeof phone !== 'string' || phone.length < 7) {
        return phone
      }
      return phone.substring(0, 3) + '****' + phone.substring(7)
    },
    async fetchData() {
      this.loading = true
      try {
        const res = await adminUserPage({ page: this.page, size: this.size, keyword: this.keyword || undefined, excludeCancelled: true })
        this.users = res?.records || []
        this.total = res?.total || 0
      } catch (e) {
        console.error(e)
        this.users = []
        this.total = 0
      } finally {
        this.loading = false
      }
    },
    doSearch() {
      this.page = 1
      this.fetchData()
    },
    prev() {
      if (this.page > 1) {
        this.page--
        this.fetchData()
      }
    },
    next() {
      if (this.page < this.totalPages) {
        this.page++
        this.fetchData()
      }
    },
    openCreate() {
      this.createForm = { username: '', password: '', name: '', phone: '', email: '', role: 0, avatar: '' }
      this.createSubmitting = false
      this.showCreate = true
    },
    closeCreate() { this.showCreate = false },
    async doCreate() {
      if (!this.createForm.username || !this.createForm.password) { this.$message?.warning?.('用户名和密码必填'); return }
      this.createSubmitting = true
      try {
        await adminCreateUser(this.createForm)
        this.$message?.success?.('用户创建成功')
        this.showCreate = false
        this.fetchData()
      } catch (e) { this.$message?.error?.(e?.response?.data?.message || '创建失败') }
      finally { this.createSubmitting = false }
    },
    async handleCreateAvatar(e) {
      const f = e.target.files[0]; if (!f) return
      try { const res = await uploadImageToOss(f); this.createForm.avatar = res.url } catch (er) { console.error(er) }
      e.target.value = ''
    },
    openEdit(u) {
      this.currentUser = u
      this.editForm = {
        id: u.id,
        username: u.username || '',
        name: u.name || '',
        phone: u.phone || '',
        email: u.email || '',
        role: Number(u.role) || 0,
        avatar: u.avatar || ''
      }
      this.showEdit = true
    },
    openVerifyThenEdit(u) {
      if (!u.phone || String(u.phone).trim() === '') {
        this.$message?.warning?.('该用户未绑定手机号，无法进行验证')
        return
      }
      this.verifyUser = u
      this.verifyCode = ''
      this.verifyAdminPassword = ''
      this.generateVerifyCode()
      this.showVerify = true
    },
    closeVerify() {
      this.showVerify = false
      this.verifyUser = null
      this.verifyCode = ''
      this.displayedVerifyCode = ''
      this.verifyAdminPassword = ''
    },
    generateVerifyCode() {
      // 生成4位随机验证码（0-9、a-z、A-Z）
      const chars = '0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ'
      let code = ''
      for (let i = 0; i < 4; i++) {
        code += chars.charAt(Math.floor(Math.random() * chars.length))
      }
      this.displayedVerifyCode = code
      console.log('生成的验证码:', code)
    },
    async doVerifyThenEdit() {
      if (!this.verifyUser?.id) {
        this.$message?.warning?.('用户信息错误')
        return
      }

      if (!this.verifyAdminPassword) {
        this.$message?.warning?.('请输入管理员密码')
        this.generateVerifyCode()
        return
      }
      if (!this.verifyCode) {
        this.$message?.warning?.('请输入验证码')
        this.generateVerifyCode()
        return
      }
      if (this.verifyCode.length !== 4) {
        this.$message?.warning?.('验证码应为4位（0-9、a-z、A-Z）')
        this.generateVerifyCode()
        return
      }
      // 验证用户输入的验证码（不区分大小写）
      if (this.verifyCode.toLowerCase() !== this.displayedVerifyCode.toLowerCase()) {
        this.$message?.error?.('验证码错误，请重新输入')
        this.generateVerifyCode()
        this.verifyCode = ''
        return
      }
      try {
        await adminVerifyEditUser(this.verifyUser.id, this.verifyCode.trim(), this.verifyAdminPassword)
        const u = this.verifyUser
        this.closeVerify()
        this.openEdit(u)
      } catch (e) {
        const msg = e?.response?.data?.message || e?.message || '验证失败'
        this.$message?.error?.(msg)
        this.generateVerifyCode()
      }
    },
    closeEdit() {
      this.showEdit = false
      this.currentUser = null
    },
    async saveEdit() {
      try {
        await adminUpdateUser(this.editForm)
        this.showEdit = false
        this.fetchData()
      } catch (e) {
        console.error(e)
      }
    },
    openResetPwd(u) {
      this.pwdUser = u
      this.newPassword = ''
      this.verificationCode = ''
      this.generateCode()
      this.showPwd = true
    },
    closeResetPwd() {
      this.showPwd = false
      this.pwdUser = null
      this.newPassword = ''
      this.verificationCode = ''
      this.adminPassword = ''
    },
    generateCode() {
      // 生成4位随机验证码（0-9、a-z、A-Z）
      const chars = '0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ'
      let code = ''
      for (let i = 0; i < 4; i++) {
        code += chars.charAt(Math.floor(Math.random() * chars.length))
      }
      this.displayedCode = code
      console.log('生成的验证码:', code)
    },
    async doResetPwd() {

      if (!this.newPassword) {
        alert('请输入新密码')
        this.generateCode()
        return
      }
      if (!this.adminPassword) {
        alert('请输入管理员密码')
        this.generateCode()
        return
      }
      if (!this.verificationCode) {
        alert('请输入验证码')
        this.generateCode()
        return
      }
      if (this.verificationCode.length !== 4) {
        alert('验证码应为4位（0-9、a-z、A-Z）')
        this.generateCode()
        return
      }
      // 验证用户输入的验证码（不区分大小写）
      if (this.verificationCode.toLowerCase() !== this.displayedCode.toLowerCase()) {
        alert('验证码错误，请重新输入')
        this.generateCode()
        this.verificationCode = ''
        return
      }
      if (!this.pwdUser?.id || !this.pwdUser?.phone) return
      try {
        await adminResetUserPassword({ 
          userId: this.pwdUser.id, 
          newPassword: this.newPassword, 
          phone: this.pwdUser.phone, 
          verificationCode: this.verificationCode,
          adminPassword: this.adminPassword
        })
        this.closeResetPwd()
      } catch (e) {
        console.error(e)
        alert(e.response?.data?.message || '重置密码失败，请稍后重试')
        this.generateCode()
      }
    },
    openDelete(u) {
      this.deleteUser = u
      this.deleteConfirmPhone = ''
      this.deleteAdminPwd = ''
      this.deleteCode = ''
      this.deleteSubmitting = false
      this.genDeleteCode()
      this.showDelete = true
    },
    closeDelete() { this.showDelete = false; this.deleteUser = null },
    genDeleteCode() {
      const chars = '0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ'
      let c = ''
      for (let i = 0; i < 4; i++) c += chars.charAt(Math.floor(Math.random() * chars.length))
      this.deleteDisplayCode = c
    },
    async confirmDelete() {
      if (this.deleteConfirmPhone !== this.deleteUser?.phone) { this.$message?.warning?.('手机号输入不正确'); return }
      if (!this.deleteAdminPwd) { this.$message?.warning?.('请输入管理员密码'); return }
      if (this.deleteCode.toLowerCase() !== this.deleteDisplayCode.toLowerCase()) { this.$message?.error?.('验证码错误'); this.genDeleteCode(); this.deleteCode = ''; return }
      this.deleteSubmitting = true
      try {
        await adminDeleteUser(this.deleteUser.id, { phone: this.deleteUser.phone, verificationCode: this.deleteCode, adminPassword: this.deleteAdminPwd })
        this.$message?.success?.('用户已注销')
        this.showDelete = false
        this.fetchData()
      } catch (e) { this.$message?.error?.(e?.response?.data?.message || '注销失败'); this.genDeleteCode(); this.deleteCode = '' }
      finally { this.deleteSubmitting = false }
    },
    async handleAvatarUpload(type, event) {
      const file = event.target.files[0]
      if (!file) return
      
      try {
        const res = await uploadImageToOss(file)
        if (type === 'edit') {
          this.editForm.avatar = res.url
        }
      } catch (e) {
        console.error('头像上传失败:', e)
      }
      
      // 清空文件输入，以便可以重复选择同一个文件
      event.target.value = ''
    }
  }
}
</script>

<style scoped>
.page { padding: 6px; }
.header { display:flex; justify-content:space-between; align-items:center; margin-bottom: 12px; }
.actions { display:flex; gap: 8px; align-items:center; }
.input { border:1px solid #ddd; border-radius: 8px; padding: 8px 10px; min-width: 240px; }
.btn { border:1px solid #e74c3c; background:#e74c3c; color:#fff; border-radius: 8px; padding: 8px 12px; cursor:pointer; }
.btn-secondary { background:#fff; color:#e74c3c; }
.card { background:#fff; border:1px solid #eee; border-radius:10px; padding: 12px; }
.table { width:100%; border-collapse: collapse; }
.table th, .table td { border-bottom:1px solid #f0f0f0; padding: 10px 8px; text-align:left; font-size: 13px; }
.link { border:none; background:transparent; color:#e74c3c; cursor:pointer; margin-right: 8px; }
.pager { display:flex; justify-content:flex-end; gap: 10px; align-items:center; padding-top: 10px; }
.tag { display:inline-block; padding: 2px 8px; border-radius: 999px; font-size: 12px; }
.tag-admin { background: rgba(231,76,60,0.12); color:#e74c3c; }
.tag-user { background:#f4f4f4; color:#666; }
.tag-normal { background: #e8f5e9; color: #2e7d32; }
.tag-cancelled { background: #ffebee; color: #c62828; }
.muted { color: #999; font-size: 12px; }
.modal-mask { position: fixed; inset: 0; background: rgba(0,0,0,0.35); display:flex; align-items:center; justify-content:center; z-index: 2000; }
.modal { width: 520px; background:#fff; border-radius: 12px; padding: 14px; }
.form { display:grid; grid-template-columns: 1fr; gap: 8px; margin-top: 10px; }
.footer { display:flex; justify-content:flex-end; gap: 10px; margin-top: 12px; }
.displayed-code { display: block; margin-bottom: 6px; font-size: 13px; color: #e74c3c; font-weight: 600; }
.code-row { display:flex; gap: 8px; align-items:flex-start; }
.code-row .input { min-width: 0; }
.hint { color:#999; font-size: 12px; margin-bottom: 6px; }
.avatar-upload {
  margin-top: 8px;
}
.avatar-preview {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: 4px;
}
.avatar-preview img {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  object-fit: cover;
}
.avatar-upload-area {
  margin-top: 4px;
}
.btn.small { padding: 4px 8px; font-size: 12px; }
.btn-danger { background: #c0392b; border-color: #c0392b; }
.danger { color: #c0392b !important; }
.warn-box { background: #fff3cd; border: 1px solid #ffeeba; border-radius: 8px; padding: 10px 12px; font-size: 13px; color: #856404; margin-bottom: 10px; }
.verify-code { background: #f8f9fa; border: 1px solid #e74c3c; border-radius: 4px; padding: 8px 14px; font-family: monospace; font-size: 16px; letter-spacing: 4px; cursor: pointer; user-select: none; color: #e74c3c; font-weight: bold; min-width: 90px; text-align: center; }

</style>