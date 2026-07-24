<template>
  <div class="article-list-page">
    <van-nav-bar title="帮助中心" left-arrow @click-left="$router.back()" />

    <van-tabs v-model:active="activeTab" @change="handleTabChange" sticky>
      <van-tab title="全部" :name="0" />
      <van-tab title="常见问题" :name="1" />
      <van-tab title="购物指南" :name="2" />
      <van-tab title="售后服务" :name="3" />
      <van-tab title="配送说明" :name="4" />
    </van-tabs>

    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
      <van-list v-model:loading="loading" :finished="finished" finished-text="没有更多了" @load="fetchArticles">
        <div class="article-card" v-for="item in articles" :key="item.id" @click="goDetail(item.id)">
          <van-image v-if="item.coverImage" :src="item.coverImage" fit="cover" class="article-cover" />
          <div class="article-info">
            <div class="article-title">{{ item.title }}</div>
            <div class="article-summary">{{ item.summary }}</div>
            <div class="article-meta">
              <span class="view-count">
                <van-icon name="eye-o" /> {{ item.viewCount || 0 }}
              </span>
              <span class="create-time">{{ formatTime(item.createTime) }}</span>
            </div>
          </div>
        </div>

        <van-empty v-if="!loading && articles.length === 0" description="暂无文章" />
      </van-list>
    </van-pull-refresh>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { getArticleList } from '@/api/article'

const router = useRouter()
const activeTab = ref(0)
const articles = ref<any[]>([])
const loading = ref(false)
const finished = ref(false)
const refreshing = ref(false)
const page = ref(1)
const pageSize = 20

const fetchArticles = async () => {
  try {
    const params: any = {
      page: page.value,
      pageSize
    }
    if (activeTab.value !== 0) {
      params.categoryId = activeTab.value
    }
    const res: any = await getArticleList(params)
    const list = res.data?.list || res.data || []
    if (page.value === 1) {
      articles.value = list
    } else {
      articles.value = [...articles.value, ...list]
    }
    if (list.length < pageSize) {
      finished.value = true
    } else {
      page.value++
    }
  } catch {
    finished.value = true
  } finally {
    loading.value = false
    refreshing.value = false
  }
}

const handleTabChange = () => {
  page.value = 1
  articles.value = []
  finished.value = false
  loading.value = true
  fetchArticles()
}

const onRefresh = () => {
  page.value = 1
  articles.value = []
  finished.value = false
  loading.value = true
  fetchArticles()
}

const goDetail = (id: number) => {
  router.push(`/article/${id}`)
}

const formatTime = (time: string) => {
  if (!time) return ''
  const date = new Date(time)
  const y = date.getFullYear()
  const m = String(date.getMonth() + 1).padStart(2, '0')
  const d = String(date.getDate()).padStart(2, '0')
  return `${y}-${m}-${d}`
}
</script>

<style lang="scss" scoped>
.article-list-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.article-card {
  display: flex;
  margin: 12px;
  padding: 12px;
  background: #fff;
  border-radius: 8px;
  overflow: hidden;

  .article-cover {
    width: 100px;
    height: 80px;
    flex-shrink: 0;
    border-radius: 6px;
  }

  .article-info {
    flex: 1;
    margin-left: 12px;
    display: flex;
    flex-direction: column;
    justify-content: space-between;

    .article-title {
      font-size: 15px;
      font-weight: 500;
      color: #333;
      overflow: hidden;
      text-overflow: ellipsis;
      display: -webkit-box;
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;
    }

    .article-summary {
      font-size: 13px;
      color: #999;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
      margin-top: 6px;
    }

    .article-meta {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-top: 8px;
      font-size: 12px;
      color: #999;

      .view-count {
        display: flex;
        align-items: center;
        gap: 4px;
      }
    }
  }
}
</style>
