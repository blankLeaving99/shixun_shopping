import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'

// 静态路由（不需要动态加载的）
export const constantRoutes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录' }
  }
]

// 动态路由映射表（组件路径 -> 动态导入函数）
const viewModules: Record<string, () => Promise<any>> = {
  'views/dashboard/index': () => import('@/views/dashboard/index.vue'),
  'views/product/list': () => import('@/views/product/list.vue'),
  'views/product/edit': () => import('@/views/product/edit.vue'),
  'views/product/category': () => import('@/views/product/category.vue'),
  'views/product/brand': () => import('@/views/product/brand.vue'),
  'views/product/category-attr': () => import('@/views/product/category-attr.vue'),
  'views/order/list': () => import('@/views/order/list.vue'),
  'views/order/detail': () => import('@/views/order/detail.vue'),
  'views/user/list': () => import('@/views/user/list.vue'),
  'views/user/detail': () => import('@/views/user/detail.vue'),
  'views/user/realname': () => import('@/views/user/realname.vue'),
  'views/review/list': () => import('@/views/review/list.vue'),
  'views/content/banner': () => import('@/views/content/banner.vue'),
  'views/content/article': () => import('@/views/content/article.vue'),
  'views/content/notice': () => import('@/views/content/notice.vue'),
  'views/content/agreement': () => import('@/views/content/agreement.vue'),
  'views/marketing/coupon': () => import('@/views/marketing/coupon.vue'),
  'views/marketing/seckill': () => import('@/views/marketing/seckill.vue'),
  'views/marketing/group-buy': () => import('@/views/marketing/group-buy.vue'),
  'views/marketing/full-reduction': () => import('@/views/marketing/full-reduction.vue'),
  'views/marketing/points': () => import('@/views/marketing/points.vue'),
  'views/content/ad': () => import('@/views/content/ad.vue'),
  'views/content/nav': () => import('@/views/content/nav.vue'),
  'views/system/admin': () => import('@/views/system/admin.vue'),
  'views/system/role': () => import('@/views/system/role.vue'),
  'views/system/menu': () => import('@/views/system/menu.vue'),
  'views/system/dept': () => import('@/views/system/dept.vue'),
  'views/system/config': () => import('@/views/system/config.vue'),
  'views/system/log': () => import('@/views/system/log.vue'),
  'views/system/login-log': () => import('@/views/system/login-log.vue'),
  'views/system/shipping': () => import('@/views/system/shipping.vue'),
  'views/system/sensitive': () => import('@/views/system/sensitive.vue'),
  'views/aftersale/list': () => import('@/views/aftersale/list.vue'),
  'views/shop/list': () => import('@/views/shop/ShopList.vue'),
  'views/shop/detail': () => import('@/views/shop/ShopDetail.vue'),
  'views/shop/apply': () => import('@/views/shop/ApplyList.vue')
}

// 将后端菜单树转换为路由
export function generateRoutes(menuList: any[]): RouteRecordRaw[] {
  const routes: RouteRecordRaw[] = []

  const buildRoute = (menu: any): RouteRecordRaw | null => {
    if (!menu.component || !menu.path) return null

    const componentPath = menu.component.replace(/^\//, '')
    const componentLoader = viewModules[componentPath]

    if (!componentLoader) return null

    const route: RouteRecordRaw = {
      path: menu.path,
      name: menu.name || menu.path,
      component: componentLoader,
      meta: {
        title: menu.title || menu.name,
        icon: menu.icon
      }
    }

    if (menu.children?.length) {
      route.children = menu.children
        .map((child: any) => buildRoute(child))
        .filter(Boolean) as RouteRecordRaw[]
      route.redirect = menu.children[0]?.path ? `${menu.path}/${menu.children[0].path}` : undefined
    }

    return route
  }

  for (const menu of menuList) {
    const route = buildRoute(menu)
    if (route) {
      routes.push(route)
    }
  }

  return routes
}

const router = createRouter({
  history: createWebHistory(),
  routes: constantRoutes
})

// 用于动态添加路由时避免重复
const addedRouteNames = new Set<string>()

export function addDynamicRoutes(menuList: any[]) {
  const dynamicRoutes = generateRoutes(menuList)
  const layoutRoute = {
    path: '/',
    component: () => import('@/layout/index.vue'),
    redirect: '/dashboard',
    children: dynamicRoutes
  }
  router.addRoute(layoutRoute)
}

export function resetRoutes() {
  const currentRoutes = router.getRoutes()
  for (const route of currentRoutes) {
    if (route.name && !constantRoutes.some(r => r.name === route.name)) {
      router.removeRoute(route.name)
    }
  }
  addedRouteNames.clear()
}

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
