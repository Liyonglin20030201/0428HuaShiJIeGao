import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes = [
  {
    path: '/',
    redirect: '/home'
  },
  {
    path: '/home',
    name: 'Home',
    component: () => import('@/views/home/index.vue'),
    meta: { title: '首页' }
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/auth/login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/auth/register.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/portfolio',
    name: 'PortfolioList',
    component: () => import('@/views/portfolio/list.vue'),
    meta: { title: '作品广场' }
  },
  {
    path: '/portfolio/:id',
    name: 'PortfolioDetail',
    component: () => import('@/views/portfolio/detail.vue'),
    meta: { title: '作品详情' }
  },
  {
    path: '/requirement',
    name: 'RequirementList',
    component: () => import('@/views/requirement/list.vue'),
    meta: { title: '需求广场' }
  },
  {
    path: '/requirement/:id',
    name: 'RequirementDetail',
    component: () => import('@/views/requirement/detail.vue'),
    meta: { title: '需求详情' }
  },
  {
    path: '/user',
    component: () => import('@/layouts/UserLayout.vue'),
    meta: { requiresAuth: true },
    children: [
      {
        path: '',
        redirect: '/user/profile'
      },
      {
        path: 'profile',
        name: 'UserProfile',
        component: () => import('@/views/user/profile.vue'),
        meta: { title: '个人中心' }
      },
      {
        path: 'portfolio',
        name: 'UserPortfolio',
        component: () => import('@/views/user/portfolio.vue'),
        meta: { title: '我的作品', requiresArtist: true }
      },
      {
        path: 'requirement',
        name: 'UserRequirement',
        component: () => import('@/views/user/requirement.vue'),
        meta: { title: '我的需求', requiresCustomer: true }
      },
      {
        path: 'order',
        name: 'UserOrder',
        component: () => import('@/views/user/order.vue'),
        meta: { title: '我的订单' }
      },
      {
        path: 'quote',
        name: 'UserQuote',
        component: () => import('@/views/user/quote.vue'),
        meta: { title: '我的报价', requiresArtist: true }
      },
      {
        path: 'withdraw',
        name: 'UserWithdraw',
        component: () => import('@/views/user/withdraw.vue'),
        meta: { title: '提现申请', requiresArtist: true }
      }
    ]
  },
  {
    path: '/admin',
    component: () => import('@/layouts/AdminLayout.vue'),
    meta: { requiresAuth: true, requiresAdmin: true },
    children: [
      {
        path: '',
        redirect: '/admin/dashboard'
      },
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/dashboard.vue'),
        meta: { title: '数据概览' }
      },
      {
        path: 'user',
        name: 'AdminUser',
        component: () => import('@/views/admin/user.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'order',
        name: 'AdminOrder',
        component: () => import('@/views/admin/order.vue'),
        meta: { title: '订单管理' }
      },
      {
        path: 'withdraw',
        name: 'AdminWithdraw',
        component: () => import('@/views/admin/withdraw.vue'),
        meta: { title: '提现审核' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 画师接稿平台` : '画师接稿平台'
  
  const userStore = useUserStore()
  const token = localStorage.getItem('token')
  
  if (to.meta.requiresAuth && !token) {
    next({ path: '/login', query: { redirect: to.fullPath }
    return
  }
  
  if (token && !userStore.isLoggedIn) {
    userStore.getUserInfo()
  }
  
  if (to.meta.requiresArtist && userStore.userInfo?.role !== 'ARTIST') {
    next('/home')
    return
  }
  
  if (to.meta.requiresCustomer && userStore.userInfo?.role !== 'CUSTOMER') {
    next('/home')
    return
  }
  
  if (to.meta.requiresAdmin && userStore.userInfo?.role !== 'ADMIN') {
    next('/home')
    return
  }
  
  next()
})

export default router
