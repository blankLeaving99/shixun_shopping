import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'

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
        meta: { title: '首页看板', icon: 'HomeFilled' }
      },
      {
        path: 'product',
        name: 'Product',
        redirect: '/product/list',
        meta: { title: '商品管理', icon: 'ShoppingCart' },
        children: [
          { path: 'list', name: 'ProductList', component: () => import('@/views/product/list.vue'), meta: { title: '商品列表' } },
          { path: 'edit/:id?', name: 'ProductEdit', component: () => import('@/views/product/edit.vue'), meta: { title: '商品编辑' } },
          { path: 'category', name: 'Category', component: () => import('@/views/product/category.vue'), meta: { title: '分类管理' } },
          { path: 'brand', name: 'Brand', component: () => import('@/views/product/brand.vue'), meta: { title: '品牌管理' } },
          { path: 'category-attr', name: 'CategoryAttr', component: () => import('@/views/product/category-attr.vue'), meta: { title: '分类属性' } }
        ]
      },
      {
        path: 'order',
        name: 'Order',
        redirect: '/order/list',
        meta: { title: '订单管理', icon: 'Document' },
        children: [
          { path: 'list', name: 'OrderList', component: () => import('@/views/order/list.vue'), meta: { title: '订单列表' } },
          { path: 'detail/:id', name: 'OrderDetail', component: () => import('@/views/order/detail.vue'), meta: { title: '订单详情' } }
        ]
      },
      {
        path: 'user',
        name: 'User',
        redirect: '/user/list',
        meta: { title: '用户管理', icon: 'User' },
        children: [
          { path: 'list', name: 'UserList', component: () => import('@/views/user/list.vue'), meta: { title: '用户列表' } },
          { path: 'detail', name: 'UserDetail', component: () => import('@/views/user/detail.vue'), meta: { title: '用户详情' } },
          { path: 'realname', name: 'Realname', component: () => import('@/views/user/realname.vue'), meta: { title: '实名认证' } }
        ]
      },
      {
        path: 'review',
        name: 'Review',
        redirect: '/review/list',
        meta: { title: '评价管理', icon: 'ChatDotRound' },
        children: [
          { path: 'list', name: 'ReviewList', component: () => import('@/views/review/list.vue'), meta: { title: '评价列表' } }
        ]
      },
      {
        path: 'content',
        name: 'Content',
        redirect: '/content/banner',
        meta: { title: '内容管理', icon: 'Notebook' },
        children: [
          { path: 'banner', name: 'Banner', component: () => import('@/views/content/banner.vue'), meta: { title: '轮播图管理' } },
          { path: 'article', name: 'Article', component: () => import('@/views/content/article.vue'), meta: { title: '文章管理' } },
          { path: 'notice', name: 'Notice', component: () => import('@/views/content/notice.vue'), meta: { title: '公告管理' } },
          { path: 'agreement', name: 'Agreement', component: () => import('@/views/content/agreement.vue'), meta: { title: '协议管理' } }
        ]
      },
      {
        path: 'marketing',
        name: 'Marketing',
        redirect: '/marketing/coupon',
        meta: { title: '营销管理', icon: 'Present' },
        children: [
          { path: 'coupon', name: 'Coupon', component: () => import('@/views/marketing/coupon.vue'), meta: { title: '优惠券管理' } },
          { path: 'seckill', name: 'Seckill', component: () => import('@/views/marketing/seckill.vue'), meta: { title: '秒杀管理' } },
          { path: 'group-buy', name: 'GroupBuy', component: () => import('@/views/marketing/group-buy.vue'), meta: { title: '拼团管理' } },
          { path: 'full-reduction', name: 'FullReduction', component: () => import('@/views/marketing/full-reduction.vue'), meta: { title: '满减管理' } }
        ]
      },
      {
        path: 'system',
        name: 'System',
        redirect: '/system/admin',
        meta: { title: '系统管理', icon: 'Setting' },
        children: [
          { path: 'admin', name: 'Admin', component: () => import('@/views/system/admin.vue'), meta: { title: '管理员管理' } },
          { path: 'role', name: 'Role', component: () => import('@/views/system/role.vue'), meta: { title: '角色管理' } },
          { path: 'menu', name: 'Menu', component: () => import('@/views/system/menu.vue'), meta: { title: '菜单管理' } },
          { path: 'dept', name: 'Dept', component: () => import('@/views/system/dept.vue'), meta: { title: '部门管理' } },
          { path: 'config', name: 'Config', component: () => import('@/views/system/config.vue'), meta: { title: '系统配置' } },
          { path: 'log', name: 'Log', component: () => import('@/views/system/log.vue'), meta: { title: '操作日志' } },
          { path: 'login-log', name: 'LoginLog', component: () => import('@/views/system/login-log.vue'), meta: { title: '登录日志' } },
          { path: 'shipping', name: 'Shipping', component: () => import('@/views/system/shipping.vue'), meta: { title: '运费模板' } },
          { path: 'sensitive', name: 'Sensitive', component: () => import('@/views/system/sensitive.vue'), meta: { title: '敏感词管理' } }
        ]
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, _from, next) => {
  NProgress.start()
  const token = localStorage.getItem('token')
  if (to.path === '/login') {
    next()
  } else if (!token) {
    next('/login')
  } else {
    next()
  }
})

router.afterEach(() => {
  NProgress.done()
})

export default router
