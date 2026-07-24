<template>
  <div class="order-detail-page">
    <van-nav-bar title="订单详情" left-arrow @click-left="$router.back()" />

    <div class="status-banner" :class="'status-' + order.status">
      <van-icon :name="statusIcon" size="40" />
      <span class="status-text">{{ order.statusText }}</span>
    </div>

    <div class="address-section">
      <van-icon name="location-o" />
      <div class="address-info">
        <div class="name-phone">
          <span>{{ order.receiverName }}</span>
          <span>{{ order.receiverPhone }}</span>
        </div>
        <div class="address">{{ order.receiverAddress }}</div>
      </div>
    </div>

    <div class="product-section">
      <div class="product-item" v-for="item in order.items" :key="item.skuId">
        <van-image :src="item.skuImage" fit="cover" class="product-img" />
        <div class="product-info">
          <div class="name">{{ item.skuName }}</div>
          <div class="price-qty">
            <span>¥{{ item.price }}</span>
            <span>x{{ item.quantity }}</span>
          </div>
        </div>
      </div>
    </div>

    <van-cell-group inset class="info-section">
      <van-cell title="订单编号" :value="order.orderNo" />
      <van-cell title="下单时间" :value="order.createTime" />
      <van-cell title="支付时间" :value="order.payTime || '-'" />
    </van-cell-group>

    <div class="amount-section">
      <div class="row">
        <span>商品总额</span>
        <span>¥{{ order.totalAmount }}</span>
      </div>
      <div class="row">
        <span>运费</span>
        <span>¥{{ order.freightAmount }}</span>
      </div>
      <div class="row total">
        <span>实付金额</span>
        <span class="pay-amount">¥{{ order.payAmount }}</span>
      </div>
    </div>

    <div class="actions-section" v-if="order.status === 0 || order.status === 2 || order.status === 3 || order.status === 4">
      <van-button v-if="order.status === 0" type="default" block @click="handleCancel">取消订单</van-button>
      <van-button v-if="order.status === 0" type="danger" block @click="goPay">去支付</van-button>
      <van-button v-if="order.status === 2" type="primary" block @click="handleConfirm">确认收货</van-button>
      <van-button v-if="order.status === 3" size="small" type="warning" @click="$router.push('/user/after-sale-apply?id=' + order.id)">申请售后</van-button>
      <van-button v-if="order.status === 3 || order.status === 4" type="primary" block @click="handleRebuy">再次购买</van-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showConfirmDialog, showToast } from 'vant'
import { getOrderDetail, cancelOrder, confirmReceive, rebuyOrder } from '@/api/order'

const route = useRoute()
const router = useRouter()
const order = ref<any>({})

const statusIcon = computed(() => {
  const map: Record<number, string> = {
    0: 'clock-o',
    1: 'logistics',
    2: 'logistics',
    3: 'passed'
  }
  return map[order.value.status] || 'info-o'
})

const fetchDetail = async () => {
  try {
    const res: any = await getOrderDetail(route.params.orderNo as string)
    order.value = res.data
  } catch (error) {
    console.error(error)
  }
}

const handleCancel = async () => {
  await showConfirmDialog({ title: '提示', message: '确定取消订单吗？' })
  await cancelOrder(order.value.orderNo)
  showToast('已取消')
  fetchDetail()
}

const handleConfirm = async () => {
  await showConfirmDialog({ title: '提示', message: '确认已收到货物？' })
  await confirmReceive(order.value.orderNo)
  showToast('已确认收货')
  fetchDetail()
}

const goPay = () => {
  router.push(`/pay?orderNo=${order.value.orderNo}`)
}

const handleRebuy = async () => {
  try {
    await rebuyOrder(order.value.orderNo)
    showToast('已加入购物车')
    router.push('/cart')
  } catch {
    // 静默失败
  }
}

onMounted(() => {
  fetchDetail()
})
</script>

<style lang="scss" scoped>
.order-detail-page {
  background: #f5f5f5;
  min-height: 100vh;
  padding-bottom: 80px;
}

.status-banner {
  display: flex;
  align-items: center;
  padding: 30px 20px;
  color: #fff;

  &.status-0 {
    background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  }

  &.status-1 {
    background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  }

  &.status-2 {
    background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
  }

  &.status-3 {
    background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
  }

  .status-text {
    font-size: 18px;
    font-weight: bold;
    margin-left: 12px;
  }
}

.address-section {
  display: flex;
  padding: 16px;
  background: #fff;
  margin-bottom: 12px;

  .address-info {
    margin-left: 12px;

    .name-phone {
      span:first-child {
        font-weight: bold;
        margin-right: 12px;
      }
    }

    .address {
      font-size: 13px;
      color: #666;
      margin-top: 4px;
    }
  }
}

.product-section {
  background: #fff;
  padding: 12px;
  margin-bottom: 12px;

  .product-item {
    display: flex;
    padding: 8px 0;

    .product-img {
      width: 60px;
      height: 60px;
    }

    .product-info {
      flex: 1;
      margin-left: 12px;

      .name {
        font-size: 14px;
      }

      .price-qty {
        display: flex;
        justify-content: space-between;
        margin-top: 8px;
        font-size: 13px;
        color: #666;
      }
    }
  }
}

.info-section {
  margin-bottom: 12px;
}

.amount-section {
  background: #fff;
  padding: 16px;

  .row {
    display: flex;
    justify-content: space-between;
    padding: 8px 0;

    &.total {
      border-top: 1px solid #f5f5f5;
      margin-top: 4px;
      padding-top: 12px;

      .pay-amount {
        color: #f44336;
        font-size: 18px;
        font-weight: bold;
      }
    }
  }
}

.actions-section {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  gap: 12px;
  padding: 12px 16px;
  background: #fff;
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.05);
}
</style>
