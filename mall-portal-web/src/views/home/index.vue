<template>
  <div class="home-page">
    <van-nav-bar title="商城" fixed placeholder>
      <template #right>
        <van-icon name="search" size="20" @click="$router.push('/search')" />
      </template>
    </van-nav-bar>

    <!-- 加载骨架 -->
    <template v-if="loading">
      <div class="banner-skeleton" />
      <div class="category-skeleton">
        <div v-for="i in 10" :key="i" class="skeleton-circle" />
      </div>
      <div class="section-skeleton">
        <div class="skeleton-title" />
        <div class="skeleton-grid">
          <div v-for="i in 6" :key="i" class="skeleton-card" />
        </div>
      </div>
    </template>

    <!-- 错误状态 -->
    <van-empty v-else-if="error" description="加载失败">
      <van-button round type="primary" size="small" @click="fetchHomeData">重新加载</van-button>
    </van-empty>

    <!-- 正常内容 -->
    <template v-else>
      <!-- 轮播图 -->
      <van-swipe :autoplay="3000" indicator-color="white" class="banner" v-if="banners.length">
        <van-swipe-item v-for="item in banners" :key="item.id">
          <img :src="item.image" :alt="item.title" class="banner-img" />
        </van-swipe-item>
      </van-swipe>

      <!-- 分类导航 -->
      <div class="category-nav" v-if="categories.length">
        <div
          class="category-item"
          v-for="item in categories"
          :key="item.id"
          @click="$router.push(`/category?id=${item.id}`)"
        >
          <div class="category-icon">
            <van-icon :name="item.icon || 'grid-o'" size="28" />
          </div>
          <span>{{ item.name }}</span>
        </div>
      </div>

      <!-- 品牌专区 -->
      <div class="section brand-section" v-if="brands.length">
        <div class="section-header">
          <span class="title">品牌专区</span>
        </div>
        <div class="brand-list">
          <div
            class="brand-item"
            v-for="item in brands"
            :key="item.id"
            @click="$router.push(`/search?brandId=${item.id}`)"
          >
            <van-image :src="item.logo" fit="contain" class="brand-logo" />
            <span class="brand-name">{{ item.name }}</span>
          </div>
        </div>
      </div>

      <!-- 推荐商品 -->
      <div class="section" v-if="recommendProducts.length">
        <div class="section-header">
          <span class="title">推荐商品</span>
          <span class="more" @click="$router.push('/category')">更多 ></span>
        </div>
        <div class="product-grid">
          <div
            class="product-card"
            v-for="item in recommendProducts"
            :key="item.id"
            @click="$router.push(`/product/${item.id}`)"
          >
            <van-image :src="getMainImage(item)" fit="cover" class="product-img" />
            <div class="product-info">
              <div class="product-name">{{ item.spuName }}</div>
              <div class="product-price">¥{{ item.priceMin }}</div>
              <div class="product-sales">已售 {{ item.totalSales || 0 }}</div>
            </div>
          </div>
        </div>
      </div>

      <!-- 新品推荐 -->
      <div class="section" v-if="newProducts.length">
        <div class="section-header">
          <span class="title">新品推荐</span>
          <span class="more" @click="$router.push('/category')">更多 ></span>
        </div>
        <div class="product-grid">
          <div
            class="product-card"
            v-for="item in newProducts"
            :key="item.id"
            @click="$router.push(`/product/${item.id}`)"
          >
            <van-image :src="getMainImage(item)" fit="cover" class="product-img" />
            <div class="product-info">
              <div class="product-name">{{ item.spuName }}</div>
              <div class="product-price">¥{{ item.priceMin }}</div>
              <div class="product-sales">已售 {{ item.totalSales || 0 }}</div>
            </div>
          </div>
        </div>
      </div>

      <!-- 热销推荐 -->
      <div class="section" v-if="hotProducts.length">
        <div class="section-header">
          <span class="title">热销推荐</span>
        </div>
        <div class="product-grid">
          <div
            class="product-card"
            v-for="item in hotProducts"
            :key="item.id"
            @click="$router.push(`/product/${item.id}`)"
          >
            <van-image :src="getMainImage(item)" fit="cover" class="product-img" />
            <div class="product-info">
              <div class="product-name">{{ item.spuName }}</div>
              <div class="product-price">¥{{ item.priceMin }}</div>
              <div class="product-sales">已售 {{ item.totalSales || 0 }}</div>
            </div>
          </div>
        </div>
      </div>

      <!-- 秒杀专区 -->
      <div class="section" v-if="seckillProducts.length">
        <div class="section-header">
          <span class="title seckill-title">
            <van-icon name="fire-o" color="#f44336" /> 秒杀专区
          </span>
          <span class="countdown-box">
            <van-icon name="clock-o" size="14" />
            <span class="countdown">{{ countdownText }}</span>
          </span>
        </div>
        <div class="seckill-scroll">
          <div
            class="seckill-card"
            v-for="item in seckillProducts"
            :key="item.id"
            @click="$router.push(`/product/${item.productId}`)"
          >
            <van-image :src="getMainImage(item)" fit="cover" class="seckill-img" />
            <div class="seckill-info">
              <div class="seckill-name">{{ item.productName }}</div>
              <div class="seckill-prices">
                <span class="seckill-price">¥{{ item.seckillPrice }}</span>
                <span class="original-price">¥{{ item.originalPrice }}</span>
              </div>
              <div class="stock-info">
                <span class="stock-text">已抢 {{ item.seckillCount || 0 }}/{{ item.stockCount }}</span>
                <van-progress
                  :percentage="Math.min(100, ((item.seckillCount || 0) / (item.stockCount || 1)) * 100)"
                  :show-pivot="false"
                  color="#f44336"
                  track-color="#ffe0e0"
                  stroke-width="8"
                  class="stock-bar"
                />
              </div>
              <van-button type="danger" size="small" round class="seckill-btn" @click.stop="handleSeckill(item)">
                {{ (item.seckillCount || 0) >= item.stockCount ? '已抢光' : '立即抢购' }}
              </van-button>
            </div>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <van-empty v-if="!banners.length && !categories.length && !newProducts.length && !hotProducts.length && !recommendProducts.length" description="暂无数据" />

      <!-- 帮助中心 -->
      <div class="help-link" @click="$router.push('/article')">
        <van-icon name="question-o" /> 帮助中心
      </div>
    </template>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { showToast } from 'vant'
import request from '@/utils/request'
import { getSeckillList, seckillBuy } from '@/api/seckill'
import { getBrandList } from '@/api/product'
import { useCartStore } from '@/stores/cart'
import { useUserStore } from '@/stores/user'

const cartStore = useCartStore()
const userStore = useUserStore()

const banners = ref<any[]>([])
const categories = ref<any[]>([])
const brands = ref<any[]>([])
const recommendProducts = ref<any[]>([])
const newProducts = ref<any[]>([])
const hotProducts = ref<any[]>([])
const seckillProducts = ref<any[]>([])
const loading = ref(true)
const error = ref(false)

const countdownText = ref('00:00:00')
let countdownTimer: ReturnType<typeof setInterval> | null = null

const updateCountdown = () => {
  const now = new Date()
  const end = new Date()
  end.setHours(23, 59, 59, 999)
  const diff = end.getTime() - now.getTime()
  if (diff <= 0) {
    countdownText.value = '00:00:00'
    return
  }
  const h = String(Math.floor(diff / 3600000)).padStart(2, '0')
  const m = String(Math.floor((diff % 3600000) / 60000)).padStart(2, '0')
  const s = String(Math.floor((diff % 60000) / 1000)).padStart(2, '0')
  countdownText.value = `${h}:${m}:${s}`
}

const fetchSeckillList = async () => {
  try {
    const res: any = await getSeckillList()
    seckillProducts.value = res.data || []
  } catch {
    // 静默失败
  }
}

const fetchBrands = async () => {
  try {
    const res: any = await getBrandList()
    brands.value = (res.data || []).slice(0, 10)
  } catch {
    // 静默失败
  }
}

const handleSeckill = async (item: any) => {
  if ((item.seckillCount || 0) >= item.stockCount) {
    showToast('已抢光')
    return
  }
  if (!userStore.isLoggedIn) {
    showToast('请先登录')
    return
  }
  try {
    await seckillBuy(item.id)
    showToast('抢购成功')
    fetchSeckillList()
  } catch {
    // 错误已在 request 拦截器处理
  }
}

const getMainImage = (item: any) => {
  if (!item.mainImages) return ''
  try {
    const images = typeof item.mainImages === 'string'
      ? JSON.parse(item.mainImages)
      : item.mainImages
    return Array.isArray(images) ? images[0] : images
  } catch {
    return item.mainImages
  }
}

const fetchHomeData = async () => {
  loading.value = true
  error.value = false
  try {
    const res: any = await request.get('/home/data')
    const data = res.data || {}
    banners.value = data.banners || []
    categories.value = (data.categories || []).slice(0, 10)
    recommendProducts.value = data.recommendProducts || []
    newProducts.value = data.newProducts || []
    hotProducts.value = data.hotProducts || []
  } catch (err) {
    console.error(err)
    error.value = true
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchHomeData()
  fetchSeckillList()
  fetchBrands()
  updateCountdown()
  countdownTimer = setInterval(updateCountdown, 1000)
  if (userStore.isLoggedIn) {
    cartStore.fetchCount()
  }
})

onUnmounted(() => {
  if (countdownTimer) {
    clearInterval(countdownTimer)
  }
})
</script>

<style lang="scss" scoped>
.home-page {
  padding-bottom: 50px;
}

.banner {
  .banner-img {
    width: 100%;
    height: 180px;
    display: block;
  }
}

.category-nav {
  display: flex;
  flex-wrap: wrap;
  padding: 16px 16px 4px;
  background: #fff;

  .category-item {
    width: 20%;
    display: flex;
    flex-direction: column;
    align-items: center;
    margin-bottom: 12px;

    .category-icon {
      width: 44px;
      height: 44px;
      border-radius: 12px;
      background: linear-gradient(135deg, #f5f5f5, #eee);
      display: flex;
      align-items: center;
      justify-content: center;
    }

    span {
      font-size: 12px;
      color: #666;
      margin-top: 6px;
    }
  }
}

.brand-section {
  .brand-list {
    display: flex;
    gap: 16px;
    overflow-x: auto;
    padding-bottom: 8px;
    -webkit-overflow-scrolling: touch;

    &::-webkit-scrollbar {
      display: none;
    }

    .brand-item {
      min-width: 80px;
      display: flex;
      flex-direction: column;
      align-items: center;
      cursor: pointer;

      .brand-logo {
        width: 60px;
        height: 60px;
        border-radius: 8px;
        border: 1px solid #f0f0f0;
      }

      .brand-name {
        font-size: 12px;
        color: #666;
        margin-top: 6px;
        text-align: center;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
        max-width: 80px;
      }
    }
  }
}

.section {
  margin-top: 12px;
  background: #fff;
  padding: 16px;

  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 12px;

    .title {
      font-size: 16px;
      font-weight: bold;
      position: relative;
      padding-left: 10px;

      &::before {
        content: '';
        position: absolute;
        left: 0;
        top: 50%;
        transform: translateY(-50%);
        width: 3px;
        height: 16px;
        background: #f44336;
        border-radius: 2px;
      }
    }

    .more {
      font-size: 12px;
      color: #999;
    }
  }
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;

  .product-card {
    background: #fafafa;
    border-radius: 8px;
    overflow: hidden;

    .product-img {
      width: 100%;
      height: 120px;
    }

    .product-info {
      padding: 8px 6px 10px;

      .product-name {
        font-size: 13px;
        color: #333;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }

      .product-price {
        font-size: 15px;
        color: #f44336;
        font-weight: bold;
        margin-top: 4px;
      }

      .product-sales {
        font-size: 11px;
        color: #999;
        margin-top: 2px;
      }
    }
  }
}

// skeleton
.banner-skeleton {
  height: 180px;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
}

.category-skeleton {
  display: flex;
  flex-wrap: wrap;
  padding: 16px;
  background: #fff;

  .skeleton-circle {
    width: 20%;
    height: 60px;
    display: flex;
    justify-content: center;
    margin-bottom: 8px;

    &::after {
      content: '';
      width: 44px;
      height: 44px;
      border-radius: 12px;
      background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
      background-size: 200% 100%;
      animation: shimmer 1.5s infinite;
    }
  }
}

.section-skeleton {
  margin-top: 12px;
  background: #fff;
  padding: 16px;

  .skeleton-title {
    height: 20px;
    width: 100px;
    border-radius: 4px;
    margin-bottom: 12px;
    background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
    background-size: 200% 100%;
    animation: shimmer 1.5s infinite;
  }

  .skeleton-grid {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 12px;

    .skeleton-card {
      height: 180px;
      border-radius: 8px;
      background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
      background-size: 200% 100%;
      animation: shimmer 1.5s infinite;
    }
  }
}

@keyframes shimmer {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}

.seckill-title {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #f44336;
}

.countdown-box {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #999;

  .countdown {
    font-weight: bold;
    color: #f44336;
  }
}

.seckill-scroll {
  display: flex;
  gap: 12px;
  overflow-x: auto;
  padding-bottom: 8px;
  -webkit-overflow-scrolling: touch;

  &::-webkit-scrollbar {
    display: none;
  }

  .seckill-card {
    min-width: 260px;
    background: #fafafa;
    border-radius: 8px;
    overflow: hidden;
    flex-shrink: 0;
    display: flex;

    .seckill-img {
      width: 100px;
      height: 120px;
      flex-shrink: 0;
    }

    .seckill-info {
      flex: 1;
      padding: 8px 10px;
      display: flex;
      flex-direction: column;
      justify-content: space-between;

      .seckill-name {
        font-size: 13px;
        color: #333;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }

      .seckill-prices {
        display: flex;
        align-items: baseline;
        gap: 6px;
        margin-top: 4px;

        .seckill-price {
          font-size: 16px;
          color: #f44336;
          font-weight: bold;
        }

        .original-price {
          font-size: 12px;
          color: #999;
          text-decoration: line-through;
        }
      }

      .stock-info {
        margin-top: 6px;

        .stock-text {
          font-size: 11px;
          color: #999;
          margin-bottom: 4px;
          display: block;
        }

        .stock-bar {
          margin-top: 2px;
        }
      }

      .seckill-btn {
        margin-top: 6px;
        height: 24px;
        font-size: 12px;
      }
    }
  }
}

.help-link {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 16px;
  margin: 12px 16px;
  background: #fff;
  border-radius: 8px;
  font-size: 14px;
  color: #666;
  cursor: pointer;

  &:active {
    background: #f5f5f5;
  }
}
</style>
