<template>
  <div class="app">
    <!-- 全局公告（来自基本信息设置，启用时展示） -->
    <div v-if="!isAdminRoute && globalNotice" class="global-notice">
      {{ globalNotice }}
    </div>
    <!-- 只有非管理员路由才显示导航栏 -->
    <header class="header" v-if="!isAdminRoute">
      <div class="container">
        <div class="logo">
          <h1>{{ siteName || '牛肉销售平台' }}</h1>
        </div>
        <nav class="nav">
          <div class="nav-links">
            <router-link to="/">首页</router-link>
            <router-link to="/products">商品</router-link>
            <router-link to="/cart" v-if="isLoggedIn" class="cart-link">
              购物车
              <span class="cart-badge" v-if="cartCount > 0">{{ cartCount }}</span>
            </router-link>
            <router-link to="/notifications" v-if="isLoggedIn" class="notify-link">
              通知
              <span class="notify-badge" v-if="unreadNotificationCount > 0">{{ unreadNotificationCount }}</span>
            </router-link>
            <router-link to="/orders" v-if="isLoggedIn">订单</router-link>
            <router-link to="/addresses" v-if="isLoggedIn">地址</router-link>
            <router-link to="/profile" v-if="isLoggedIn">个人中心</router-link>
            <router-link to="/login" v-else>登录/注册</router-link>
          </div>
          <!-- 顶部右侧：登录用户信息（用户名、头像、身份） -->
          <div v-if="isLoggedIn && currentUser" class="user-info">
            <img
              class="user-avatar"
              :src="currentUser.avatar || defaultAvatar"
              alt="用户头像"
            >
            <div class="user-meta">
              <div class="user-name">{{ currentUser.username || currentUser.name || '未命名用户' }}</div>
              <div class="user-role">{{ currentUser.roleName || roleNameFromCode(currentUser.role) }}</div>
            </div>
          </div>
        </nav>
      </div>
    </header>
    <main class="main">
      <router-view></router-view>
    </main>
    <!-- 只有非管理员路由才显示页脚 -->
    <footer class="footer" v-if="!isAdminRoute">
      <div class="container">
        <p>{{ siteName || '牛肉销售平台' }}</p>
        <p v-if="siteDescription" class="site-description">{{ siteDescription }}</p>
        <p v-if="servicePhone || serviceWechat" class="footer-service">
          <span v-if="servicePhone">客服电话：{{ servicePhone }}</span>
          <span v-if="serviceWechat"> | 客服微信：{{ serviceWechat }}</span>
        </p>
        <p class="copyright">© 2026 {{ siteName || '牛肉销售平台' }}. 保留所有权利.</p>
        <p v-if="icpNo || policeNo" class="footer-icp">
          <span v-if="icpNo">ICP备案号：{{ icpNo }}</span>
          <span v-if="policeNo"> | 公安备案号：{{ policeNo }}</span>
        </p>
      </div>
    </footer>
    
    <!-- 智能客服机器人入口 -->
    <div v-if="!isAdminRoute" class="smart-chat-container">
      <!-- 聊天窗口 -->
      <div class="chat-window" v-if="isChatOpen">
        <div class="chat-header">
          <h3>智能客服</h3>
          <div class="header-actions">
            <button class="common-questions-btn" @click="toggleCommonQuestions">
              {{ showCommonQuestions ? '隐藏常见问题' : '常见问题' }}
            </button>
            <button class="close-btn" @click="closeChat">×</button>
          </div>
        </div>
        <!-- 常见问题区域 -->
        <div class="chat-common-questions" v-if="showCommonQuestions">
          <h4>常见问题</h4>
          <ul>
            <li v-for="(question, index) in displayedCommonQuestions" :key="index" @click="selectCommonQuestion(question)">
              {{ question }}
            </li>
          </ul>
        </div>
        <div class="chat-messages" ref="chatMessages">
          <!-- 合并消息列表，按时间顺序显示 -->
          <div 
            v-for="(msg, index) in combinedMessages" 
            :key="index"
            :class="['message', msg.type === 'system' ? 'system-message' : 'user-message']"
          >
            <div class="message-content">
              {{ msg.content }}
            </div>
          </div>
        </div>
        <div class="chat-input">
          <input 
            type="text" 
            v-model="inputMessage" 
            placeholder="请输入您的问题..." 
            @keyup.enter="sendMessage"
          >
          <button class="send-btn" @click="sendMessage">发送</button>
        </div>
      </div>
      <!-- 悬浮聊天按钮 -->
      <button class="chat-toggle-btn" @click="toggleChat">
        <span class="chat-icon">💬</span>
        <span class="chat-text">智能客服</span>
      </button>
    </div>
  </div>
</template>

<script>
import { getCartCount } from './api/cart'
import { getUnreadNotificationCount } from './api/notification'
import { getConfigBasic } from './api/config'
import { chatWithRobot } from './api/smart'
import { getCurrentUser } from './api/user'
import eventBus from './utils/eventBus'
import { startUnreadPolling, stopUnreadPolling, fetchUnreadOnce } from './utils/notificationPolling'
import { connectWebSocket, disconnectWebSocket } from './utils/websocket'

export default {
  name: 'App',
  data() {
    return {
      isLoggedIn: false,
      cartCount: 0,
      unreadNotificationCount: 0,
      siteName: '',
      siteDescription: '',
      icpNo: '',
      policeNo: '',
      globalNotice: '',
      servicePhone: '',
      serviceWechat: '',
      // 顶部导航当前登录用户信息
      currentUser: null,
      defaultAvatar: 'https://via.placeholder.com/32',
      // 智能客服机器人相关数据
      isChatOpen: false,
      showCommonQuestions: false,
      // 常见问题全集：每题 2-3 条回答，点击「常见问题」时随机抽 3 题展示，选后随机选一条回答
      faqList: [
        {
          question: '如何查看我的订单？',
          answers: [
            '您可以在页面顶部点击「我的」进入个人中心，选择「我的订单」查看全部订单。',
            '登录后点击导航栏「我的订单」即可查看下单记录、物流和订单状态。',
            '在个人中心找到「我的订单」入口，可按状态筛选待付款、待发货、待收货等订单。'
          ]
        },
        {
          question: '牛肉怎么保存？冷藏还是冷冻？',
          answers: [
            '未开封的牛肉建议 0-4℃ 冷藏保存并在保质期内食用；若需长期保存请放入 -18℃ 冷冻。',
            '冷藏可保存 2-3 天，冷冻可保存数月，请按包装上的说明存放。',
            '收到后请及时放入冰箱，避免反复解冻，以保持肉质与口感。'
          ]
        },
        {
          question: '配送需要多久？支持哪些地区？',
          answers: [
            '我们使用冷链配送，一般下单后 1-3 个工作日发货，具体以订单页物流信息为准。',
            '目前支持国内大部分省份配送，偏远地区可能略有延长，详见结算页配送说明。',
            '生鲜牛肉全程冷链运输，送达时仍会保持低温，请留意收货。'
          ]
        },
        {
          question: '如何退换货？',
          answers: [
            '收到商品后如有质量问题，请在收货后 7 天内联系客服并提供订单号与照片，我们会安排退换货。',
            '生鲜牛肉因保质考虑，非质量问题不支持无理由退货，请您谅解。',
            '若发现漏发、错发或明显品质问题，请保留凭证并联系客服，我们会尽快处理。'
          ]
        },
        {
          question: '优惠券怎么使用？',
          answers: [
            '在结算页面选择可用优惠券即可抵扣相应金额；部分优惠券有使用门槛，请留意说明。',
            '登录后可在「我的-优惠券」中查看已领取的优惠券及使用条件、有效期。',
            '商品券仅限指定商品使用，全场券可在满足金额要求后用于整单抵扣。'
          ]
        }
      ],
      displayedCommonQuestions: [], // 每次点击「常见问题」时随机取 3 题
      chatMessages: [], // 系统消息
      userMessages: [], // 用户消息
      inputMessage: '',
      chatContext: {}
    }
  },
  mounted() {
    this.fetchBasicConfig()
    // 检查用户是否已登录
    this.checkLoginStatus()
      // 尝试加载当前用户信息（用于导航展示）
      this.fetchCurrentUserIfLoggedIn()
    // 获取购物车数量
    this.fetchCartCount()
    // 获取未读通知数量（首次 AJAX）
    this.fetchUnreadNotificationCount()
    // 监听通知数量更新事件（手动刷新、标记已读等触发）
    eventBus.on('updateNotificationCount', this.fetchUnreadNotificationCount)
    // 监听 AJAX 轮询推送的未读数（避免重复请求）
    eventBus.on('notificationUnreadCount', this.onNotificationUnreadCount)
    // 监听购物车更新事件
    eventBus.on('updateCartCount', this.fetchCartCount)

    // 消息通知：AJAX 异步轮询拉取未读数（模拟推送接收）
    if (this.isLoggedIn) {
      startUnreadPolling()
      connectWebSocket()
    }
  },
  beforeUnmount() {
    eventBus.off('updateCartCount', this.fetchCartCount)
    eventBus.off('updateNotificationCount', this.fetchUnreadNotificationCount)
    eventBus.off('notificationUnreadCount', this.onNotificationUnreadCount)
    stopUnreadPolling()
    disconnectWebSocket()
  },
  computed: {
    // 判断当前路由是否是管理员路由
    isAdminRoute() {
      return this.$route.path.startsWith('/admin')
    },
    
    // 合并消息列表，按时间顺序显示
    combinedMessages() {
      // 创建消息副本
      const messages = []
      
      // 添加系统消息
      this.chatMessages.forEach(msg => {
        messages.push({
          type: 'system',
          content: msg.content,
          timestamp: msg.timestamp
        })
      })
      
      // 添加用户消息
      this.userMessages.forEach(msg => {
        messages.push({
          type: 'user',
          content: msg.content,
          timestamp: msg.timestamp
        })
      })
      
      // 按时间顺序排序；同一时刻时用户消息在前、客服回复在后
      messages.sort((a, b) => {
        const t = new Date(a.timestamp) - new Date(b.timestamp)
        if (t !== 0) return t
        return a.type === 'user' && b.type === 'system' ? -1 : (a.type === 'system' && b.type === 'user' ? 1 : 0)
      })
      
      return messages
    }
  },
  watch: {
    // 监听路由变化，检查登录状态和购物车数量
    '$route'() {
      this.checkLoginStatus()
      if (this.isLoggedIn && !this.isAdminRoute) {
        this.fetchCurrentUserIfLoggedIn()
        this.fetchCartCount()
        this.fetchUnreadNotificationCount()
      }
    }
  },
  methods: {
    async fetchBasicConfig() {
      try {
        const c = await getConfigBasic()
        const d = (c && typeof c === 'object') ? c : {}
        this.siteName = d.site_name || ''
        this.siteDescription = d.site_description || ''
        this.icpNo = d.icp_no || ''
        this.policeNo = d.police_no || ''
        this.servicePhone = (d.service_phone || '').trim()
        this.serviceWechat = (d.service_wechat || '').trim()
        if ((d.global_notice_enabled || '') === '1' && (d.global_notice || '').trim()) {
          this.globalNotice = (d.global_notice || '').trim()
        } else {
          this.globalNotice = ''
        }
      } catch (e) {
        console.error('获取站点配置失败:', e)
      }
    },
    // 将 role 数字映射为可读中文身份
    roleNameFromCode(role) {
      const r = Number(role)
      if (r === 1) return '管理员'
      if (r === 2) return '商家'
      return '普通用户'
    },
    // 获取当前登录用户信息（给导航栏用）
    async fetchCurrentUserIfLoggedIn() {
      if (!this.isLoggedIn) {
        this.currentUser = null
        return
      }
      try {
        // 优先使用 localStorage 中已经存好的 userInfo，避免每次路由都请求
        const cached = localStorage.getItem('userInfo')
        if (cached) {
          try {
            const parsed = JSON.parse(cached)
            this.currentUser = parsed
          } catch (e) {
            console.warn('解析本地 userInfo 失败，将重新请求 /auth/me', e)
          }
        }
        if (!this.currentUser) {
          // 懒加载一次后端用户信息
          const me = await getCurrentUser()
          this.currentUser = me
          localStorage.setItem('userInfo', JSON.stringify(me || {}))
          if (me && me.role !== undefined && me.role !== null) {
            localStorage.setItem('role', String(me.role))
          }
        }
      } catch (e) {
        console.error('获取当前用户信息失败:', e)
        this.currentUser = null
      }
    },
    // 检查登录状态
    checkLoginStatus() {
      const token = localStorage.getItem('token')
      this.isLoggedIn = token !== null && token !== '' && token !== 'null' && token !== 'undefined'
      if (!this.isLoggedIn) {
        this.unreadNotificationCount = 0
        stopUnreadPolling()
        disconnectWebSocket()
      } else {
        startUnreadPolling()
        connectWebSocket()
      }
    },
    onNotificationUnreadCount(count) {
      this.unreadNotificationCount = Number(count) || 0
    },
    // 获取购物车数量
    async fetchCartCount() {
      if (this.isLoggedIn) {
        try {
          const count = await getCartCount()
          this.cartCount = count
        } catch (error) {
          console.error('获取购物车数量失败:', error)
          this.cartCount = 0
        }
      }
    },
    async fetchUnreadNotificationCount() {
      if (!this.isLoggedIn) return
      try {
        const count = await getUnreadNotificationCount()
        this.unreadNotificationCount = Number(count) || 0
      } catch (error) {
        console.error('获取未读通知数量失败:', error)
        this.unreadNotificationCount = 0
      }
    },
    // 未读数量仍可由手动操作触发一次 AJAX 拉取
    // 定时推送由 notificationPolling 的 AJAX 轮询负责
    
    // 智能客服机器人相关方法
    toggleChat() {
      this.isChatOpen = !this.isChatOpen
      if (this.isChatOpen) {
        // 打开聊天窗口时默认不显示常见问题，需要用户点击按钮显示
        this.showCommonQuestions = false
        // 打开聊天窗口时添加欢迎消息
        this.addSystemMessage('您好！我是智能客服，有什么可以帮助您的吗？')
        // 滚动到底部
        this.$nextTick(() => {
          this.scrollToBottom()
        })
      }
    },
    
    openChat() {
      this.isChatOpen = true
      // 打开聊天窗口时默认不显示常见问题，需要用户点击按钮显示
      this.showCommonQuestions = false
      // 添加欢迎消息
      this.addSystemMessage('您好！我是智能客服，有什么可以帮助您的吗？')
      // 滚动到底部
      this.$nextTick(() => {
        this.scrollToBottom()
      })
    },
    
    closeChat() {
      this.isChatOpen = false
      // 重置常见问题显示状态，以便下次打开时重新显示
      this.showCommonQuestions = true
    },
    
    toggleCommonQuestions() {
      this.showCommonQuestions = !this.showCommonQuestions
      if (this.showCommonQuestions && this.faqList.length > 0) {
        // 每次展开常见问题：从全部问题中随机抽 3 个供用户选择
        const all = this.faqList.map(item => item.question)
        const shuffled = [...all].sort(() => Math.random() - 0.5)
        this.displayedCommonQuestions = shuffled.slice(0, 3)
      }
    },
    
    async sendMessage() {
      if (!this.inputMessage.trim()) return
      
      // 添加用户消息
      const userMsg = {
        content: this.inputMessage.trim(),
        timestamp: new Date()
      }
      this.userMessages.push(userMsg)
      
      // 清空输入框
      this.inputMessage = ''
      
      // 滚动到底部
      this.$nextTick(() => {
        this.scrollToBottom()
      })
      
      try {
        // 调用智能客服API
        const response = await chatWithRobot({
          question: userMsg.content,
          context: this.chatContext
        })
        
        // 更新上下文
        this.chatContext = response.context || {}
        
        // 添加系统消息
        this.addSystemMessage(response.answer || '抱歉，我暂时无法回答这个问题，请您稍后再试。')
        
        // 滚动到底部
        this.$nextTick(() => {
          this.scrollToBottom()
        })
      } catch (error) {
        console.error('智能客服请求失败:', error)
        // 添加错误消息
        this.addSystemMessage('抱歉，服务器暂时出现问题，请您稍后再试。')
        
        // 滚动到底部
        this.$nextTick(() => {
          this.scrollToBottom()
        })
      }
    },
    
    addSystemMessage(content) {
      this.chatMessages.push({
        content,
        timestamp: new Date()
      })
    },
    
    addUserMessage(content) {
      this.userMessages.push({
        content,
        timestamp: new Date()
      })
    },
    
    scrollToBottom() {
      const chatMessages = this.$refs.chatMessages
      if (chatMessages) {
        chatMessages.scrollTop = chatMessages.scrollHeight
      }
    },
    
    selectCommonQuestion(question) {
      // 隐藏常见问题区域
      this.showCommonQuestions = false
      
      // 添加用户消息（用户选中的问题）
      this.addUserMessage(question)
      
      // 从 faqList 中找到该问题，并从其 answers 中随机选一条回复
      const faq = this.faqList.find(item => item.question === question)
      const answer = faq && faq.answers && faq.answers.length > 0
        ? faq.answers[Math.floor(Math.random() * faq.answers.length)]
        : '抱歉，我暂时无法回答这个问题，请您稍后再试。'
      this.addSystemMessage(answer)
      
      this.$nextTick(() => {
        this.scrollToBottom()
      })
    }
  }
}
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: 'Helvetica Neue', Helvetica, Arial, sans-serif;
  font-size: 14px;
  line-height: 1.5;
  color: #333;
  background-color: #f5f5f5;
}

.container {
  max-width: 1200px;
  width: 100%;
  margin: 0 auto;
  padding: 0 20px;
}

.app {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  background-color: #fff;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header .container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 60px;
}

.logo h1 {
  font-size: 20px;
  color: #e74c3c;
}

.nav {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.nav-links {
  display: flex;
  gap: 20px;
}

.nav a {
  color: #333;
  text-decoration: none;
  font-size: 14px;
  transition: color 0.3s;
}

.nav a:hover {
  color: #e74c3c;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  padding-left: 16px;
  border-left: 1px solid #eee;
  font-size: 13px;
  color: #555;
}

.user-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  object-fit: cover;
  border: 1px solid #eee;
}

.user-meta {
  display: flex;
  flex-direction: column;
  line-height: 1.3;
}

.user-name {
  font-weight: 600;
}

.user-role {
  font-size: 12px;
  color: #999;
}

/* 购物车导航样式 */
.cart-link {
  position: relative;
  display: inline-flex;
  align-items: center;
}

.cart-badge {
  position: absolute;
  top: -8px;
  right: -12px;
  background-color: #e74c3c;
  color: white;
  border-radius: 50%;
  width: 18px;
  height: 18px;
  font-size: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
}

/* 通知导航样式 */
.notify-link {
  position: relative;
  display: inline-flex;
  align-items: center;
}

.notify-badge {
  position: absolute;
  top: -8px;
  right: -12px;
  background-color: #e74c3c;
  color: white;
  border-radius: 50%;
  width: 18px;
  height: 18px;
  font-size: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
}

.main {
  flex: 1;
  padding: 20px 0;
  max-width: 1200px;
  width: 100%;
  margin: 0 auto;
  padding: 0 20px;
}

.footer {
  background-color: #333;
  color: #fff;
  padding: 20px 0;
  margin-top: 40px;
}

.footer .container {
  text-align: center;
}

.global-notice {
  padding: 10px 20px;
  background: linear-gradient(90deg, rgba(231,76,60,0.12), rgba(231,76,60,0.05));
  border-bottom: 1px solid rgba(231,76,60,0.2);
  color: #333;
  font-size: 13px;
  text-align: center;
  line-height: 1.5;
}

.footer-service {
  margin-top: 6px;
  font-size: 13px;
  opacity: 0.95;
}

.site-description {
  margin: 8px 0 10px;
  font-size: 13px;
  opacity: 0.95;
  max-width: 600px;
  margin-left: auto;
  margin-right: auto;
  line-height: 1.5;
}

.copyright {
  margin-top: 10px;
  font-size: 13px;
  opacity: 0.9;
}

.footer-icp {
  margin-top: 6px;
  font-size: 12px;
  opacity: 0.9;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .container {
    width: 100%;
  }
}

@media (max-width: 768px) {
  .header .container {
    flex-direction: column;
    height: auto;
    padding: 10px 20px;
  }

  .nav {
    margin-top: 10px;
  }
}

/* 智能客服机器人样式 */
.smart-chat-container {
  position: fixed;
  bottom: 20px;
  right: 20px;
  z-index: 1000;
  display: flex;
  flex-direction: column;
  align-items: flex-end;
}

/* 悬浮聊天按钮 */
.chat-toggle-btn {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 20px;
  background-color: #e74c3c;
  color: #fff;
  border: none;
  border-radius: 25px;
  cursor: pointer;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.2);
  transition: all 0.3s ease;
  font-size: 14px;
  font-weight: bold;
}

.chat-toggle-btn:hover {
  background-color: #c0392b;
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.3);
}

.chat-icon {
  font-size: 20px;
}

/* 聊天窗口 */
.chat-window {
  width: 350px;
  max-height: 500px;
  background-color: #fff;
  border-radius: 10px;
  box-shadow: 0 5px 20px rgba(0, 0, 0, 0.2);
  margin-bottom: 10px;
  display: flex;
  flex-direction: column;
}

/* 聊天窗口头部 */
.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  background-color: #e74c3c;
  color: #fff;
  border-radius: 10px 10px 0 0;
}

.chat-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: bold;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.common-questions-btn {
  background-color: rgba(255, 255, 255, 0.2);
  color: #fff;
  border: 1px solid rgba(255, 255, 255, 0.3);
  border-radius: 15px;
  padding: 5px 12px;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.common-questions-btn:hover {
  background-color: rgba(255, 255, 255, 0.3);
}

.close-btn {
  background: none;
  border: none;
  color: #fff;
  font-size: 24px;
  cursor: pointer;
  padding: 0;
  width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  line-height: 1;
}

/* 常见问题区域 */
.chat-common-questions {
  padding: 15px 20px;
  border-bottom: 1px solid #eee;
  background-color: #f9f9f9;
}

.chat-common-questions h4 {
  margin: 0 0 10px 0;
  font-size: 14px;
  font-weight: bold;
  color: #333;
}

.chat-common-questions ul {
  list-style: none;
  padding: 0;
  margin: 0;
}

.chat-common-questions li {
  padding: 8px 12px;
  margin-bottom: 5px;
  background-color: #fff;
  border: 1px solid #ddd;
  border-radius: 8px;
  cursor: pointer;
  font-size: 13px;
  color: #555;
  transition: all 0.3s ease;
}

.chat-common-questions li:hover {
  background-color: #f0f0f0;
  border-color: #e74c3c;
  color: #e74c3c;
}

/* 聊天消息区域 */
.chat-messages {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
  max-height: 350px;
}

/* 消息样式 */
.message {
  margin-bottom: 15px;
  display: flex;
  flex-direction: column;
}

/* 系统消息样式 */
.system-message {
  align-items: flex-start;
}

.system-message .message-content {
  background-color: #f5f5f5;
  color: #333;
  padding: 10px 15px;
  border-radius: 18px 18px 18px 4px;
  max-width: 80%;
  font-size: 14px;
  line-height: 1.4;
}

/* 用户消息样式 */
.user-message {
  align-items: flex-end;
}

.user-message .message-content {
  background-color: #e74c3c;
  color: #fff;
  padding: 10px 15px;
  border-radius: 18px 18px 4px 18px;
  max-width: 80%;
  font-size: 14px;
  line-height: 1.4;
}

/* 聊天输入区域 */
.chat-input {
  display: flex;
  padding: 15px 20px;
  border-top: 1px solid #eee;
}

.chat-input input {
  flex: 1;
  padding: 10px 15px;
  border: 1px solid #ddd;
  border-radius: 20px 0 0 20px;
  font-size: 14px;
  outline: none;
  transition: border-color 0.3s;
}

.chat-input input:focus {
  border-color: #e74c3c;
}

.send-btn {
  padding: 10px 20px;
  background-color: #e74c3c;
  color: #fff;
  border: none;
  border-radius: 0 20px 20px 0;
  cursor: pointer;
  font-size: 14px;
  font-weight: bold;
  transition: background-color 0.3s;
}

.send-btn:hover {
  background-color: #c0392b;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .chat-window {
    width: 90vw;
    max-height: 70vh;
  }
  
  .chat-messages {
    max-height: 50vh;
  }
  
  .smart-chat-container {
    bottom: 10px;
    right: 10px;
  }
  
  .chat-toggle-btn {
    padding: 10px 15px;
    font-size: 12px;
  }
  
  .chat-text {
    display: none;
  }
}
</style>
