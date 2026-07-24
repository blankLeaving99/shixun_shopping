<template>
  <div class="pay-page">
    <van-nav-bar title="支付" left-arrow @click-left="handleBack" />

    <div class="pay-info">
      <div class="order-no">订单号：{{ orderNo }}</div>
      <div class="pay-amount">支付金额：<span class="amount">¥{{ amount }}</span></div>
    </div>

    <div class="pay-methods">
      <van-cell-group inset>
        <van-cell title="支付方式" />
        <van-radio-group v-model="payType">
          <van-cell title="微信支付" clickable @click="payType = 1">
            <template #right-icon>
              <van-radio :name="1" />
            </template>
          </van-cell>
          <van-cell title="支付宝" clickable @click="payType = 2">
            <template #right-icon>
              <van-radio :name="2" />
            </template>
          </van-cell>
          <van-cell title="余额支付" clickable @click="payType = 3">
            <template #right-icon>
              <van-radio :name="3" />
            </template>
          </van-cell>
        </van-radio-group>
      </van-cell-group>
    </div>

    <div class="pay-btn-container">
      <van-button type="primary" block round @click="handlePay" :loading="loading">
        立即支付 ¥{{ amount }}
      </van-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast, showSuccessToast } from 'vant'
import { getOrderDetail } from '@/api/order'
import { createPayment } from '@/api/pay'

const route = useRoute()
const router = useRouter()

const orderNo = ref('')
const amount = ref('0.00')
const payType = ref(1)
const loading = ref(false)

const handleBack = () => {
  router.replace('/user/orders')
}

const handlePay = async () => {
  loading.value = true
  try {
    await createPayment({ orderNo: orderNo.value, payType: payType.value })
    showSuccessToast('支付成功')
    router.replace(`/pay/result?success=true&orderNo=${orderNo.value}&amount=${amount.value}`)
  } catch (e: any) {
    showToast({ message: e.message || '支付失败', type: 'fail' })
    router.replace(`/pay/result?success=false&orderNo=${orderNo.value}`)
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  orderNo.value = route.query.orderNo as string || ''
  if (orderNo.value) {
    try {
      const res: any = await getOrderDetail(orderNo.value)
      amount.value = res.data?.payAmount || '0.00'
    } catch (error) {
      console.error(error)
    }
  }
})
</script>

<style lang="scss" scoped>
.pay-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.pay-info {
  margin: 12px;
  padding: 20px;
  background: #fff;
  border-radius: 8px;

  .order-no {
    font-size: 14px;
    color: #666;
  }

  .pay-amount {
    margin-top: 12px;
    font-size: 14px;

    .amount {
      font-size: 28px;
      color: #f44336;
      font-weight: bold;
    }
  }
}

.pay-methods {
  margin: 12px;
}

.pay-btn-container {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 12px 16px;
  background: #fff;
}
</style>
