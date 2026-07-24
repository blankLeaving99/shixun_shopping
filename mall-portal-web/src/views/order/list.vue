<template>
  <div class="order-list-page">
    <van-nav-bar title="我的订单" left-arrow @click-left="$router.back()" />

    <van-tabs v-model:active="activeTab" @change="handleTabChange">
      <van-tab title="全部" :name="-1" />
      <van-tab title="待付款" :name="0" />
      <van-tab title="待发货" :name="1" />
      <van-tab title="待收货" :name="2" />
      <van-tab title="已完成" :name="3" />
    </van-tabs>

    <div class="order-list">
      <div class="order-card" v-for="order in orders" :key="order.orderNo" @click="$router.push(`/user/order/${order.orderNo}`)">
        <div class="order-header">
          <span class="order-no">订单号: {{ order.orderNo }}</span>
          <span class="order-status">{{ order.statusText }}</span>
        </div>
        <div class="order-items">
          <div class="item" v-for="item in order.items" :key="item.skuId">
            <van-image :src="item.skuImage" fit="cover" class="item-img" />
            <div class="item-info">
              <div class="name">{{ item.skuName }}</div>
              <div class="price-qty">
                <span>¥{{ item.price }}</span>
                <span>x{{ item.quantity }}</span>
              </div>
            </div>
          </div>
        </div>
        <div class="order-footer">
          <span class="total">共{{ order.items?.length }}件商品 合计: <b>¥{{ order.payAmount }}</b></span>
          <div class="actions">
            <van-button v-if="order.status === 0" size="small" type="primary" @click.stop="handleCancel(order)">取消</van-button>
            <van-button v-if="order.status === 0" size="small" type="danger" @click.stop="goPay(order)">去支付</van-button>
            <van-button v-if="order.status === 2" size="small" type="primary" @click.stop="handleConfirm(order)">确认收货</van-button>
          </div>
        </div>
      </div>

      <van-empty v-if="!orders.length" description="暂无订单" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showConfirmDialog, showToast } from 'vant'
import { getOrderList, cancelOrder, confirmReceive } from '@/api/order'

const route = useRoute()
const router = useRouter()
const activeTab = ref(Number(route.query.status) || -1)
const orders = ref<any[]>([])

const fetchOrders = async () => {
  try {
    const params: any = { page: 1, pageSize: 20 }
    if (activeTab.value !== -1) {
      params.status = activeTab.value
    }
    const res: any = await getOrderList(params)
    orders.value = res.data || []
  } catch (error) {
    console.error(error)
  }
}

const handleTabChange = () => {
  fetchOrders()
}

const handleCancel = async (order: any) => {
  await showConfirmDialog({ title: '提示', message: '确定取消订单吗？' })
  await cancelOrder(order.orderNo)
  showToast('已取消')
  fetchOrders()
}

const handleConfirm = async (order: any) => {
  await showConfirmDialog({ title: '提示', message: '确认已收到货物？' })
  await confirmReceive(order.orderNo)
  showToast('已确认收货')
  fetchOrders()
}

const goPay = (order: any) => {
  router.push(`/pay?orderNo=${order.orderNo}`)
}

onMounted(() => {
  fetchOrders()
})
</script>

<style lang="scss" scoped>
.order-list-page {
  background: #f5f5f5;
  min-height: 100vh;
}

.order-list {
  padding: 12px;
}

.order-card {
  background: #fff;
  border-radius: 8px;
  margin-bottom: 12px;
  overflow: hidden;

  .order-header {
    display: flex;
    justify-content: space-between;
    padding: 12px 16px;
    border-bottom: 1px solid #f5f5f5;

    .order-no {
      font-size: 13px;
      color: #666;
    }

    .order-status {
      font-size: 13px;
      color: #f44336;
    }
  }

  .order-items {
    .item {
      display: flex;
      padding: 12px 16px;

      .item-img {
        width: 60px;
        height: 60px;
      }

      .item-info {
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

  .order-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 12px 16px;
    border-top: 1px solid #f5f5f5;

    .total {
      font-size: 13px;
      color: #666;

      b {
        color: #f44336;
      }
    }

    .actions {
      display: flex;
      gap: 8px;
    }
  }
}
</style>
