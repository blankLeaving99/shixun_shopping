<template>
  <div class="coupon-page">
    <van-nav-bar title="我的优惠券" left-arrow @click-left="$router.back()" />

    <van-tabs v-model:active="activeTab" @change="handleTabChange">
      <van-tab title="未使用" :name="0" />
      <van-tab title="已使用" :name="1" />
      <van-tab title="已过期" :name="2" />
    </van-tabs>

    <div class="coupon-list">
      <div class="coupon-card" v-for="item in coupons" :key="item.id" :class="{ disabled: item.status !== 0 }">
        <div class="coupon-left">
          <div class="amount">
            <span class="symbol">¥</span>
            <span class="value">{{ item.coupon?.discountValue }}</span>
          </div>
          <div class="condition">满{{ item.coupon?.minAmount }}可用</div>
        </div>
        <div class="coupon-right">
          <div class="name">{{ item.coupon?.name }}</div>
          <div class="time">有效期至 {{ item.expireTime }}</div>
          <van-button v-if="item.status === 0" size="small" type="primary" @click="handleUse(item)">去使用</van-button>
          <van-tag v-else :type="(item.status === 1 ? 'success' : 'info') as any">
            {{ item.status === 1 ? '已使用' : '已过期' }}
          </van-tag>
        </div>
      </div>

      <van-empty v-if="!coupons.length" description="暂无优惠券" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/utils/request'

const router = useRouter()
const activeTab = ref(0)
const coupons = ref<any[]>([])

const fetchCoupons = async () => {
  try {
    const res: any = await request.get('/coupon/mine', { params: { status: activeTab.value } })
    coupons.value = res.data || []
  } catch (error) {
    console.error(error)
  }
}

const handleTabChange = () => {
  fetchCoupons()
}

const handleUse = (item: any) => {
  router.push('/category')
}

onMounted(() => {
  fetchCoupons()
})
</script>

<style lang="scss" scoped>
.coupon-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.coupon-list {
  padding: 12px;
}

.coupon-card {
  display: flex;
  background: #fff;
  border-radius: 8px;
  margin-bottom: 12px;
  overflow: hidden;

  &.disabled {
    opacity: 0.6;
  }

  .coupon-left {
    width: 100px;
    background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
    color: #fff;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;

    .amount {
      .symbol {
        font-size: 14px;
      }
      .value {
        font-size: 28px;
        font-weight: bold;
      }
    }

    .condition {
      font-size: 11px;
      opacity: 0.8;
      margin-top: 4px;
    }
  }

  .coupon-right {
    flex: 1;
    padding: 12px 16px;
    display: flex;
    flex-direction: column;
    justify-content: space-between;

    .name {
      font-size: 14px;
      font-weight: bold;
    }

    .time {
      font-size: 12px;
      color: #999;
    }
  }
}
</style>
