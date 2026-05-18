import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import UserHome from '../views/user/Home.vue'
import AdminHome from '../views/admin/Home.vue'

const routes = [
  { path: '/', redirect: '/login' },
  { path: '/login', component: Login },
  // 用户路由
  {
    path: '/user',
    component: UserHome,
    meta: { requireAuth: true, role: 'user' },
    children: [
      { path: 'product-list', component: () => import('../views/user/ProductList.vue') },
      { path: 'product-detail/:id', component: () => import('../views/user/ProductDetail.vue') },
      { path: 'cart', component: () => import('../views/user/Cart.vue') },
      { path: 'profile', component: () => import('../views/user/Profile.vue') }
    ]
  },
  // 管理员路由
  {
    path: '/admin',
    component: AdminHome,
    meta: { requireAuth: true, role: 'admin' },
    children: [
      { path: 'user-manage', component: () => import('../views/admin/UserManage.vue') },
      { path: 'product-manage', component: () => import('../views/admin/ProductManage.vue') },
      { path: 'order-manage', component: () => import('../views/admin/OrderManage.vue') }
    ]
  },
  { path: '/:pathMatch(.*)*', component: () => import('../views/NotFound.vue') }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const userStr = localStorage.getItem('user')
  let user = null
  if (userStr) {
    user = JSON.parse(userStr)
  }
  if (to.meta.requireAuth) {
    if (!user) {
      next('/login')
    } else {
      if (user.role === to.meta.role) {
        next()
      } else {
        next('/login')
      }
    }
  } else {
    next()
  }
})

export default router