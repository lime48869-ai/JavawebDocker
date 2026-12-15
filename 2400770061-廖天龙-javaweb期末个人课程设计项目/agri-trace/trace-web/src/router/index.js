import { createRouter, createWebHistory } from 'vue-router'
import store from '@/store'

const MainLayout = () => import('@/layout/MainLayout.vue')

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录', public: true }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { title: '注册', public: true }
  },
  {
    path: '/trace',
    name: 'Trace',
    component: () => import('@/views/Trace.vue'),
    meta: { title: '溯源查询', public: true }
  },
  {
    path: '/trace/:code',
    name: 'TraceDetail',
    component: () => import('@/views/Trace.vue'),
    meta: { title: '溯源详情', public: true }
  },
  {
    path: '/',
    component: MainLayout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '数据看板', icon: 'DataLine' }
      },
      {
        path: 'bases',
        name: 'Bases',
        component: () => import('@/views/Bases.vue'),
        meta: { title: '基地管理', icon: 'MapLocation', roles: ['FARMER', 'ADMIN'] }
      },
      {
        path: 'categories',
        name: 'Categories',
        component: () => import('@/views/Categories.vue'),
        meta: { title: '品类管理', icon: 'Files', roles: ['ADMIN'] }
      },
      {
        path: 'products',
        name: 'Products',
        component: () => import('@/views/Products.vue'),
        meta: { title: '产品管理', icon: 'Goods', roles: ['ENTERPRISE', 'ADMIN', 'REGULATOR'] }
      },
      {
        path: 'products/edit/:id?',
        name: 'ProductEdit',
        component: () => import('@/views/ProductEdit.vue'),
        meta: { title: '编辑产品', roles: ['ENTERPRISE', 'ADMIN'], hidden: true }
      },
      {
        path: 'batches',
        name: 'Batches',
        component: () => import('@/views/Batches.vue'),
        meta: { title: '批次管理', icon: 'Box' }
      },
      {
        path: 'batches/create',
        name: 'BatchCreate',
        component: () => import('@/views/BatchCreate.vue'),
        meta: { title: '新建批次', roles: ['ENTERPRISE', 'ADMIN'], hidden: true }
      },
      {
        path: 'batches/:id',
        name: 'BatchDetail',
        component: () => import('@/views/BatchDetail.vue'),
        meta: { title: '批次详情', hidden: true }
      },
      {
        path: 'inspections',
        name: 'Inspections',
        component: () => import('@/views/Inspections.vue'),
        meta: { title: '质检管理', icon: 'Stamp', roles: ['REGULATOR', 'ADMIN'] }
      },
      {
        path: 'logistics',
        name: 'Logistics',
        component: () => import('@/views/Logistics.vue'),
        meta: { title: '物流管理', icon: 'Van', roles: ['ENTERPRISE', 'ADMIN'] }
      },
      {
        path: 'users',
        name: 'Users',
        component: () => import('@/views/Users.vue'),
        meta: { title: '用户管理', icon: 'User', roles: ['ADMIN'] }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/Profile.vue'),
        meta: { title: '个人中心', icon: 'Setting' }
      }
    ]
  },
  {
    path: '/403',
    name: 'Forbidden',
    component: () => import('@/views/Forbidden.vue'),
    meta: { title: '无权限', public: true }
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/NotFound.vue'),
    meta: { title: '页面不存在', public: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

/**
 * 全局前置守卫：
 * 1. 公开页面直接放行
 * 2. 无 Token → 登录页（带 redirect）
 * 3. 有 Token 无用户信息 → 拉取用户信息
 * 4. 角色不匹配 → 403
 */
router.beforeEach(async (to, from, next) => {
  document.title = `${to.meta.title || '首页'} · 农产品溯源平台`

  if (to.meta.public) {
    if (store.getters.isLogin && (to.path === '/login' || to.path === '/register')) {
      return next('/dashboard')
    }
    return next()
  }

  if (!store.getters.isLogin) {
    return next({ path: '/login', query: { redirect: to.fullPath } })
  }

  if (!store.state.userInfo) {
    try {
      await store.dispatch('fetchUserInfo')
    } catch (e) {
      await store.dispatch('logout')
      return next({ path: '/login', query: { redirect: to.fullPath } })
    }
  }

  const roles = to.meta.roles
  if (roles && roles.length > 0 && !roles.includes(store.getters.role)) {
    return next('/403')
  }
  return next()
})

export default router
