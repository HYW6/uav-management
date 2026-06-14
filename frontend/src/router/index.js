import { createRouter, createWebHistory } from 'vue-router'
import { authState, checkAuth } from '../api'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { guest: true }
  },
  {
    path: '/uav/list',
    name: 'UavList',
    component: () => import('../views/UavList.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/uav/add',
    name: 'UavAdd',
    component: () => import('../views/UavAdd.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/uav/edit/:id',
    name: 'UavEdit',
    component: () => import('../views/UavEdit.vue'),
    meta: { requiresAuth: true }
  },
  { path: '/', redirect: '/uav/list' },
  { path: '/:pathMatch(.*)*', redirect: '/uav/list' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to, from, next) => {
  // 首次访问时检查登录态
  if (!authState.checked) {
    await checkAuth()
  }

  if (to.meta.requiresAuth && !authState.user) {
    next('/login')
  } else if (to.meta.guest && authState.user) {
    next('/uav/list')
  } else {
    next()
  }
})

export default router
