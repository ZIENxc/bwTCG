/**
 * 路由配置：登录页 + 主布局子路由
 * 全局前置守卫：未登录跳转登录页，已登录访问登录页跳转首页
 */
import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import { getToken } from '@/utils/auth'

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: () => import('@/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '数据概览', icon: 'Odometer' }
      },
      {
        path: 'activity',
        name: 'Activity',
        component: () => import('@/views/activity/index.vue'),
        meta: { title: '活动管理', icon: 'Calendar' }
      },
      {
        path: 'activity/create',
        name: 'ActivityCreate',
        component: () => import('@/views/activity/create.vue'),
        meta: { title: '创建活动', activeMenu: '/activity', hidden: true }
      },
      {
        path: 'activity/edit/:id',
        name: 'ActivityEdit',
        component: () => import('@/views/activity/create.vue'),
        meta: { title: '编辑活动', activeMenu: '/activity', hidden: true }
      },
      {
        path: 'activity/prize',
        name: 'Prize',
        component: () => import('@/views/activity/prize/index.vue'),
        meta: { title: '奖品管理', icon: 'GoldMedal' }
      },
      {
        path: 'checkin',
        name: 'Checkin',
        component: () => import('@/views/checkin/index.vue'),
        meta: { title: '签到核销', icon: 'CircleCheck' }
      },
      {
        path: 'match',
        name: 'Match',
        component: () => import('@/views/match/index.vue'),
        meta: { title: '战绩录入', icon: 'Trophy' }
      },
      {
        path: 'match/code',
        name: 'MatchCode',
        component: () => import('@/views/match/code.vue'),
        meta: { title: '参赛动态码', icon: 'FullScreen' }
      },
      {
        path: 'points-rule',
        name: 'PointsRule',
        component: () => import('@/views/points-rule/index.vue'),
        meta: { title: '积分规则', icon: 'Star' }
      },
      {
        path: 'product',
        name: 'Product',
        component: () => import('@/views/product/index.vue'),
        meta: { title: '商品管理', icon: 'Goods' }
      },
      {
        path: 'product/create',
        name: 'ProductCreate',
        component: () => import('@/views/product/create.vue'),
        meta: { title: '发布商品', activeMenu: '/product', hidden: true }
      },
      {
        path: 'product/edit/:id',
        name: 'ProductEdit',
        component: () => import('@/views/product/create.vue'),
        meta: { title: '编辑商品', activeMenu: '/product', hidden: true }
      },
      {
        path: 'order',
        name: 'Order',
        component: () => import('@/views/order/index.vue'),
        meta: { title: '订单管理', icon: 'List' }
      },
      {
        path: 'exchange',
        name: 'Exchange',
        component: () => import('@/views/exchange/index.vue'),
        meta: { title: '兑换管理', icon: 'Present' }
      },
      {
        path: 'settings',
        name: 'Settings',
        component: () => import('@/views/settings/index.vue'),
        meta: { title: '商家设置', icon: 'Setting' }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/error/404.vue'),
    meta: { title: '页面不存在', hidden: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  // 切换路由时滚动到顶部
  scrollBehavior: () => ({ top: 0 })
})

// 免登录白名单
const WHITE_LIST = ['/login']

router.beforeEach((to, _from, next) => {
  // 设置页面标题
  const title = to.meta.title as string
  document.title = title ? `${title} - Blackwood 商家后台` : 'Blackwood 商家后台'

  const hasToken = !!getToken()

  if (hasToken) {
    // 已登录访问登录页，重定向到首页
    if (to.path === '/login') {
      next({ path: '/' })
    } else {
      next()
    }
  } else {
    // 未登录在白名单内可直接访问，否则跳转登录页并记录来源
    if (WHITE_LIST.includes(to.path)) {
      next()
    } else {
      next(`/login?redirect=${encodeURIComponent(to.fullPath)}`)
    }
  }
})

export default router
