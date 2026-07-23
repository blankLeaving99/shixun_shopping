<template>
  <div class="category-page">
    <van-nav-bar title="分类" />

    <div class="category-container">
      <div class="left-menu">
        <div
          v-for="item in categories"
          :key="item.id"
          class="menu-item"
          :class="{ active: activeCategory === item.id }"
          @click="selectCategory(item.id)"
        >
          {{ item.name }}
        </div>
      </div>

      <div class="right-content">
        <div class="sub-categories">
          <div
            v-for="item in subCategories"
            :key="item.id"
            class="sub-item"
            @click="$router.push(`/category?id=${item.id}`)"
          >
            <van-image :src="item.icon || 'https://via.placeholder.com/100'" fit="cover" class="sub-icon" />
            <span>{{ item.name }}</span>
          </div>
        </div>

        <div class="product-list" v-if="products.length">
          <div class="product-card" v-for="item in products" :key="item.id" @click="$router.push(`/product/${item.id}`)">
            <van-image :src="item.mainImages?.[0]" fit="cover" class="product-img" />
            <div class="product-info">
              <div class="name">{{ item.spuName }}</div>
              <div class="price">¥{{ item.priceMin }}</div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { getCategoryTree, getProductList } from '@/api/product'

const route = useRoute()
const categories = ref<any[]>([])
const subCategories = ref<any[]>([])
const products = ref<any[]>([])
const activeCategory = ref(0)

const fetchCategories = async () => {
  try {
    const res: any = await getCategoryTree()
    categories.value = res.data || []
    if (categories.value.length) {
      activeCategory.value = categories.value[0].id
      subCategories.value = categories.value[0].children || []
    }
  } catch (error) {
    console.error(error)
  }
}

const selectCategory = (id: number) => {
  activeCategory.value = id
  const cat = categories.value.find(c => c.id === id)
  subCategories.value = cat?.children || []
}

const fetchProducts = async () => {
  try {
    const params: any = { page: 1, pageSize: 20 }
    if (route.query.id) {
      params.categoryId = route.query.id
    }
    const res: any = await getProductList(params)
    products.value = res.data?.list || []
  } catch (error) {
    console.error(error)
  }
}

// 监听路由变化，重新获取商品
watch(() => route.query.id, () => {
  fetchProducts()
})

onMounted(() => {
  fetchCategories()
  fetchProducts()
})
</script>

<style lang="scss" scoped>
.category-page {
  height: 100vh;
  display: flex;
  flex-direction: column;
}

.category-container {
  flex: 1;
  display: flex;
  overflow: hidden;
}

.left-menu {
  width: 88px;
  background: #f5f5f5;
  overflow-y: auto;

  .menu-item {
    padding: 16px 8px;
    text-align: center;
    font-size: 13px;
    color: #666;

    &.active {
      background: #fff;
      color: #f44336;
      font-weight: bold;
    }
  }
}

.right-content {
  flex: 1;
  overflow-y: auto;
  background: #fff;
}

.sub-categories {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  padding: 16px;

  .sub-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    margin-bottom: 16px;

    .sub-icon {
      width: 48px;
      height: 48px;
      margin-bottom: 4px;
    }

    span {
      font-size: 12px;
      color: #666;
    }
  }
}

.product-list {
  padding: 0 16px;

  .product-card {
    display: flex;
    padding: 12px 0;
    border-bottom: 1px solid #f5f5f5;

    .product-img {
      width: 80px;
      height: 80px;
    }

    .product-info {
      flex: 1;
      margin-left: 12px;

      .name {
        font-size: 14px;
        line-height: 1.4;
      }

      .price {
        font-size: 16px;
        color: #f44336;
        font-weight: bold;
        margin-top: 8px;
      }
    }
  }
}
</style>
