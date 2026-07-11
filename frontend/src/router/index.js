import { createRouter, createWebHistory } from 'vue-router'
import { getCurrentUser } from '../api/user'

const routes = [
  {
    path: '/admin/login',
    name: 'AdminLogin',
    component: () => import('../views/admin/AdminLogin.vue')
  },
  {
    path: '/admin',
    name: 'Admin',
    component: () => import('../views/admin/AdminLayout.vue'),
    meta: { requiresAuth: true, requiresAdmin: true },
    // 动态重定向逻辑在路由守卫中处理
    children: [
      { path: 'stats', component: () => import('../views/admin/AdminStats.vue'), meta: { requiresAuth: true, requiresAdmin: true } },
      { path: 'users', component: () => import('../views/admin/AdminUsers.vue'), meta: { requiresAuth: true, requiresAdmin: true } },
      { path: 'user-delete', component: () => import('../views/admin/AdminUserDelete.vue'), meta: { requiresAuth: true, requiresAdmin: true } },
      { path: 'products', component: () => import('../views/admin/AdminProducts.vue'), meta: { requiresAuth: true, requiresAdmin: true } },
      { path: 'categories', component: () => import('../views/admin/AdminCategories.vue'), meta: { requiresAuth: true, requiresAdmin: true } },
      { path: 'system-home', component: () => import('../views/admin/AdminSystemHome.vue'), meta: { requiresAuth: true, requiresAdmin: true } },
      { path: 'system-basic', component: () => import('../views/admin/AdminSystemBasic.vue'), meta: { requiresAuth: true, requiresAdmin: true } },
      { path: 'coupons', component: () => import('../views/admin/AdminCoupons.vue'), meta: { requiresAuth: true, requiresAdmin: true } },
      { path: 'orders', component: () => import('../views/admin/AdminOrders.vue'), meta: { requiresAuth: true, requiresAdmin: true } },
      { path: 'logs', component: () => import('../views/admin/AdminLogs.vue'), meta: { requiresAuth: true, requiresAdmin: true } }
    ]
  },
  {
    path: '/',
    name: 'Home',
    component: () => import('../views/Home.vue')
  },
  {
    path: '/products',
    name: 'Products',
    component: () => import('../views/Products.vue')
  },
  {
    path: '/product/:id',
    name: 'ProductDetail',
    component: () => import('../views/ProductDetail.vue')
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/forgot-password',
    name: 'ForgotPassword',
    component: () => import('../views/ForgotPassword.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue')
  },
  {
    path: '/orders',
    name: 'Orders',
    component: () => import('../views/Orders.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/order/:id',
    name: 'OrderDetail',
    component: () => import('../views/OrderDetail.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/review',
    name: 'Review',
    component: () => import('../views/Review.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/addresses',
    name: 'Addresses',
    component: () => import('../views/Addresses.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('../views/Profile.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/cart',
    name: 'Cart',
    component: () => import('../views/Cart.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/payments',
    name: 'PaymentHistory',
    component: () => import('../views/PaymentHistory.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/edit-profile',
    name: 'EditProfile',
    component: () => import('../views/EditProfile.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/change-password',
    name: 'ChangePassword',
    component: () => import('../views/ChangePassword.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/bind-phone',
    name: 'BindPhone',
    component: () => import('../views/BindPhone.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/bind-email',
    name: 'BindEmail',
    component: () => import('../views/BindEmail.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/coupons',
    name: 'Coupons',
    component: () => import('../views/Coupons.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/notifications',
    name: 'Notifications',
    component: () => import('../views/Notifications.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/notice/:id',
    name: 'NoticeDetail',
    component: () => import('../views/NoticeDetail.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/favorites',
    name: 'Favorites',
    component: () => import('../views/Favorites.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/history',
    name: 'History',
    component: () => import('../views/History.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/reviews',
    name: 'Reviews',
    component: () => import('../views/Reviews.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/settings',
    name: 'Settings',
    component: () => import('../views/Settings.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/delete-account',
    name: 'DeleteAccount',
    component: () => import('../views/DeleteAccount.vue'),
    meta: { requiresAuth: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫，检查登录状态
router.beforeEach(async (to, from, next) => {
  const requiresAuth = to.matched.some(record => record.meta.requiresAuth)
  const requiresAdmin = to.matched.some(record => record.meta.requiresAdmin)
  const token = localStorage.getItem('token')
  const isLoggedIn = token !== null && token !== '' && token !== 'null' && token !== 'undefined'

  if (requiresAuth && !isLoggedIn) {
    next({ path: '/login', query: { redirect: to.fullPath } })
    return
  }

  if (requiresAdmin) {
    let role = localStorage.getItem('role')
    if (!role) {
      try {
        const me = await getCurrentUser()
        if (me && (Number(me.role) === 1 || Number(me.role) === 2)) {
          role = String(me.role)
          localStorage.setItem('role', role)
        } else {
          next('/')
          return
        }
      } catch (e) {
        next('/admin/login')
        return
      }
    }

    // 动态重定向：商家(role=2)到订单页面，管理员(role=1)到统计页面
    if (to.path === '/admin' || to.path === '/admin/') {
      if (role === '2') {
        next('/admin/orders')
        return
      } else {
        next('/admin/stats')
        return
      }
    }

    next()
    return
  }

  next()
})

export default router
