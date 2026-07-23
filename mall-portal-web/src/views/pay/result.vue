<template>
  <div class="pay-result">
    <van-nav-bar title="支付结果" />

    <div class="result-content">
      <van-icon name="success" size="64" color="#07c160" />
      <div class="title">支付成功</div>
      <div class="amount">¥{{ amount }}</div>
    </div>

    <div class="btn-group">
      <van-button round block type="primary" @click="$router.replace('/user/orders')">
        查看订单
      </van-button>
      <van-button round block plain @click="$router.replace('/')">
        返回首页
      </van-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const amount = ref('0.00')

onMounted(() => {
  amount.value = route.query.amount as string || '0.00'
})
</script>

<style lang="scss" scoped>
.pay-result {
  min-height: 100vh;
  background: #fff;
}

.result-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 60px 0 40px;

  .title {
    margin-top: 16px;
    font-size: 20px;
    font-weight: bold;
  }

  .amount {
    margin-top: 8px;
    font-size: 24px;
    color: #f44336;
    font-weight: bold;
  }
}

.btn-group {
  padding: 0 20px;

  .van-button {
    margin-bottom: 12px;
  }
}
</style>
