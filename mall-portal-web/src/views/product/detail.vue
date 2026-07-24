<template>
  <div class="product-detail">
    <van-nav-bar title="商品详情" left-arrow @click-left="$router.back()" />

    <!-- 商品图片轮播 -->
    <van-swipe :autoplay="3000" indicator-color="white">
      <van-swipe-item v-for="(img, index) in product.mainImages" :key="index">
        <img :src="img" class="product-img" />
      </van-swipe-item>
    </van-swipe>

    <!-- 商品视频 -->
    <div class="video-section" v-if="product.videoUrl && !videoPlaying">
      <div class="video-cover" @click="playVideo">
        <van-image :src="product.mainImages?.[0]" fit="cover" class="cover-img" />
        <div class="play-btn">
          <van-icon name="play-circle-o" size="48" color="#fff" />
        </div>
      </div>
    </div>
    <div class="video-player" v-if="product.videoUrl && videoPlaying">
      <video
        :src="product.videoUrl"
        controls
        autoplay
        class="product-video"
      />
    </div>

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

    <!-- 配送与服务 -->
    <div class="delivery-section">
      <van-cell title="配送" value="全国包邮" is-link />
      <van-cell title="服务" value="7天无理由退换 · 正品保障 · 运费险" />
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

    <!-- 数量选择 -->
    <div class="quantity-section">
      <span class="label">数量</span>
      <van-stepper v-model="quantity" :min="1" :max="99" />
    </div>

    <!-- 降价提醒 -->
    <div class="alert-section" v-if="product.originalPrice && product.originalPrice > (currentSku?.price || product.priceMin)">
      <van-cell title="降价提醒" :value="`原价 ¥${product.originalPrice}`" is-link @click="handlePriceAlert">
        <template #icon>
          <van-icon name="bell" color="#ff976a" size="20" />
        </template>
      </van-cell>
    </div>

    <!-- 规格参数 -->
    <div class="params-section" v-if="parsedParams && Object.keys(parsedParams).length">
      <div class="section-title">规格参数</div>
      <van-cell-group>
        <van-cell v-for="(value, key) in parsedParams" :key="key" :title="key" :value="value" />
      </van-cell-group>
    </div>

    <!-- 商品详情 -->
    <div class="detail-section">
      <div class="section-title">商品详情</div>
      <div class="detail-content" v-html="product.detailHtml"></div>
    </div>

    <!-- 商品评价 -->
    <div class="reviews-section" v-if="reviews.length">
      <div class="section-title">商品评价 ({{ reviewTotal }})</div>
      <div class="review-item" v-for="review in reviews" :key="review.id">
        <div class="review-header">
          <span class="reviewer">{{ review.isAnonymous ? '匿名用户' : review.nickname }}</span>
          <van-rate v-model="review.rating" readonly size="14" color="#ffd21e" />
        </div>
        <div class="review-content">{{ review.content }}</div>
        <div class="review-time">{{ review.createTime }}</div>
      </div>
    </div>

    <!-- 相关推荐 -->
    <div class="recommend-section" v-if="recommendProducts.length">
      <div class="section-title">相关推荐</div>
      <div class="recommend-grid">
        <div
          class="recommend-card"
          v-for="item in recommendProducts"
          :key="item.id"
          @click="$router.push(`/product/${item.id}`)"
        >
          <van-image :src="item.mainImages?.[0]" fit="cover" class="recommend-img" />
          <div class="recommend-info">
            <div class="recommend-name">{{ item.spuName }}</div>
            <div class="recommend-price">¥{{ item.priceMin }}</div>
          </div>
        </div>
      </div>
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
import { getProductDetail, getProductReviews, getProductRecommend, setPriceAlert } from '@/api/product'
import { useCartStore } from '@/stores/cart'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const cartStore = useCartStore()
const userStore = useUserStore()

const product = ref<any>({})
const currentSku = ref<any>(null)
const selectedSpecs = ref<Record<string, string>>({})
const quantity = ref(1)
const reviews = ref<any[]>([])
const reviewTotal = ref(0)
const recommendProducts = ref<any[]>([])
const videoPlaying = ref(false)

const parsedParams = computed(() => {
  if (!product.value?.params) return {}
  try {
    return typeof product.value.params === 'string'
      ? JSON.parse(product.value.params)
      : product.value.params
  } catch { return {} }
})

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

const loadReviews = async () => {
  const reviewRes: any = await getProductReviews(Number(route.params.id))
  reviews.value = reviewRes.data?.list || []
  reviewTotal.value = reviewRes.data?.total || 0
}

const fetchRecommend = async () => {
  try {
    const res: any = await getProductRecommend(Number(route.params.id))
    recommendProducts.value = (res.data || []).slice(0, 6)
  } catch {
    // 静默失败
  }
}

const playVideo = () => {
  videoPlaying.value = true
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
  await cartStore.addCart(currentSku.value.id, quantity.value)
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
  router.push(`/order/confirm?skuId=${currentSku.value.id}&quantity=${quantity.value}`)
}

const handlePriceAlert = async () => {
  if (!userStore.isLoggedIn) {
    showToast('请先登录')
    router.push('/login')
    return
  }
  try {
    await setPriceAlert(product.value.id)
    showToast('已设置降价提醒')
  } catch {
    // 静默失败
  }
}

onMounted(() => {
  fetchProduct()
  loadReviews()
  fetchRecommend()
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

.video-section {
  background: #000;

  .video-cover {
    position: relative;
    cursor: pointer;

    .cover-img {
      width: 100%;
      height: 300px;
      opacity: 0.7;
    }

    .play-btn {
      position: absolute;
      top: 50%;
      left: 50%;
      transform: translate(-50%, -50%);
    }
  }
}

.video-player {
  background: #000;

  .product-video {
    width: 100%;
    max-height: 300px;
  }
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

.delivery-section {
  margin-top: 12px;
  background: #fff;

  .van-cell {
    padding: 12px 16px;

    &:first-child {
      border-bottom: 1px solid #f5f5f5;
    }

    .van-cell__value {
      font-size: 13px;
      color: #666;
    }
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

.quantity-section {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 12px;
  padding: 16px;
  background: #fff;

  .label {
    color: #999;
    font-size: 14px;
  }
}

.alert-section {
  margin-top: 12px;
  background: #fff;

  .van-cell {
    padding: 12px 16px;
    align-items: center;

    .van-cell__left-icon {
      margin-right: 8px;
    }
  }
}

.params-section {
  margin-top: 12px;
  padding: 16px;
  background: #fff;

  .section-title {
    font-size: 16px;
    font-weight: bold;
    margin-bottom: 12px;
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

.reviews-section {
  margin-top: 12px;
  padding: 16px;
  background: #fff;

  .section-title {
    font-size: 16px;
    font-weight: bold;
    margin-bottom: 12px;
  }

  .review-item {
    padding: 12px 0;
    border-bottom: 1px solid #f5f5f5;

    &:last-child {
      border-bottom: none;
    }

    .review-header {
      display: flex;
      align-items: center;
      gap: 8px;
      margin-bottom: 8px;

      .reviewer {
        font-size: 14px;
        color: #333;
      }
    }

    .review-content {
      font-size: 14px;
      color: #666;
      line-height: 1.5;
    }

    .review-time {
      font-size: 12px;
      color: #999;
      margin-top: 8px;
    }
  }
}

.recommend-section {
  margin-top: 12px;
  padding: 16px;
  background: #fff;

  .section-title {
    font-size: 16px;
    font-weight: bold;
    margin-bottom: 12px;
  }

  .recommend-grid {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 10px;

    .recommend-card {
      background: #fafafa;
      border-radius: 8px;
      overflow: hidden;

      .recommend-img {
        width: 100%;
        height: 100px;
      }

      .recommend-info {
        padding: 6px 8px 10px;

        .recommend-name {
          font-size: 12px;
          color: #333;
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }

        .recommend-price {
          font-size: 14px;
          color: #f44336;
          font-weight: bold;
          margin-top: 4px;
        }
      }
    }
  }
}
</style>
