<template>
  <div class="shop-detail">
    <van-nav-bar title="店铺详情" left-arrow @click-left="$router.back()" />

    <!-- 店铺头部 -->
    <div class="shop-header">
      <div class="header-bg" :style="{ backgroundImage: `url(${shop.bannerUrl})` }" />
      <div class="header-content">
        <van-image :src="shop.logo" fit="cover" class="shop-logo" />
        <div class="shop-info">
          <div class="shop-name">{{ shop.name }}</div>
          <div class="shop-meta">
            <van-rate v-model="shop.rating" readonly size="12" color="#ffd21e" />
            <span>{{ shop.followerCount }} 粉丝</span>
            <span>月销 {{ shop.monthSales }}</span>
          </div>
        </div>
        <van-button
          size="small"
          :type="shop.isFollowed ? 'default' : 'primary'"
          class="follow-btn"
          @click="toggleFollow"
        >
          {{ shop.isFollowed ? '已关注' : '+ 关注' }}
        </van-button>
      </div>
      <div class="shop-desc" v-if="shop.description">{{ shop.description }}</div>
    </div>

    <!-- 店铺分类导航 -->
    <div class="category-nav">
      <div
        class="category-item"
        :class="{ active: activeCategory === 0 }"
        @click="switchCategory(0)"
      >
        全部
      </div>
      <div
        class="category-item"
        v-for="cat in categories"
        :key="cat.id"
        :class="{ active: activeCategory === cat.id }"
        @click="switchCategory(cat.id)"
      >
        {{ cat.name }}
      </div>
    </div>

    <!-- 商品列表 -->
    <div class="product-grid">
      <div
        class="product-card"
        v-for="product in products"
        :key="product.id"
        @click="$router.push(`/product/${product.id}`)"
      >
        <van-image :src="product.mainImages?.[0]" fit="cover" class="product-img" />
        <div class="product-info">
          <div class="product-name">{{ product.spuName }}</div>
          <div class="product-bottom">
            <span class="product-price">¥{{ product.priceMin }}</span>
            <span class="product-sales">已售 {{ product.totalSales }}</span>
          </div>
        </div>
      </div>
    </div>

    <van-empty v-if="!products.length && !loading" description="暂无商品" />
    <van-loading v-if="loading" class="loading" size="24">加载中...</van-loading>

    <!-- 底部操作栏 -->
    <van-action-bar>
      <van-action-bar-icon icon="chat-o" text="客服" />
      <van-action-bar-button type="warning" @click="toggleFollow">
        {{ shop.isFollowed ? '已关注店铺' : '关注店铺' }}
      </van-action-bar-button>
    </van-action-bar>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { showToast } from 'vant'
import { getShopDetail, getShopProducts, getShopCategories, followShop, unfollowShop } from '@/api/shop'

const route = useRoute()

const shop = ref<any>({})
const products = ref<any[]>([])
const categories = ref<any[]>([])
const activeCategory = ref(0)
const loading = ref(false)
const page = ref(1)

const fetchShop = async () => {
  try {
    const res: any = await getShopDetail(Number(route.params.id))
    shop.value = res.data
  } catch (error) {
    console.error(error)
  }
}

const fetchProducts = async () => {
  loading.value = true
  try {
    const params: any = {
      page: page.value,
      pageSize: 20
    }
    if (activeCategory.value) {
      params.categoryId = activeCategory.value
    }
    const res: any = await getShopProducts(Number(route.params.id), params)
    products.value = res.data?.list || []
  } finally {
    loading.value = false
  }
}

const fetchCategories = async () => {
  try {
    const res: any = await getShopCategories(Number(route.params.id))
    categories.value = res.data || []
  } catch {
    // 静默失败
  }
}

const switchCategory = (id: number) => {
  activeCategory.value = id
  page.value = 1
  fetchProducts()
}

const toggleFollow = async () => {
  try {
    if (shop.value.isFollowed) {
      await unfollowShop(Number(route.params.id))
      shop.value.isFollowed = false
      shop.value.followerCount--
      showToast('已取消关注')
    } else {
      await followShop(Number(route.params.id))
      shop.value.isFollowed = true
      shop.value.followerCount++
      showToast('已关注')
    }
  } catch {
    // 静默失败
  }
}

onMounted(() => {
  fetchShop()
  fetchProducts()
  fetchCategories()
})
</script>

<style lang="scss" scoped>
.shop-detail {
  padding-bottom: 60px;
}

.shop-header {
  background: #fff;
  position: relative;

  .header-bg {
    height: 120px;
    background-size: cover;
    background-position: center;
    background-color: #eee;
  }

  .header-content {
    display: flex;
    align-items: center;
    padding: 0 16px;
    margin-top: -24px;

    .shop-logo {
      width: 56px;
      height: 56px;
      border-radius: 8px;
      border: 2px solid #fff;
      flex-shrink: 0;
    }

    .shop-info {
      flex: 1;
      margin-left: 12px;

      .shop-name {
        font-size: 16px;
        font-weight: bold;
      }

      .shop-meta {
        display: flex;
        align-items: center;
        gap: 8px;
        margin-top: 4px;
        font-size: 12px;
        color: #999;
      }
    }

    .follow-btn {
      flex-shrink: 0;
    }
  }

  .shop-desc {
    padding: 12px 16px;
    font-size: 13px;
    color: #666;
    line-height: 1.5;
  }
}

.category-nav {
  display: flex;
  background: #fff;
  padding: 12px 16px;
  gap: 16px;
  margin-top: 12px;
  overflow-x: auto;

  .category-item {
    flex-shrink: 0;
    font-size: 14px;
    color: #666;
    padding: 4px 0;
    white-space: nowrap;

    &.active {
      color: #f44336;
      font-weight: bold;
      border-bottom: 2px solid #f44336;
    }
  }
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
  padding: 12px;
}

.product-card {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;

  .product-img {
    width: 100%;
    height: 160px;
  }

  .product-info {
    padding: 10px 12px 14px;

    .product-name {
      font-size: 13px;
      line-height: 1.4;
      display: -webkit-box;
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;
      overflow: hidden;
    }

    .product-bottom {
      display: flex;
      justify-content: space-between;
      align-items: baseline;
      margin-top: 8px;

      .product-price {
        font-size: 16px;
        color: #f44336;
        font-weight: bold;
      }

      .product-sales {
        font-size: 11px;
        color: #999;
      }
    }
  }
}

.loading {
  display: flex;
  justify-content: center;
  padding: 20px;
}
</style>
