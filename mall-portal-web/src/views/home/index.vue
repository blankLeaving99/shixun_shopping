<template>
  <div class="home-page">
    <!-- 搜索栏 -->
    <van-nav-bar title="商城" fixed placeholder>
      <template #right>
        <van-icon name="search" size="20" @click="$router.push('/search')" />
      </template>
    </van-nav-bar>

    <!-- 轮播图 -->
    <van-swipe :autoplay="3000" indicator-color="white" class="banner">
      <van-swipe-item v-for="item in banners" :key="item.id">
        <img :src="item.image" :alt="item.title" class="banner-img" />
      </van-swipe-item>
    </van-swipe>

    <!-- 分类导航 -->
    <div class="category-nav">
      <div class="category-item" v-for="item in categories" :key="item.id" @click="$router.push(`/category?id=${item.id}`)">
        <van-icon :name="item.icon || 'grid-o'" size="28" />
        <span>{{ item.name }}</span>
      </div>
    </div>

    <!-- 新品推荐 -->
    <div class="section">
      <div class="section-header">
        <span class="title">新品推荐</span>
        <span class="more" @click="$router.push('/category')">更多 ></span>
      </div>
      <div class="product-grid">
        <div class="product-card" v-for="item in newProducts" :key="item.id" @click="$router.push(`/product/${item.id}`)">
          <van-image :src="item.mainImages?.[0]" fit="cover" class="product-img" />
          <div class="product-info">
            <div class="product-name">{{ item.spuName }}</div>
            <div class="product-price">¥{{ item.priceMin }}</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 热销推荐 -->
    <div class="section">
      <div class="section-header">
        <span class="title">热销推荐</span>
      </div>
      <div class="product-grid">
        <div class="product-card" v-for="item in hotProducts" :key="item.id" @click="$router.push(`/product/${item.id}`)">
          <van-image :src="item.mainImages?.[0]" fit="cover" class="product-img" />
          <div class="product-info">
            <div class="product-name">{{ item.spuName }}</div>
            <div class="product-price">¥{{ item.priceMin }}</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getCategoryTree, getProductList } from '@/api/product'

const banners = ref([
  { id: 1, image: '/banner/1.jpg', title: '活动1' },
  { id: 2, image: '/banner/2.jpg', title: '活动2' }
])

const categories = ref<any[]>([])
const newProducts = ref<any[]>([])
const hotProducts = ref<any[]>([])

const fetchCategories = async () => {
  try {
    const res: any = await getCategoryTree()
    categories.value = (res.data || []).slice(0, 10)
  } catch (error) {
    console.error(error)
  }
}

const fetchProducts = async () => {
  try {
    const res: any = await getProductList({ is_new: 1, page: 1, pageSize: 6 })
    newProducts.value = res.data?.list || []
  } catch (error) {
    console.error(error)
  }
}

onMounted(() => {
  fetchCategories()
  fetchProducts()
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
    object-fit: cover;
  }
}

.category-nav {
  display: flex;
  flex-wrap: wrap;
  padding: 16px;
  background: #fff;

  .category-item {
    width: 20%;
    display: flex;
    flex-direction: column;
    align-items: center;
    margin-bottom: 12px;

    span {
      font-size: 12px;
      color: #666;
      margin-top: 4px;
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
    .product-img {
      width: 100%;
      height: 120px;
      border-radius: 8px;
    }

    .product-info {
      .product-name {
        font-size: 13px;
        color: #333;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }

      .product-price {
        font-size: 14px;
        color: #f44336;
        font-weight: bold;
      }
    }
  }
}
</style>
