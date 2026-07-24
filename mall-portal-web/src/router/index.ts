import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/home/index.vue'),
    meta: { title: '首页' }
  },
  {
    path: '/category',
    name: 'Category',
    component: () => import('@/views/product/category.vue'),
    meta: { title: '分类' }
  },
  {
    path: '/search',
    name: 'Search',
    component: () => import('@/views/product/search.vue'),
    meta: { title: '搜索' }
  },
  {
    path: '/product/:id',
    name: 'ProductDetail',
    component: () => import('@/views/product/detail.vue'),
    meta: { title: '商品详情' }
  },
  {
    path: '/cart',
    name: 'Cart',
    component: () => import('@/views/cart/index.vue'),
    meta: { title: '购物车' }
  },
  {
    path: '/order/confirm',
    name: 'OrderConfirm',
    component: () => import('@/views/order/confirm.vue'),
    meta: { title: '确认订单' }
  },
  {
    path: '/user/orders',
    name: 'UserOrders',
    component: () => import('@/views/order/list.vue'),
    meta: { title: '我的订单' }
  },
  {
    path: '/user/order/:orderNo',
    name: 'UserOrderDetail',
    component: () => import('@/views/order/detail.vue'),
    meta: { title: '订单详情' }
  },
  {
    path: '/pay',
    name: 'Pay',
    component: () => import('@/views/pay/index.vue'),
    meta: { title: '支付' }
  },
  {
    path: '/pay/result',
    name: 'PayResult',
    component: () => import('@/views/pay/result.vue'),
    meta: { title: '支付结果' }
  },
  {
    path: '/user/profile',
    name: 'UserProfile',
    component: () => import('@/views/user/index.vue'),
    meta: { title: '个人中心' }
  },
  {
    path: '/user/address',
    name: 'UserAddress',
    component: () => import('@/views/user/address.vue'),
    meta: { title: '收货地址' }
  },
  {
    path: '/user/coupons',
    name: 'UserCoupons',
    component: () => import('@/views/user/coupons.vue'),
    meta: { title: '我的优惠券' }
  },
  {
    path: '/user/reviews',
    name: 'UserReviews',
    component: () => import('@/views/user/reviews.vue'),
    meta: { title: '我的评价' }
  },
  {
    path: '/user/after-sale/:id',
    name: 'AfterSaleDetail',
    component: () => import('@/views/user/after-sale.vue'),
    meta: { title: '售后详情' }
  },
  {
    path: '/user/after-sale-list',
    name: 'AfterSaleList',
    component: () => import('@/views/user/after-sale-list.vue'),
    meta: { title: '我的售后' }
  },
  {
    path: '/user/after-sale-apply',
    name: 'AfterSaleApply',
    component: () => import('@/views/user/after-sale-apply.vue'),
    meta: { title: '申请售后' }
  },
  {
    path: '/user/points',
    name: 'UserPoints',
    component: () => import('@/views/user/points.vue'),
    meta: { title: '我的积分' }
  },
  {
    path: '/user/coupon-claim',
    name: 'CouponClaim',
    component: () => import('@/views/user/coupon-claim.vue'),
    meta: { title: '领券中心' }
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
    path: '/article',
    name: 'ArticleList',
    component: () => import('@/views/article/list.vue'),
    meta: { title: '帮助中心' }
  },
  {
    path: '/article/:id',
    name: 'ArticleDetail',
    component: () => import('@/views/article/detail.vue'),
    meta: { title: '文章详情' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, _from, next) => {
  document.title = `${to.meta.title || ''} - 商城`
  const token = localStorage.getItem('token')
  const publicPaths = ['/', '/login', '/register', '/category', '/search', '/article', '/home']
  const isPublic = publicPaths.some(p => to.path === p)
    || to.path.startsWith('/product/')
    || to.path.startsWith('/article/')
    || to.path === '/login'
    || to.path === '/register'

  if (!isPublic && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
