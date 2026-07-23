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

      <!-- 空状态 -->
      <van-empty v-if="!banners.length && !categories.length && !newProducts.length && !hotProducts.length && !recommendProducts.length" description="暂无数据" />
    </template>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import request from '@/utils/request'
import { useCartStore } from '@/stores/cart'
import { useUserStore } from '@/stores/user'

const cartStore = useCartStore()
const userStore = useUserStore()

const banners = ref<any[]>([])
const categories = ref<any[]>([])
const recommendProducts = ref<any[]>([])
const newProducts = ref<any[]>([])
const hotProducts = ref<any[]>([])
const loading = ref(true)
const error = ref(false)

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
  if (userStore.isLoggedIn) {
    cartStore.fetchCount()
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
</style>
