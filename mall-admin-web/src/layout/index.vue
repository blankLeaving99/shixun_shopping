<template>
  <el-container class="layout-container">
    <el-aside :width="isCollapse ? '64px' : '220px'" class="aside">
      <div class="logo">
        <img src="@/assets/logo.svg" alt="logo" v-if="!isCollapse" />
        <span v-else>M</span>
      </div>
      <el-menu
        :default-active="route.path"
        :collapse="isCollapse"
        router
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
      >
        <template v-for="item in menuList" :key="item.path">
          <el-sub-menu v-if="item.children && item.children.length > 1" :index="item.path">
            <template #title>
              <el-icon><component :is="item.icon" /></el-icon>
              <span>{{ item.title }}</span>
            </template>
            <el-menu-item
              v-for="child in item.children"
              :key="child.path"
              :index="item.path + '/' + child.path"
            >
              {{ child.title }}
            </el-menu-item>
          </el-sub-menu>
          <el-menu-item v-else :index="item.path">
            <el-icon><component :is="item.icon" /></el-icon>
            <span>{{ item.children?.[0]?.title || item.title }}</span>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="isCollapse = !isCollapse">
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item v-for="item in breadcrumbs" :key="item">
              {{ item }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" :src="userInfo?.avatar" />
              <span class="username">{{ userInfo?.nickname || '管理员' }}</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { getMenuTree } from '@/api/system'

const route = useRoute()
const userStore = useUserStore()
const isCollapse = ref(false)

const userInfo = computed(() => userStore.getUserInfo())

const menuList = ref<any[]>([])

const fetchMenuList = async () => {
  try {
    const res: any = await getMenuTree()
    menuList.value = convertMenuTree(res.data || [])
  } catch {
    // 使用默认菜单
    menuList.value = [
      { path: '/dashboard', title: '首页看板', icon: 'HomeFilled' },
      {
        path: '/product', title: '商品管理', icon: 'ShoppingCart',
        children: [
          { path: 'list', title: '商品列表' },
          { path: 'category', title: '分类管理' },
          { path: 'brand', title: '品牌管理' }
        ]
      },
      {
        path: '/order', title: '订单管理', icon: 'Document',
        children: [{ path: 'list', title: '订单列表' }]
      },
      {
        path: '/user', title: '用户管理', icon: 'User',
        children: [{ path: 'list', title: '用户列表' }]
      },
      {
        path: '/system', title: '系统管理', icon: 'Setting',
        children: [
          { path: 'admin', title: '管理员管理' },
          { path: 'role', title: '角色管理' },
          { path: 'menu', title: '菜单管理' }
        ]
      }
    ]
  }
}

const convertMenuTree = (menus: any[]) => {
  return menus.map(menu => ({
    path: menu.path,
    title: menu.name,
    icon: menu.icon,
    children: menu.children?.length ? convertMenuTree(menu.children) : undefined
  }))
}

const breadcrumbs = computed(() => {
  const matched = route.matched.filter(item => item.meta?.title)
  return matched.map(item => item.meta.title as string)
})

const handleCommand = (command: string) => {
  if (command === 'logout') {
    userStore.logout()
  }
}

onMounted(() => {
  fetchMenuList()
  userStore.loadPermissions()
})
</script>

<style lang="scss" scoped>
.layout-container {
  height: 100vh;
}

.aside {
  background-color: #304156;
  transition: width 0.3s;
  overflow: hidden;

  .logo {
    height: 60px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    font-size: 24px;
    font-weight: bold;

    img {
      height: 40px;
    }
  }
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid #eee;
  background: #fff;

  .header-left {
    display: flex;
    align-items: center;
    gap: 16px;

    .collapse-btn {
      font-size: 20px;
      cursor: pointer;
    }
  }

  .header-right {
    .user-info {
      display: flex;
      align-items: center;
      gap: 8px;
      cursor: pointer;

      .username {
        font-size: 14px;
      }
    }
  }
}

.main {
  background: #f5f7fa;
}
</style>
