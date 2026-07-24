<template>
  <div class="merchant-center">
    <van-nav-bar title="商家中心" left-arrow @click-left="$router.back()" />

    <!-- 商家信息 -->
    <div class="merchant-header">
      <van-image :src="merchantInfo.logo" fit="cover" class="merchant-logo" />
      <div class="merchant-info">
        <div class="merchant-name">{{ merchantInfo.shopName }}</div>
        <div class="merchant-status">
          <van-tag :type="merchantInfo.status === 1 ? 'success' : 'warning'">
            {{ merchantInfo.status === 1 ? '营业中' : '待审核' }}
          </van-tag>
        </div>
      </div>
    </div>

    <!-- 经营数据 -->
    <div class="stats-section">
      <div class="stats-title">经营数据</div>
      <div class="stats-grid">
        <div class="stat-item">
          <div class="stat-value">{{ stats.todaySales || 0 }}</div>
          <div class="stat-label">今日销售额</div>
        </div>
        <div class="stat-item">
          <div class="stat-value">{{ stats.todayOrders || 0 }}</div>
          <div class="stat-label">今日订单</div>
        </div>
        <div class="stat-item">
          <div class="stat-value">{{ stats.totalProducts || 0 }}</div>
          <div class="stat-label">商品总数</div>
        </div>
        <div class="stat-item">
          <div class="stat-value">{{ stats.totalFollowers || 0 }}</div>
          <div class="stat-label">粉丝数</div>
        </div>
      </div>
    </div>

    <!-- 功能菜单 -->
    <div class="menu-section">
      <van-cell-group inset>
        <van-cell title="商品管理" is-link icon="shop-o" @click="activeTab = 'products'" />
        <van-cell title="订单管理" is-link icon="orders-o" @click="activeTab = 'orders'" />
        <van-cell title="店铺设置" is-link icon="setting-o" @click="$router.push('/shop/settings')" />
        <van-cell title="数据统计" is-link icon="chart-trending-o" @click="$router.push('/merchant/stats')" />
      </van-cell-group>
    </div>

    <!-- 商品管理 -->
    <div class="tab-content" v-if="activeTab === 'products'">
      <div class="tab-header">
        <span class="tab-title">商品列表</span>
        <van-button size="small" type="primary" @click="$router.push('/merchant/product/add')">
          添加商品
        </van-button>
      </div>
      <div class="product-list">
        <div class="product-item" v-for="product in products" :key="product.id">
          <van-image :src="product.mainImages?.[0]" fit="cover" class="product-img" />
          <div class="product-info">
            <div class="product-name">{{ product.spuName }}</div>
            <div class="product-price">¥{{ product.priceMin }}</div>
            <div class="product-status">
              <van-tag :type="product.status === 1 ? 'success' : 'default'" size="small">
                {{ product.status === 1 ? '上架' : '下架' }}
              </van-tag>
            </div>
          </div>
          <div class="product-actions">
            <van-button size="small" plain @click="editProduct(product)">编辑</van-button>
            <van-button size="small" plain type="danger" @click="removeProduct(product)">删除</van-button>
          </div>
        </div>
      </div>
      <van-empty v-if="!products.length" description="暂无商品" />
    </div>

    <!-- 订单管理 -->
    <div class="tab-content" v-if="activeTab === 'orders'">
      <van-tabs v-model:active="orderTab" shrink>
        <van-tab title="待发货" :badge="orderStats.pendingShip || ''" />
        <van-tab title="待收货" :badge="orderStats.pendingReceive || ''" />
        <van-tab title="已完成" />
      </van-tabs>
      <div class="order-list">
        <div class="order-item" v-for="order in orders" :key="order.orderNo">
          <div class="order-header">
            <span class="order-no">订单号：{{ order.orderNo }}</span>
            <span class="order-time">{{ order.createTime }}</span>
          </div>
          <div class="order-products">
            <div class="order-product" v-for="item in order.items" :key="item.id">
              <van-image :src="item.mainImage" fit="cover" class="product-img" />
              <div class="product-detail">
                <div class="product-name">{{ item.spuName }}</div>
                <div class="product-spec">{{ item.specText }}</div>
              </div>
              <div class="product-right">
                <div class="product-price">¥{{ item.price }}</div>
                <div class="product-qty">x{{ item.quantity }}</div>
              </div>
            </div>
          </div>
          <div class="order-footer">
            <span class="order-total">合计：¥{{ order.totalAmount }}</span>
            <van-button
              v-if="order.status === 1"
              size="small"
              type="primary"
              @click="handleShip(order)"
            >
              发货
            </van-button>
          </div>
        </div>
      </div>
      <van-empty v-if="!orders.length" description="暂无订单" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showToast, showConfirmDialog } from 'vant'
import { getMerchantInfo, getMerchantStats, getMerchantProducts, deleteMerchantProduct, getMerchantOrders, shipOrder } from '@/api/shop'

const router = useRouter()

const merchantInfo = ref<any>({})
const stats = ref<any>({})
const products = ref<any[]>([])
const orders = ref<any[]>([])
const activeTab = ref('products')
const orderTab = ref(0)
const orderStats = ref<any>({})

const fetchMerchantInfo = async () => {
  try {
    const res: any = await getMerchantInfo()
    merchantInfo.value = res.data
  } catch {
    // 静默失败
  }
}

const fetchStats = async () => {
  try {
    const res: any = await getMerchantStats()
    stats.value = res.data
  } catch {
    // 静默失败
  }
}

const fetchProducts = async () => {
  try {
    const res: any = await getMerchantProducts({ page: 1, pageSize: 50 })
    products.value = res.data?.list || []
  } catch {
    // 静默失败
  }
}

const fetchOrders = async () => {
  try {
    const statusMap = [undefined, 1, 2, 3]
    const res: any = await getMerchantOrders({
      status: statusMap[orderTab.value],
      page: 1,
      pageSize: 20
    })
    orders.value = res.data?.list || []
    orderStats.value = res.data?.stats || {}
  } catch {
    // 静默失败
  }
}

const editProduct = (product: any) => {
  router.push(`/merchant/product/edit/${product.id}`)
}

const removeProduct = async (product: any) => {
  try {
    await showConfirmDialog({ title: '确认删除', message: '确定要删除该商品吗？' })
    await deleteMerchantProduct(product.id)
    showToast('已删除')
    fetchProducts()
  } catch {
    // 取消或失败
  }
}

const handleShip = async (order: any) => {
  try {
    await showConfirmDialog({ title: '确认发货', message: `确认发货订单 ${order.orderNo}？` })
    await shipOrder(order.orderNo, {})
    showToast('发货成功')
    fetchOrders()
  } catch {
    // 取消或失败
  }
}

onMounted(() => {
  fetchMerchantInfo()
  fetchStats()
  fetchProducts()
})

// 监听 tab 切换加载订单
import { watch } from 'vue'
watch(orderTab, () => {
  fetchOrders()
})
</script>

<style lang="scss" scoped>
.merchant-center {
  min-height: 100vh;
  background: #f5f5f5;
}

.merchant-header {
  display: flex;
  align-items: center;
  padding: 16px;
  background: #fff;

  .merchant-logo {
    width: 56px;
    height: 56px;
    border-radius: 8px;
    flex-shrink: 0;
  }

  .merchant-info {
    margin-left: 12px;

    .merchant-name {
      font-size: 16px;
      font-weight: bold;
    }

    .merchant-status {
      margin-top: 4px;
    }
  }
}

.stats-section {
  margin-top: 12px;
  background: #fff;
  padding: 16px;

  .stats-title {
    font-size: 15px;
    font-weight: bold;
    margin-bottom: 12px;
  }

  .stats-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 12px;

    .stat-item {
      text-align: center;

      .stat-value {
        font-size: 18px;
        font-weight: bold;
        color: #f44336;
      }

      .stat-label {
        font-size: 12px;
        color: #999;
        margin-top: 4px;
      }
    }
  }
}

.menu-section {
  margin-top: 12px;
}

.tab-content {
  margin-top: 12px;
  background: #fff;

  .tab-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 12px 16px;

    .tab-title {
      font-size: 15px;
      font-weight: bold;
    }
  }
}

.product-list {
  padding: 0 16px 16px;

  .product-item {
    display: flex;
    align-items: center;
    padding: 12px 0;
    border-bottom: 1px solid #f5f5f5;

    .product-img {
      width: 64px;
      height: 64px;
      border-radius: 4px;
      flex-shrink: 0;
    }

    .product-info {
      flex: 1;
      margin-left: 12px;

      .product-name {
        font-size: 14px;
        line-height: 1.4;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
        overflow: hidden;
      }

      .product-price {
        font-size: 14px;
        color: #f44336;
        font-weight: bold;
        margin-top: 4px;
      }

      .product-status {
        margin-top: 4px;
      }
    }

    .product-actions {
      display: flex;
      flex-direction: column;
      gap: 8px;
      flex-shrink: 0;
    }
  }
}

.order-list {
  padding: 12px;

  .order-item {
    background: #fff;
    border-radius: 8px;
    padding: 12px;
    margin-bottom: 12px;

    .order-header {
      display: flex;
      justify-content: space-between;
      font-size: 13px;
      color: #999;
      margin-bottom: 8px;
    }

    .order-product {
      display: flex;
      align-items: center;
      padding: 8px 0;

      .product-img {
        width: 56px;
        height: 56px;
        border-radius: 4px;
        flex-shrink: 0;
      }

      .product-detail {
        flex: 1;
        margin-left: 10px;

        .product-name {
          font-size: 13px;
          line-height: 1.4;
        }

        .product-spec {
          font-size: 12px;
          color: #999;
          margin-top: 4px;
        }
      }

      .product-right {
        text-align: right;
        flex-shrink: 0;

        .product-price {
          font-size: 14px;
          color: #333;
        }

        .product-qty {
          font-size: 12px;
          color: #999;
          margin-top: 4px;
        }
      }
    }

    .order-footer {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-top: 8px;
      padding-top: 8px;
      border-top: 1px solid #f5f5f5;

      .order-total {
        font-size: 14px;
        color: #f44336;
        font-weight: bold;
      }
    }
  }
}
</style>
