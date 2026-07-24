<template>
  <div class="coupon-claim-page">
    <van-nav-bar title="领券中心" left-arrow @click-left="$router.back()" />

    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
      <van-list v-model:loading="loading" :finished="finished" finished-text="没有更多了" @load="fetchList">
        <div class="coupon-card" v-for="item in couponList" :key="item.id">
          <div class="coupon-left" :class="item.type === 1 ? 'type-discount' : 'type-amount'">
            <div class="amount">
              <span v-if="item.type === 1" class="discount-val">{{ item.amount }}折</span>
              <span v-else class="money-val">¥{{ item.amount }}</span>
            </div>
            <div class="min-amount">满{{ item.minAmount }}可用</div>
          </div>
          <div class="coupon-right">
            <div class="coupon-name">{{ item.name }}</div>
            <div class="coupon-desc">{{ item.description || '全场通用' }}</div>
            <div class="coupon-footer">
              <span class="remain">剩余 {{ item.remainCount || 0 }} 张</span>
              <van-button
                type="primary"
                size="small"
                round
                :disabled="item.remainCount <= 0"
                @click="handleClaim(item)"
                :loading="claimingId === item.id"
              >
                领取
              </van-button>
            </div>
          </div>
        </div>

        <van-empty v-if="!loading && couponList.length === 0" description="暂无可领取的优惠券" />
      </van-list>
    </van-pull-refresh>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { showToast } from 'vant'
import { getAvailableCoupons, receiveCoupon } from '@/api/coupon'

const couponList = ref<any[]>([])
const loading = ref(false)
const finished = ref(false)
const refreshing = ref(false)
const claimingId = ref<number | null>(null)

const fetchList = async () => {
  try {
    const res: any = await getAvailableCoupons()
    couponList.value = res.data || []
    finished.value = true
  } catch {
    finished.value = true
  } finally {
    loading.value = false
    refreshing.value = false
  }
}

const onRefresh = () => {
  couponList.value = []
  finished.value = false
  loading.value = true
  fetchList()
}

const handleClaim = async (item: any) => {
  claimingId.value = item.id
  try {
    await receiveCoupon(item.id)
    showToast('领取成功')
    item.remainCount = Math.max(0, (item.remainCount || 0) - 1)
  } catch {
    // 错误已在 request 拦截器处理
  } finally {
    claimingId.value = null
  }
}
</script>

<style lang="scss" scoped>
.coupon-claim-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.coupon-card {
  display: flex;
  margin: 12px;
  background: #fff;
  border-radius: 8px;
  overflow: hidden;

  .coupon-left {
    width: 100px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 16px;
    color: #fff;

    &.type-amount {
      background: linear-gradient(135deg, #f44336, #ff6b6b);
    }

    &.type-discount {
      background: linear-gradient(135deg, #667eea, #764ba2);
    }

    .amount {
      .money-val, .discount-val {
        font-size: 24px;
        font-weight: bold;
      }
    }

    .min-amount {
      font-size: 11px;
      opacity: 0.9;
      margin-top: 4px;
    }
  }

  .coupon-right {
    flex: 1;
    padding: 12px 16px;
    display: flex;
    flex-direction: column;
    justify-content: space-between;

    .coupon-name {
      font-size: 14px;
      color: #333;
      font-weight: 500;
    }

    .coupon-desc {
      font-size: 12px;
      color: #999;
      margin-top: 4px;
    }

    .coupon-footer {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-top: 8px;

      .remain {
        font-size: 11px;
        color: #999;
      }
    }
  }
}
</style>
