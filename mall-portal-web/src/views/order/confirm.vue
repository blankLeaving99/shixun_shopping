<template>
  <div class="order-confirm">
    <van-nav-bar title="确认订单" left-arrow @click-left="$router.back()" />

    <div class="address-section" @click="showAddressList = true">
      <div v-if="selectedAddress" class="address-info">
        <div class="name-phone">
          <span class="name">{{ selectedAddress.receiverName }}</span>
          <span class="phone">{{ selectedAddress.receiverPhone }}</span>
        </div>
        <div class="address">{{ selectedAddress.province }}{{ selectedAddress.city }}{{ selectedAddress.district }}{{ selectedAddress.detailAddress }}</div>
      </div>
      <div v-else class="no-address">请选择收货地址</div>
      <van-icon name="arrow" />
    </div>

    <div class="product-section">
      <div class="product-item" v-for="item in orderItems" :key="item.skuId">
        <van-image :src="item.image" fit="cover" class="product-img" />
        <div class="product-info">
          <div class="name">{{ item.skuName }}</div>
          <div class="specs">{{ item.specs }}</div>
          <div class="price-count">
            <span class="price">¥{{ item.price }}</span>
            <span class="count">x{{ item.count }}</span>
          </div>
        </div>
      </div>
    </div>

    <van-cell-group inset class="info-section">
      <van-cell title="配送方式" value="快递配送" />
      <van-cell title="订单备注">
        <template #label>
          <van-field v-model="remark" placeholder="选填，请先和商家协商一致" :border="false" />
        </template>
      </van-cell>
    </van-cell-group>

    <div class="amount-section">
      <div class="amount-row">
        <span>商品总额</span>
        <span>¥{{ totalAmount }}</span>
      </div>
      <div class="amount-row">
        <span>运费</span>
        <span>¥0.00</span>
      </div>
      <div class="amount-row total">
        <span>实付金额</span>
        <span class="pay-amount">¥{{ totalAmount }}</span>
      </div>
    </div>

    <van-submit-bar :price="totalAmount * 100" button-text="提交订单" @submit="handleSubmit" />

    <!-- 地址选择弹窗 -->
    <van-popup v-model:show="showAddressList" position="bottom" round style="height: 50%">
      <div class="address-popup">
        <div class="popup-header">
          <span>选择收货地址</span>
          <van-icon name="cross" @click="showAddressList = false" />
        </div>
        <div class="address-list">
          <div
            v-for="addr in addresses"
            :key="addr.id"
            class="address-item"
            :class="{ active: selectedAddress?.id === addr.id }"
            @click="selectAddress(addr)"
          >
            <div class="name-phone">
              <span class="name">{{ addr.receiverName }}</span>
              <span class="phone">{{ addr.receiverPhone }}</span>
              <van-tag v-if="addr.isDefault" type="primary" size="small">默认</van-tag>
            </div>
            <div class="address">{{ addr.province }}{{ addr.city }}{{ addr.district }}{{ addr.detailAddress }}</div>
          </div>
          <div v-if="!addresses.length" class="empty">暂无收货地址</div>
        </div>
        <van-button block type="primary" @click="$router.push('/user/address')" style="margin: 12px">
          新增收货地址
        </van-button>
      </div>
    </van-popup>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast, showLoadingToast, closeToast, showSuccessToast } from 'vant'
import { useCartStore } from '@/stores/cart'
import { submitOrder } from '@/api/order'
import { getAddressList } from '@/api/address'

const route = useRoute()
const router = useRouter()
const cartStore = useCartStore()

const selectedAddress = ref<any>(null)
const addresses = ref<any[]>([])
const orderItems = ref<any[]>([])
const remark = ref('')
const showAddressList = ref(false)

const totalAmount = computed(() => {
  return orderItems.value.reduce((sum, item) => sum + item.price * item.count, 0)
})

const selectAddress = (addr: any) => {
  selectedAddress.value = addr
  showAddressList.value = false
}

const handleSubmit = async () => {
  if (!selectedAddress.value) {
    showToast('请选择收货地址')
    return
  }

  showLoadingToast({ message: '提交中...', forbidClick: true })

  try {
    const res: any = await submitOrder({
      addressId: selectedAddress.value.id,
      skuIds: orderItems.value.map(item => item.skuId),
      remark: remark.value
    })
    closeToast()
    showSuccessToast('下单成功')
    // 跳转到支付页面
    const orderNo = res.data?.orderNo || ''
    router.replace(`/pay?orderNo=${orderNo}`)
  } catch (error) {
    closeToast()
  }
}

onMounted(async () => {
  // 加载地址列表
  try {
    const res: any = await getAddressList()
    addresses.value = res.data || []
    // 选择默认地址
    const defaultAddr = addresses.value.find((a: any) => a.isDefault)
    if (defaultAddr) {
      selectedAddress.value = defaultAddr
    } else if (addresses.value.length) {
      selectedAddress.value = addresses.value[0]
    }
  } catch (error) {
    console.error(error)
  }

  // 从购物车获取选中的商品
  if (route.query.from === 'cart') {
    orderItems.value = cartStore.items.filter(item => item.selected)
  } else if (route.query.skuId) {
    // 立即购买 - 从后端获取商品信息
    orderItems.value = [{
      skuId: Number(route.query.skuId),
      skuName: '商品',
      image: '',
      specs: '',
      price: 0,
      count: 1
    }]
  }
})
</script>

<style lang="scss" scoped>
.order-confirm {
  padding-bottom: 60px;
}

.address-section {
  display: flex;
  align-items: center;
  padding: 16px;
  background: #fff;
  margin-bottom: 12px;

  .address-info {
    flex: 1;

    .name-phone {
      .name {
        font-weight: bold;
        margin-right: 12px;
      }
    }

    .address {
      font-size: 13px;
      color: #666;
      margin-top: 8px;
    }
  }

  .no-address {
    flex: 1;
    color: #999;
  }
}

.product-section {
  background: #fff;
  padding: 12px;

  .product-item {
    display: flex;
    padding: 8px 0;
    border-bottom: 1px solid #f5f5f5;

    &:last-child {
      border-bottom: none;
    }

    .product-img {
      width: 80px;
      height: 80px;
    }

    .product-info {
      flex: 1;
      margin-left: 12px;

      .name {
        font-size: 14px;
      }

      .specs {
        font-size: 12px;
        color: #999;
        margin-top: 4px;
      }

      .price-count {
        display: flex;
        justify-content: space-between;
        margin-top: 8px;

        .price {
          color: #f44336;
          font-weight: bold;
        }

        .count {
          color: #999;
        }
      }
    }
  }
}

.info-section {
  margin-top: 12px;
}

.amount-section {
  margin-top: 12px;
  padding: 16px;
  background: #fff;

  .amount-row {
    display: flex;
    justify-content: space-between;
    padding: 8px 0;

    &.total {
      border-top: 1px solid #f5f5f5;
      padding-top: 12px;
      margin-top: 4px;

      .pay-amount {
        color: #f44336;
        font-size: 18px;
        font-weight: bold;
      }
    }
  }
}

.address-popup {
  .popup-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 16px;
    font-size: 16px;
    font-weight: bold;
  }

  .address-list {
    max-height: 300px;
    overflow-y: auto;

    .address-item {
      padding: 12px 16px;
      border-bottom: 1px solid #f5f5f5;

      &.active {
        background: #f0f7ff;
      }

      .name-phone {
        .name {
          font-weight: bold;
          margin-right: 8px;
        }

        .phone {
          color: #666;
        }
      }

      .address {
        font-size: 13px;
        color: #666;
        margin-top: 4px;
      }
    }

    .empty {
      text-align: center;
      padding: 40px;
      color: #999;
    }
  }
}
</style>
