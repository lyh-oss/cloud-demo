import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/HomePage.vue')
  },
  {
    path: '/test',
    name: 'Test',
    component: () => import('@/views/Test.vue')
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue')
  },
  {
    path: '/search',
    name: 'Search',
    component: () => import('@/views/SearchPage.vue')
  },
  {
    path: '/product/:id',
    name: 'ProductDetail',
    component: () => import('@/views/ProductDetail.vue')
  },
  {
    path: '/cart',
    name: 'Cart',
    component: () => import('@/views/CartPage.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/checkout',
    name: 'Checkout',
    component: () => import('@/views/Checkout.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/orders',
    name: 'Orders',
    component: () => import('@/views/Orders.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/order/:id',
    name: 'OrderDetail',
    component: () => import('@/views/OrderDetail.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('@/views/Profile.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/favorites',
    name: 'Favorites',
    component: () => import('@/views/Favorites.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/my-evaluations',
    name: 'MyEvaluations',
    component: () => import('@/views/MyEvaluations.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/category/:id',
    name: 'CategoryProducts',
    component: () => import('@/views/CategoryProducts.vue')
  },
  {
    path: '/admin/login',
    name: 'AdminLogin',
    component: () => import('@/views/admin/AdminLogin.vue')
  },
  {
    path: '/admin/test',
    name: 'AdminTest',
    component: () => import('@/views/admin/TestPage.vue')
  },
  {
    path: '/admin/debug',
    name: 'AdminDebug',
    component: () => import('@/views/admin/AdminDebug.vue')
  },
  {
    path: '/admin',
    name: 'AdminLayout',
    component: () => import('@/views/admin/AdminLayout.vue'),
    meta: { requiresAdminAuth: true },
    children: [
      {
        path: '',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/Dashboard.vue')
      },
      {
        path: 'users',
        name: 'AdminUsers',
        component: () => import('@/views/admin/AdminUsers.vue')
      },
      {
        path: 'products',
        name: 'AdminProducts',
        component: () => import('@/views/admin/AdminProducts.vue')
      },
      {
        path: 'categories',
        name: 'AdminCategories',
        component: () => import('@/views/admin/AdminCategories.vue')
      },
      {
        path: 'orders',
        name: 'AdminOrders',
        component: () => import('@/views/admin/AdminOrders.vue')
      },
      {
        path: 'evaluations',
        name: 'AdminEvaluations',
        component: () => import('@/views/admin/AdminEvaluations.vue')
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const adminToken = localStorage.getItem('adminToken')
  const isLoggedIn = !!token
  const isAdminLoggedIn = !!adminToken

  console.log('Route guard - to:', to.path)
  console.log('Route guard - from:', from.path)
  console.log('Route guard - requiresAdminAuth:', to.meta.requiresAdminAuth)
  console.log('Route guard - isAdminLoggedIn:', isAdminLoggedIn)
  console.log('Route guard - adminToken:', adminToken ? 'exists' : 'null')

  // 如果访问的是管理员登录页，且已经登录，直接跳转到管理后台
  if (to.path === '/admin/login' && isAdminLoggedIn) {
    console.log('Route guard - already logged in, redirecting to /admin')
    next({ path: '/admin' })
    return
  }

  // 如果需要管理员认证但未登录，跳转到登录页
  if (to.meta.requiresAdminAuth && !isAdminLoggedIn) {
    console.log('Route guard - redirecting to /admin/login')
    next({ path: '/admin/login', query: { redirect: to.fullPath } })
    return
  }

  // 普通用户认证检查
  if (to.meta.requiresAuth && !isLoggedIn) {
    console.log('Route guard - redirecting to /login')
    next({ path: '/login', query: { redirect: to.fullPath } })
    return
  }

  console.log('Route guard - proceeding to:', to.path)
  next()
})

export default router
