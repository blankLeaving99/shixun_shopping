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
    path: '/order/list',
    name: 'OrderList',
    component: () => import('@/views/order/list.vue'),
    meta: { title: '我的订单' }
  },
  {
    path: '/order/:orderNo',
    name: 'OrderDetail',
    component: () => import('@/views/order/detail.vue'),
    meta: { title: '订单详情' }
  },
  {
    path: '/user',
    name: 'User',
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
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, _from, next) => {
  document.title = `${to.meta.title || ''} - 商城`
  next()
})

export default router
