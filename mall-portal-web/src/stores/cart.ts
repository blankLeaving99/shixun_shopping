import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getCartList, addCart as addCartApi, updateCart as updateCartApi, removeCart as removeCartApi, getCartCount as getCartCountApi } from '@/api/cart'

export const useCartStore = defineStore('cart', () => {
  const items = ref<any[]>([])
  const count = ref(0)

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
      .filter(item => item.selected)
      .reduce((sum, item) => sum + item.price * item.count, 0)
  }

  const selectedCount = () => {
    return items.value.filter(item => item.selected).length
  }

  return {
    items,
    count,
    fetchCart,
    fetchCount,
    addCart,
    updateCart,
    removeCart,
    totalSelectedPrice,
    selectedCount
  }
})
