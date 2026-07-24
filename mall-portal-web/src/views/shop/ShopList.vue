<template>
  <div class="shop-list-page">
    <van-nav-bar title="店铺列表" left-arrow @click-left="$router.back()" />

    <!-- 搜索栏 -->
    <van-search
      v-model="keyword"
      placeholder="搜索店铺"
      show-action
      @search="handleSearch"
    >
      <template #action>
        <span @click="handleSearch">搜索</span>
      </template>
    </van-search>

    <!-- 排序栏 -->
    <div class="sort-bar">
      <span :class="{ active: sortBy === 0 }" @click="changeSort(0)">综合</span>
      <span :class="{ active: sortBy === 1 }" @click="changeSort(1)">销量</span>
      <span :class="{ active: sortBy === 2 }" @click="changeSort(2)">好评</span>
    </div>

    <!-- 店铺列表 -->
    <div class="shop-list">
      <div
        class="shop-card"
        v-for="shop in shops"
        :key="shop.id"
        @click="$router.push(`/shop/${shop.id}`)"
      >
        <div class="shop-header">
          <van-image :src="shop.logo" fit="cover" class="shop-logo" />
          <div class="shop-info">
            <div class="shop-name">{{ shop.name }}</div>
            <div class="shop-meta">
              <van-rate v-model="shop.rating" readonly size="12" color="#ffd21e" />
              <span class="sales">月销 {{ shop.monthSales }}</span>
            </div>
          </div>
          <van-button
            size="small"
            plain
            type="primary"
            class="follow-btn"
            :class="{ followed: shop.isFollowed }"
            @click.stop="toggleFollow(shop)"
          >
            {{ shop.isFollowed ? '已关注' : '+ 关注' }}
          </van-button>
        </div>
        <div class="shop-tags" v-if="shop.tags?.length">
          <van-tag v-for="tag in shop.tags" :key="tag" size="medium" type="primary" plain>{{ tag }}</van-tag>
        </div>
        <div class="shop-products">
          <div
            class="product-mini"
            v-for="product in shop.hotProducts?.slice(0, 3)"
            :key="product.id"
            @click.stop="$router.push(`/product/${product.id}`)"
          >
            <van-image :src="product.mainImage" fit="cover" class="product-img" />
            <div class="product-price">¥{{ product.price }}</div>
          </div>
        </div>
      </div>
    </div>

    <van-empty v-if="!shops.length && !loading" description="暂无店铺" />
    <van-loading v-if="loading" class="loading" size="24">加载中...</van-loading>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { showToast } from 'vant'
import { getShopList, followShop, unfollowShop } from '@/api/shop'

const keyword = ref('')
const shops = ref<any[]>([])
const loading = ref(false)
const sortBy = ref(0)
const page = ref(1)

const fetchShops = async () => {
  loading.value = true
  try {
    const res: any = await getShopList({
      keyword: keyword.value,
      sort: sortBy.value,
      page: page.value,
      pageSize: 20
    })
    shops.value = res.data?.list || []
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  page.value = 1
  fetchShops()
}

const changeSort = (sort: number) => {
  sortBy.value = sort
  page.value = 1
  fetchShops()
}

const toggleFollow = async (shop: any) => {
  try {
    if (shop.isFollowed) {
      await unfollowShop(shop.id)
      shop.isFollowed = false
      showToast('已取消关注')
    } else {
      await followShop(shop.id)
      shop.isFollowed = true
      showToast('已关注')
    }
  } catch {
    // 静默失败
  }
}

onMounted(() => {
  fetchShops()
})
</script>

<style lang="scss" scoped>
.shop-list-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.sort-bar {
  display: flex;
  background: #fff;
  padding: 12px 16px;
  gap: 24px;

  span {
    font-size: 14px;
    color: #666;

    &.active {
      color: #f44336;
      font-weight: bold;
    }
  }
}

.shop-list {
  padding: 12px;
}

.shop-card {
  background: #fff;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 12px;

  .shop-header {
    display: flex;
    align-items: center;

    .shop-logo {
      width: 48px;
      height: 48px;
      border-radius: 8px;
      flex-shrink: 0;
    }

    .shop-info {
      flex: 1;
      margin-left: 12px;

      .shop-name {
        font-size: 15px;
        font-weight: bold;
      }

      .shop-meta {
        display: flex;
        align-items: center;
        gap: 8px;
        margin-top: 4px;

        .sales {
          font-size: 12px;
          color: #999;
        }
      }
    }

    .follow-btn {
      flex-shrink: 0;

      &.followed {
        color: #999;
        border-color: #ddd;
      }
    }
  }

  .shop-tags {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
    margin-top: 12px;
  }

  .shop-products {
    display: flex;
    gap: 8px;
    margin-top: 12px;

    .product-mini {
      flex: 1;

      .product-img {
        width: 100%;
        height: 80px;
        border-radius: 4px;
      }

      .product-price {
        font-size: 13px;
        color: #f44336;
        font-weight: bold;
        margin-top: 4px;
        text-align: center;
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
