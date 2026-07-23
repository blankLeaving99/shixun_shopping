<template>
  <div class="product-detail">
    <van-nav-bar title="商品详情" left-arrow @click-left="$router.back()" />

    <!-- 商品图片轮播 -->
    <van-swipe :autoplay="3000" indicator-color="white">
      <van-swipe-item v-for="(img, index) in product.mainImages" :key="index">
        <img :src="img" class="product-img" />
      </van-swipe-item>
    </van-swipe>

    <!-- 商品信息 -->
    <div class="product-info">
      <div class="price-row">
        <span class="price">¥{{ currentSku?.price || product.priceMin }}</span>
        <span class="original-price" v-if="currentSku?.originalPrice">¥{{ currentSku.originalPrice }}</span>
        <span class="sales">已售 {{ product.totalSales }}</span>
      </div>
      <div class="name">{{ product.spuName }}</div>
      <div class="sub-title">{{ product.subTitle }}</div>
    </div>

    <!-- 规格选择 -->
    <div class="spec-section" v-if="product.specKeys?.length">
      <div class="spec-row" v-for="key in product.specKeys" :key="key">
        <span class="spec-label">{{ key }}</span>
        <div class="spec-options">
          <span
            v-for="value in getSpecValues(key)"
            :key="value"
            class="spec-option"
            :class="{ active: selectedSpecs[key] === value }"
            @click="selectSpec(key, value)"
          >
            {{ value }}
          </span>
        </div>
      </div>
    </div>

    <!-- 商品详情 -->
    <div class="detail-section">
      <div class="section-title">商品详情</div>
      <div class="detail-content" v-html="product.detailHtml"></div>
    </div>

    <!-- 底部操作栏 -->
    <van-action-bar>
      <van-action-bar-icon icon="cart-o" :badge="cartStore.count || ''" @click="$router.push('/cart')" />
      <van-action-bar-button type="warning" @click="handleAddCart">加入购物车</van-action-bar-button>
      <van-action-bar-button type="danger" @click="handleBuyNow">立即购买</van-action-bar-button>
    </van-action-bar>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast } from 'vant'
import { getProductDetail } from '@/api/product'
import { useCartStore } from '@/stores/cart'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const cartStore = useCartStore()
const userStore = useUserStore()

const product = ref<any>({})
const currentSku = ref<any>(null)
const selectedSpecs = ref<Record<string, string>>({})

const fetchProduct = async () => {
  try {
    const res: any = await getProductDetail(Number(route.params.id))
    product.value = res.data
    if (res.data.skus?.length) {
      currentSku.value = res.data.skus[0]
    }
  } catch (error) {
    console.error(error)
  }
}

const getSpecValues = (key: string) => {
  const values = new Set<string>()
  product.value.skus?.forEach((sku: any) => {
    const specs = JSON.parse(sku.specs || '{}')
    if (specs[key]) {
      values.add(specs[key])
    }
  })
  return Array.from(values)
}

const selectSpec = (key: string, value: string) => {
  selectedSpecs.value[key] = value
  // 查找匹配的SKU
  const matchedSku = product.value.skus?.find((sku: any) => {
    const specs = JSON.parse(sku.specs || '{}')
    return Object.keys(selectedSpecs.value).every(k => specs[k] === selectedSpecs.value[k])
  })
  currentSku.value = matchedSku || null
}

const handleAddCart = async () => {
  if (!userStore.isLoggedIn) {
    showToast('请先登录')
    router.push('/login')
    return
  }
  if (!currentSku.value) {
    showToast('请选择规格')
    return
  }
  await cartStore.addCart(currentSku.value.id, 1)
  showToast('已加入购物车')
}

const handleBuyNow = async () => {
  if (!userStore.isLoggedIn) {
    showToast('请先登录')
    router.push('/login')
    return
  }
  if (!currentSku.value) {
    showToast('请选择规格')
    return
  }
  router.push(`/order/confirm?skuId=${currentSku.value.id}`)
}

onMounted(() => {
  fetchProduct()
  cartStore.fetchCount()
})
</script>

<style lang="scss" scoped>
.product-detail {
  padding-bottom: 60px;
}

.product-img {
  width: 100%;
  height: 300px;
  object-fit: cover;
}

.product-info {
  padding: 16px;
  background: #fff;

  .price-row {
    display: flex;
    align-items: baseline;
    gap: 8px;

    .price {
      font-size: 24px;
      color: #f44336;
      font-weight: bold;
    }

    .original-price {
      font-size: 14px;
      color: #999;
      text-decoration: line-through;
    }

    .sales {
      font-size: 12px;
      color: #999;
      margin-left: auto;
    }
  }

  .name {
    font-size: 16px;
    margin-top: 8px;
    line-height: 1.4;
  }

  .sub-title {
    font-size: 13px;
    color: #999;
    margin-top: 4px;
  }
}

.spec-section {
  margin-top: 12px;
  padding: 16px;
  background: #fff;

  .spec-row {
    display: flex;
    margin-bottom: 12px;

    &:last-child {
      margin-bottom: 0;
    }

    .spec-label {
      width: 60px;
      color: #999;
      font-size: 14px;
    }

    .spec-options {
      flex: 1;
      display: flex;
      flex-wrap: wrap;
      gap: 8px;

      .spec-option {
        padding: 4px 12px;
        border: 1px solid #ddd;
        border-radius: 4px;
        font-size: 13px;

        &.active {
          border-color: #f44336;
          color: #f44336;
        }
      }
    }
  }
}

.detail-section {
  margin-top: 12px;
  padding: 16px;
  background: #fff;

  .section-title {
    font-size: 16px;
    font-weight: bold;
    margin-bottom: 12px;
  }

  .detail-content {
    font-size: 14px;
    line-height: 1.6;

    img {
      max-width: 100%;
    }
  }
}
</style>
