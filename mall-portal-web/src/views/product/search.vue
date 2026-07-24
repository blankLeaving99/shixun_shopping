<template>
  <div class="search-page">
    <van-nav-bar title="搜索" left-arrow @click-left="$router.back()">
      <template #right>
        <span @click="handleSearch">搜索</span>
      </template>
    </van-nav-bar>

    <!-- 搜索框 -->
    <div class="search-bar">
      <van-search
        v-model="keyword"
        placeholder="请输入搜索关键词"
        show-action
        @search="handleSearch"
        @focus="showSuggestions = true"
      >
        <template #action>
          <span @click="handleSearch">搜索</span>
        </template>
      </van-search>
    </div>

    <!-- 搜索建议 -->
    <div class="suggestions" v-if="showSuggestions && keyword && suggestions.length">
      <div class="suggestion-item" v-for="item in suggestions" :key="item" @click="selectSuggestion(item)">
        {{ item }}
      </div>
    </div>

    <!-- 搜索历史 -->
    <div class="search-history" v-if="!keyword">
      <div class="section-header">
        <span>搜索历史</span>
        <van-icon name="delete" @click="clearHistory" />
      </div>
      <div class="history-tags">
        <van-tag v-for="item in searchHistory" :key="item" @click="selectSuggestion(item)">
          {{ item }}
        </van-tag>
      </div>
    </div>

    <!-- 热门搜索 -->
    <div class="hot-search" v-if="!keyword">
      <div class="section-header">
        <span>热门搜索</span>
      </div>
      <div class="history-tags">
        <van-tag v-for="item in hotSearch" :key="item" type="primary" @click="selectSuggestion(item)">
          {{ item }}
        </van-tag>
      </div>
    </div>

    <!-- 搜索结果 -->
    <div class="search-result" v-if="showResults">
      <!-- 筛选栏 -->
      <div class="filter-bar">
        <span :class="{ active: sortBy === 0 }" @click="changeSort(0)">综合</span>
        <span :class="{ active: sortBy === 1 }" @click="changeSort(1)">销量</span>
        <span :class="{ active: sortBy === 2 }" @click="changeSort(2)">价格↑</span>
        <span :class="{ active: sortBy === 3 }" @click="changeSort(3)">价格↓</span>
        <span class="filter-icon" @click="showFilter = true">
          <van-icon name="filter-o" /> 筛选
        </span>
      </div>

      <!-- 筛选面板 -->
      <van-popup v-model:show="showFilter" position="right" :style="{ width: '75%', height: '100%' }">
        <div class="filter-panel">
          <div class="filter-section">
            <div class="filter-title">价格区间</div>
            <div class="price-inputs">
              <van-field v-model="priceMin" type="digit" placeholder="最低价" />
              <span class="price-sep">-</span>
              <van-field v-model="priceMax" type="digit" placeholder="最高价" />
            </div>
            <van-slider v-model="priceRange" range :min="0" :max="10000" :step="10" @change="onPriceSliderChange" />
          </div>
          <div class="filter-section" v-if="brandList.length">
            <div class="filter-title">品牌</div>
            <div class="brand-options">
              <van-checkbox-group v-model="selectedBrands">
                <van-cell-group inset>
                  <van-cell v-for="brand in brandList" :key="brand.id" :title="brand.name" clickable @click="toggleBrand(brand.id)">
                    <template #right-icon>
                      <van-checkbox :name="brand.id" shape="square" />
                    </template>
                  </van-cell>
                </van-cell-group>
              </van-checkbox-group>
            </div>
          </div>
          <div class="filter-actions">
            <van-button plain @click="resetFilter">重置</van-button>
            <van-button type="primary" @click="applyFilter">确定</van-button>
          </div>
        </div>
      </van-popup>

      <!-- 商品列表 -->
      <div class="product-list">
        <div class="product-card" v-for="item in products" :key="item.id" @click="$router.push(`/product/${item.id}`)">
          <van-image :src="item.mainImages?.[0]" fit="cover" class="product-img" />
          <div class="product-info">
            <div class="name">{{ item.spuName }}</div>
            <div class="price">¥{{ item.priceMin }}</div>
            <div class="sales">已售 {{ item.totalSales }}</div>
          </div>
        </div>
      </div>

      <van-empty v-if="!products.length && !loading" description="暂无搜索结果" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { searchProduct, getHotSearch, searchSuggest, getBrandList } from '@/api/product'

const route = useRoute()
const keyword = ref('')
const showSuggestions = ref(false)
const showResults = ref(false)
const loading = ref(false)
const suggestions = ref<string[]>([])
const hotSearch = ref<string[]>([])
const searchHistory = ref<string[]>(JSON.parse(localStorage.getItem('searchHistory') || '[]'))
const products = ref<any[]>([])
const sortBy = ref(0)
const showFilter = ref(false)
const priceMin = ref('')
const priceMax = ref('')
const priceRange = ref<[number, number]>([0, 10000])
const brandList = ref<any[]>([])
const selectedBrands = ref<number[]>([])

const onPriceSliderChange = (val: [number, number]) => {
  priceMin.value = String(val[0])
  priceMax.value = String(val[1])
}

const toggleBrand = (id: number) => {
  const idx = selectedBrands.value.indexOf(id)
  if (idx > -1) {
    selectedBrands.value.splice(idx, 1)
  } else {
    selectedBrands.value.push(id)
  }
}

const resetFilter = () => {
  priceMin.value = ''
  priceMax.value = ''
  priceRange.value = [0, 10000]
  selectedBrands.value = []
}

const applyFilter = () => {
  showFilter.value = false
  handleSearch()
}

const buildSearchParams = () => {
  const params: any = {
    keyword: keyword.value,
    sort: sortBy.value,
    page: 1,
    pageSize: 50
  }
  if (priceMin.value) params.priceMin = Number(priceMin.value)
  if (priceMax.value) params.priceMax = Number(priceMax.value)
  if (selectedBrands.value.length) params.brandIds = selectedBrands.value.join(',')
  return params
}

const handleSearch = async () => {
  if (!keyword.value.trim()) return

  showSuggestions.value = false
  showResults.value = true
  loading.value = true

  const history = searchHistory.value.filter(item => item !== keyword.value)
  history.unshift(keyword.value)
  searchHistory.value = history.slice(0, 20)
  localStorage.setItem('searchHistory', JSON.stringify(searchHistory.value))

  try {
    const res: any = await searchProduct(buildSearchParams())
    products.value = res.data?.list || []
  } finally {
    loading.value = false
  }
}

const selectSuggestion = (item: string) => {
  keyword.value = item
  handleSearch()
}

const changeSort = (sort: number) => {
  sortBy.value = sort
  handleSearch()
}

const clearHistory = () => {
  searchHistory.value = []
  localStorage.removeItem('searchHistory')
}

const fetchHotSearch = async () => {
  try {
    const res: any = await getHotSearch()
    hotSearch.value = res.data || []
  } catch (error) {
    console.error(error)
  }
}

const fetchBrandList = async () => {
  try {
    const res: any = await getBrandList()
    brandList.value = res.data || []
  } catch {
    // 静默失败
  }
}

let suggestTimer: ReturnType<typeof setTimeout> | null = null
const onInput = async () => {
  if (!keyword.value) {
    suggestions.value = []
    return
  }
  try {
    const res: any = await searchSuggest(keyword.value)
    suggestions.value = res.data || []
  } catch (error) {
    console.error(error)
  }
}

watch(keyword, (val) => {
  if (suggestTimer) clearTimeout(suggestTimer)
  suggestTimer = setTimeout(() => {
    onInput()
  }, 300)
})

onMounted(() => {
  fetchHotSearch()
  fetchBrandList()
  if (route.query.brandId) {
    selectedBrands.value = [Number(route.query.brandId)]
  }
})
</script>

<style lang="scss" scoped>
.search-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.suggestions {
  background: #fff;
  .suggestion-item {
    padding: 12px 16px;
    border-bottom: 1px solid #f5f5f5;
    font-size: 14px;
  }
}

.search-history, .hot-search {
  background: #fff;
  padding: 16px;
  margin-top: 12px;

  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 12px;
    font-weight: bold;
  }

  .history-tags {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
  }
}

.filter-bar {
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

  .filter-icon {
    margin-left: auto;
    display: flex;
    align-items: center;
    gap: 4px;
  }
}

.filter-panel {
  padding: 20px 16px;
  height: 100%;
  display: flex;
  flex-direction: column;

  .filter-section {
    margin-bottom: 24px;

    .filter-title {
      font-size: 15px;
      font-weight: bold;
      margin-bottom: 12px;
    }

    .price-inputs {
      display: flex;
      align-items: center;
      gap: 8px;
      margin-bottom: 12px;

      .van-field {
        flex: 1;
      }

      .price-sep {
        color: #999;
      }
    }
  }

  .filter-actions {
    margin-top: auto;
    display: flex;
    gap: 12px;

    .van-button {
      flex: 1;
    }
  }
}

.product-list {
  padding: 12px;

  .product-card {
    display: flex;
    background: #fff;
    border-radius: 8px;
    padding: 12px;
    margin-bottom: 12px;

    .product-img {
      width: 100px;
      height: 100px;
    }

    .product-info {
      flex: 1;
      margin-left: 12px;

      .name {
        font-size: 14px;
        line-height: 1.4;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
        overflow: hidden;
      }

      .price {
        font-size: 16px;
        color: #f44336;
        font-weight: bold;
        margin-top: 8px;
      }

      .sales {
        font-size: 12px;
        color: #999;
        margin-top: 4px;
      }
    }
  }
}
</style>
