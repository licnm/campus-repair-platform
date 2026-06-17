import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../store'

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue')
  },
  {
    path: '/student/orders',
    name: 'StudentOrders',
    component: () => import('../views/student/MyOrders.vue'),
    meta: { role: 'STUDENT' }
  },
  {
    path: '/student/submit',
    name: 'StudentSubmit',
    component: () => import('../views/student/SubmitRepair.vue'),
    meta: { role: 'STUDENT' }
  },
  {
    path: '/student/order/:id',
    name: 'StudentOrderDetail',
    component: () => import('../views/student/OrderDetail.vue'),
    meta: { role: 'STUDENT' }
  },
  {
    path: '/repairer/tasks',
    name: 'RepairerTasks',
    component: () => import('../views/repairer/TaskList.vue'),
    meta: { role: 'REPAIRER' }
  },
  {
    path: '/repairer/task/:id',
    name: 'RepairerTaskDetail',
    component: () => import('../views/repairer/TaskDetail.vue'),
    meta: { role: 'REPAIRER' }
  },
  {
    path: '/admin/dashboard',
    name: 'AdminDashboard',
    component: () => import('../views/admin/Dashboard.vue'),
    meta: { role: 'ADMIN' }
  },
  {
    path: '/admin/orders',
    name: 'AdminOrders',
    component: () => import('../views/admin/OrderManagement.vue'),
    meta: { role: 'ADMIN' }
  },
  {
    path: '/admin/users',
    name: 'AdminUsers',
    component: () => import('../views/admin/UserManagement.vue'),
    meta: { role: 'ADMIN' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  const role = to.meta.role

  if (to.path === '/login' || to.path === '/register') {
    // 已登录用户访问登录页，跳转到对应首页
    if (userStore.isLoggedIn && to.path === '/login') {
      return next(getHomePath(userStore.role))
    }
    return next()
  }

  // 未登录跳转登录页
  if (!userStore.isLoggedIn) {
    return next('/login')
  }

  // 角色检查
  if (role && userStore.role !== role) {
    return next(getHomePath(userStore.role))
  }

  next()
})

function getHomePath(role) {
  const paths = {
    'STUDENT': '/student/orders',
    'REPAIRER': '/repairer/tasks',
    'ADMIN': '/admin/dashboard'
  }
  return paths[role] || '/login'
}

export default router
