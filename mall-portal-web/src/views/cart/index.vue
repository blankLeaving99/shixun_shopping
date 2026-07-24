<template>
  <div class="cart-page">
    <van-nav-bar title="购物车" />

    <div class="cart-list" v-if="cartStore.items.length">
      <van-swipe-cell v-for="item in cartStore.items" :key="item.skuId">
        <div class="cart-item" :class="{ invalid: item.invalid }">
          <van-checkbox
            :model-value="item.selected"
            :disabled="item.invalid"
            @update:model-value="handleSelect(item.skuId, $event)"
          />
          <van-image :src="item.image" fit="cover" class="item-img" />
          <div class="item-info">
            <div class="item-name">{{ item.skuName }}</div>
            <div class="item-specs">{{ item.specs }}</div>
            <div class="invalid-tag" v-if="item.invalid">已失效</div>
            <div class="item-bottom">
              <span class="item-price">¥{{ item.price }}</span>
              <van-stepper
                :model-value="item.count"
                :min="1"
                :max="99"
                :disabled="item.invalid"
                @update:model-value="handleCountChange(item.skuId, $event)"
              />
            </div>
          </div>
        </div>
        <template #right>
          <van-button square type="danger" text="删除" class="delete-btn" @click="handleDelete(item.skuId)" />
        </template>
      </van-swipe-cell>
    </div>

    <van-empty v-else description="购物车是空的" />

    <!-- 底部结算栏 -->
    <van-submit-bar v-if="cartStore.items.length" :price="cartStore.totalSelectedPrice() * 100" button-text="结算" @submit="handleSubmit">
      <van-checkbox :model-value="isAllSelected" @update:model-value="handleSelectAll">全选</van-checkbox>
    </van-submit-bar>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showConfirmDialog } from 'vant'
import { useCartStore } from '@/stores/cart'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const cartStore = useCartStore()
const userStore = useUserStore()

const isAllSelected = computed(() => {
  const validItems = cartStore.items.filter(item => !item.invalid)
  return validItems.length > 0 && validItems.every(item => item.selected)
})

const handleSelect = async (skuId: number, selected: boolean) => {
  await cartStore.updateCart(skuId, undefined, selected)
}

const handleSelectAll = async (selected: boolean) => {
  for (const item of cartStore.items) {
    if (!item.invalid) {
      await cartStore.updateCart(item.skuId, undefined, selected)
    }
  }
}

const handleCountChange = async (skuId: number, count: number) => {
  await cartStore.updateCart(skuId, count)
}

const handleDelete = async (skuId: number) => {
  await showConfirmDialog({ title: '提示', message: '确定删除吗？' })
  await cartStore.removeCart([skuId])
}

const handleSubmit = () => {
  if (!userStore.isLoggedIn) {
    router.push('/login')
    return
  }
  router.push('/order/confirm')
}

onMounted(() => {
  if (userStore.isLoggedIn) {
    cartStore.fetchCart()
  }
})
</script>

<style lang="scss" scoped>
.cart-page {
  padding-bottom: 100px;
}

.cart-item {
  display: flex;
  align-items: center;
  padding: 12px;
  background: #fff;

  &.invalid {
    opacity: 0.5;

    .item-img {
      filter: grayscale(100%);
    }
  }

  .item-img {
    width: 80px;
    height: 80px;
    margin: 0 12px;
  }

  .item-info {
    flex: 1;

    .item-name {
      font-size: 14px;
      line-height: 1.4;
    }

    .item-specs {
      font-size: 12px;
      color: #999;
      margin-top: 4px;
    }

    .invalid-tag {
      display: inline-block;
      font-size: 11px;
      color: #999;
      background: #f5f5f5;
      padding: 2px 6px;
      border-radius: 2px;
      margin-top: 4px;
    }

    .item-bottom {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-top: 8px;

      .item-price {
        font-size: 16px;
        color: #f44336;
        font-weight: bold;
      }
    }
  }
}

.delete-btn {
  height: 100%;
}
</style>
