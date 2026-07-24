import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, register as registerApi, getUserInfo as getUserInfoApi } from '@/api/auth'
import { useCartStore } from '@/stores/cart'
import router from '@/router'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref<any>(null)

  const isLoggedIn = computed(() => !!token.value)

  const login = async (username: string, password: string, captchaId?: string, captchaCode?: string) => {
    const res: any = await loginApi({ username, password, captchaId: captchaId || '', captchaCode: captchaCode || '' })
    token.value = res.data.accessToken
    localStorage.setItem('token', res.data.accessToken)
    localStorage.setItem('userInfo', JSON.stringify(res.data))
    // 登录后合并本地购物车到服务端
    try {
      const cartStore = useCartStore()
      await cartStore.mergeLocalCart()
    } catch {
      // 静默失败
    }
    return res.data
  }

  const register = async (phone: string, password: string) => {
    await registerApi({ phone, password })
  }

  const logout = () => {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    router.push('/')
  }

  const getUserInfo = () => {
    const info = localStorage.getItem('userInfo')
    if (info) {
      userInfo.value = JSON.parse(info)
    }
    return userInfo.value
  }

  const fetchUserInfo = async () => {
    try {
      const res: any = await getUserInfoApi()
      userInfo.value = res.data
      localStorage.setItem('userInfo', JSON.stringify(res.data))
    } catch (e) {
      console.error('Failed to fetch user info', e)
    }
  }

  return {
    token,
    userInfo,
    isLoggedIn,
    login,
    register,
    logout,
    getUserInfo,
    fetchUserInfo
  }
})
