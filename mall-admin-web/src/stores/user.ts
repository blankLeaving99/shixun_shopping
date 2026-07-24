import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login as loginApi } from '@/api/auth'
import { getMenuTree } from '@/api/system'
import router from '@/router'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref<any>(null)
  const permissions = ref<string[]>([])
  const menus = ref<any[]>([])

  const login = async (username: string, password: string, captcha?: string) => {
    const res: any = await loginApi({ username, password, captcha })
    token.value = res.data.accessToken
    localStorage.setItem('token', res.data.accessToken)
    localStorage.setItem('userInfo', JSON.stringify(res.data))
    return res.data
  }

  const loadPermissions = async () => {
    try {
      const res: any = await getMenuTree()
      menus.value = res.data || []
      permissions.value = extractPermissions(res.data || [])
    } catch (e) {
      console.error('加载权限失败', e)
    }
  }

  const extractPermissions = (menuList: any[]): string[] => {
    const perms: string[] = []
    const walk = (list: any[]) => {
      for (const item of list) {
        if (item.permissionCode) perms.push(item.permissionCode)
        if (item.children && item.children.length) walk(item.children)
      }
    }
    walk(menuList)
    return perms
  }

  const logout = () => {
    token.value = ''
    userInfo.value = null
    permissions.value = []
    menus.value = []
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    router.push('/login')
  }

  const getUserInfo = () => {
    const info = localStorage.getItem('userInfo')
    if (info) {
      userInfo.value = JSON.parse(info)
    }
    return userInfo.value
  }

  return {
    token,
    userInfo,
    permissions,
    menus,
    login,
    logout,
    getUserInfo,
    loadPermissions
  }
})
