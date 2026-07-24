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
    path: '/user/signin',
    name: 'SignIn',
    component: () => import('@/views/user/signin.vue'),
    meta: { title: '签到' }
  },
  {
    path: '/user/message',
    name: 'Message',
    component: () => import('@/views/user/message.vue'),
    meta: { title: '消息中心' }
  },
  {
    path: '/user/realname',
    name: 'Realname',
    component: () => import('@/views/user/realname.vue'),
    meta: { title: '实名认证' }
  },
  {
    path: '/user/cancel',
    name: 'AccountCancel',
    component: () => import('@/views/user/cancel.vue'),
    meta: { title: '账号注销' }
  },
  {
    path: '/group-buy',
    name: 'GroupBuy',
    component: () => import('@/views/marketing/group-buy.vue'),
    meta: { title: '拼团活动' }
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
    path: '/forgot',
    name: 'ForgotPassword',
    component: () => import('@/views/auth/forgot.vue'),
    meta: { title: '忘记密码' }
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
  },
  {
    path: '/shops',
    name: 'ShopList',
    component: () => import('@/views/shop/ShopList.vue'),
    meta: { title: '店铺列表' }
  },
  {
    path: '/shop/:id',
    name: 'ShopDetail',
    component: () => import('@/views/shop/ShopDetail.vue'),
    meta: { title: '店铺详情' }
  },
  {
    path: '/merchant/apply',
    name: 'MerchantApply',
    component: () => import('@/views/merchant/Apply.vue'),
    meta: { title: '商家入驻' }
  },
  {
    path: '/merchant/center',
    name: 'MerchantCenter',
    component: () => import('@/views/merchant/MerchantCenter.vue'),
    meta: { title: '商家中心' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, _from, next) => {
  document.title = `${to.meta.title || ''} - 商城`
  const token = localStorage.getItem('token')
  const publicPaths = ['/', '/login', '/register', '/forgot', '/category', '/search', '/article', '/home']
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
