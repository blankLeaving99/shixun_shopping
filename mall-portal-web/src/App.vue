<template>
  <router-view />
  <van-tabbar v-if="showTabbar" v-model="active" route>
    <van-tabbar-item icon="home-o" to="/">首页</van-tabbar-item>
    <van-tabbar-item icon="apps-o" to="/category">分类</van-tabbar-item>
    <van-tabbar-item icon="cart-o" :badge="cartCount" to="/cart">购物车</van-tabbar-item>
    <van-tabbar-item icon="user-o" to="/user">我的</van-tabbar-item>
  </van-tabbar>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRoute } from 'vue-router'
import { useCartStore } from '@/stores/cart'

const route = useRoute()
const cartStore = useCartStore()
const active = ref(0)

const showTabbar = computed(() => {
  const hideTabbarRoutes = ['/login', '/register', '/order/confirm', '/pay']
  return !hideTabbarRoutes.some(path => route.path.startsWith(path))
})

const cartCount = computed(() => cartStore.count || '')
</script>

<style>
body {
  margin: 0;
  padding: 0;
  background: #f5f5f5;
}
</style>
