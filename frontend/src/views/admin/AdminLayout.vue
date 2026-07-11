<template>
  <div class="admin-layout">
    <aside class="sidebar">
      <div class="brand">
        <div class="title">{{ isMerchant ? '商家工作台' : '管理员模块' }}</div>
        <div class="sub">牛肉销售平台</div>
      </div>

      <template v-if="!isMerchant">
        <div class="menu-group">
          <div class="group-title">用户管理</div>
          <router-link class="menu-item" to="/admin/users">用户管理</router-link>
          <router-link class="menu-item" to="/admin/user-delete">已注销用户</router-link>
        </div>
      </template>

      <div class="menu-group">
        <div class="group-title">订单与发货</div>
        <router-link class="menu-item" to="/admin/orders">订单管理</router-link>
      </div>

      <template v-if="!isMerchant">
        <div class="menu-group">
          <div class="group-title">系统管理</div>
          <router-link class="menu-item" to="/admin/system-home">首页界面设置</router-link>
          <router-link class="menu-item" to="/admin/system-basic">基本信息设置</router-link>
          <router-link class="menu-item" to="/admin/coupons">优惠券管理</router-link>
        </div>

        <div class="menu-group">
          <div class="group-title">牛肉信息管理</div>
          <router-link class="menu-item" to="/admin/products">牛肉信息录入/修改/删除</router-link>
          <router-link class="menu-item" to="/admin/categories">牛肉分类</router-link>
        </div>

        <div class="menu-group">
          <div class="group-title">数据统计</div>
          <router-link class="menu-item" to="/admin/stats">详情统计</router-link>
        </div>

        <div class="menu-group">
          <div class="group-title">系统监控</div>
          <router-link class="menu-item" to="/admin/logs">操作日志</router-link>
        </div>
      </template>

      <div class="menu-group">
        <button class="logout" @click="logout">退出登录</button>
      </div>
    </aside>

    <main class="main">
      <router-view />
    </main>
  </div>
</template>

<script>
import { getCurrentUser } from '../../api/user'

export default {
  name: 'AdminLayout',
  data() {
    return { isMerchant: false }
  },
  async mounted() {
    try {
      const me = await getCurrentUser()
      if (!me || (Number(me.role) !== 1 && Number(me.role) !== 2)) {
        this.$router.replace('/')
      } else {
        localStorage.setItem('role', String(me.role))
        this.isMerchant = Number(me.role) === 2
      }
    } catch (e) {
      this.$router.replace('/login')
    }
  },
  methods: {
    logout() {
      localStorage.removeItem('token')
      localStorage.removeItem('userId')
      localStorage.removeItem('userInfo')
      localStorage.removeItem('role')
      this.$router.replace('/login')
    }
  }
}
</script>

<style scoped>
.admin-layout {
  display: flex;
  min-height: 100vh;
  gap: 12px;
  padding: 6px;
  background-color: #f5f5f5;
}

.sidebar {
  width: 260px;
  background: #fff;
  border-radius: 10px;
  padding: 14px;
  border: 1px solid #eee;
}

.brand {
  padding: 10px 10px 14px;
  border-bottom: 1px solid #f1f1f1;
  margin-bottom: 12px;
}

.title {
  font-weight: 800;
  color: #e74c3c;
  font-size: 16px;
}

.sub {
  color: #999;
  font-size: 12px;
  margin-top: 4px;
}

.menu-group {
  margin-top: 14px;
}

.group-title {
  font-size: 12px;
  color: #999;
  margin: 6px 8px;
}

.menu-item {
  display: block;
  padding: 10px 10px;
  border-radius: 8px;
  color: #333;
  text-decoration: none;
  transition: background 0.2s, color 0.2s;
}

.menu-item.router-link-active {
  background: rgba(231, 76, 60, 0.1);
  color: #e74c3c;
  font-weight: 700;
}

.menu-item:hover {
  background: #fafafa;
}

.logout {
  width: 100%;
  border: 1px solid #eee;
  background: #fff;
  border-radius: 8px;
  padding: 10px 10px;
  cursor: pointer;
}

.logout:hover {
  border-color: rgba(231, 76, 60, 0.3);
}

.main {
  flex: 1;
  background: #fff;
  border-radius: 10px;
  border: 1px solid #eee;
  padding: 14px;
  max-width: none;
  margin: 0;
  width: auto;
}
</style>

