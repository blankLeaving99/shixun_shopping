import { defineStore } from 'pinia'
import { ref, watch } from 'vue'

export const useAppStore = defineStore('app', () => {
  const sidebar = ref({
    opened: localStorage.getItem('sidebarStatus') !== 'closed',
    withoutAnimation: false
  })

  const device = ref<'desktop' | 'mobile'>('desktop')
  const size = ref(localStorage.getItem('size') || 'default')

  const theme = ref(localStorage.getItem('theme') || 'light')

  const toggleSidebar = () => {
    sidebar.value.opened = !sidebar.value.opened
    sidebar.value.withoutAnimation = false
    localStorage.setItem('sidebarStatus', sidebar.value.opened ? 'opened' : 'closed')
  }

  const closeSidebar = () => {
    sidebar.value.opened = false
    sidebar.value.withoutAnimation = true
    localStorage.setItem('sidebarStatus', 'closed')
  }

  const toggleDevice = (val: 'desktop' | 'mobile') => {
    device.value = val
  }

  const setSize = (val: string) => {
    size.value = val
    localStorage.setItem('size', val)
  }

  const setTheme = (val: string) => {
    theme.value = val
    localStorage.setItem('theme', val)
  }

  return { sidebar, device, size, theme, toggleSidebar, closeSidebar, toggleDevice, setSize, setTheme }
})
