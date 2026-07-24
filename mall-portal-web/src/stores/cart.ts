import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getCartList, addCart as addCartApi, updateCart as updateCartApi, removeCart as removeCartApi, getCartCount as getCartCountApi, mergeCart as mergeCartApi } from '@/api/cart'

export const useCartStore = defineStore('cart', () => {
  const items = ref<any[]>([])
  const count = ref(0)

  const LOCAL_CART_KEY = 'localCart'

  const getLocalCart = (): { skuId: number; count: number }[] => {
    try {
      return JSON.parse(localStorage.getItem(LOCAL_CART_KEY) || '[]')
    } catch {
      return []
    }
  }

  const addLocalCart = (skuId: number, cartCount: number) => {
    const cart = getLocalCart()
    const exist = cart.find(item => item.skuId === skuId)
    if (exist) {
      exist.count += cartCount
    } else {
      cart.push({ skuId, count: cartCount })
    }
    localStorage.setItem(LOCAL_CART_KEY, JSON.stringify(cart))
    count.value = cart.reduce((sum, item) => sum + item.count, 0)
  }

  const clearLocalCart = () => {
    localStorage.removeItem(LOCAL_CART_KEY)
  }

  const mergeLocalCart = async () => {
    const localCart = getLocalCart()
    if (!localCart.length) return
    try {
      await mergeCartApi(localCart)
      clearLocalCart()
      await fetchCart()
      await fetchCount()
    } catch {
      // 静默失败
    }
  }

  const fetchCart = async () => {
    try {
      const res: any = await getCartList()
      items.value = res.data || []
    } catch (error) {
      console.error(error)
    }
  }

  const fetchCount = async () => {
    try {
      const res: any = await getCartCountApi()
      count.value = res.data || 0
    } catch (error) {
      console.error(error)
    }
  }

  const addCart = async (skuId: number, cartCount: number) => {
    await addCartApi({ skuId, count: cartCount })
    await fetchCount()
  }

  const updateCart = async (skuId: number, cartCount?: number, selected?: boolean) => {
    await updateCartApi({ skuId, count: cartCount, selected })
    await fetchCart()
    await fetchCount()
  }

  const removeCart = async (skuIds: number[]) => {
    await removeCartApi(skuIds)
    await fetchCart()
    await fetchCount()
  }

  const totalSelectedPrice = () => {
    return items.value
      .filter(item => item.selected && !item.invalid)
      .reduce((sum, item) => sum + item.price * item.count, 0)
  }

  const selectedCount = () => {
    return items.value.filter(item => item.selected && !item.invalid).length
  }

  return {
    items,
    count,
    fetchCart,
    fetchCount,
    addCart,
    addLocalCart,
    mergeLocalCart,
    updateCart,
    removeCart,
    totalSelectedPrice,
    selectedCount
  }
})
