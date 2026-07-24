import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getMenuTree } from '@/api/system'

export const usePermissionStore = defineStore('permission', () => {
  const routes = ref<any[]>([])
  const permissions = ref<string[]>([])
  const menus = ref<any[]>([])

  const generateRoutes = async () => {
    try {
      const res: any = await getMenuTree()
      menus.value = res.data || []
      permissions.value = extractPermissions(res.data || [])
      return res.data || []
    } catch {
      menus.value = []
      permissions.value = []
      return []
    }
  }

  const extractPermissions = (menuList: any[]): string[] => {
    const perms: string[] = []
    const walk = (list: any[]) => {
      for (const item of list) {
        if (item.permissionCode) perms.push(item.permissionCode)
        if (item.children?.length) walk(item.children)
      }
    }
    walk(menuList)
    return perms
  }

  return { routes, permissions, menus, generateRoutes }
})
