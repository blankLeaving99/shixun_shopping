<template>
  <div class="article-detail-page">
    <van-nav-bar title="文章详情" left-arrow @click-left="$router.back()" />

    <div v-if="loading" class="loading-box">
      <van-loading type="spinner" vertical>加载中...</van-loading>
    </div>

    <div v-else-if="article" class="article-content">
      <div class="article-title">{{ article.title }}</div>
      <div class="article-meta">
        <span class="view-count">
          <van-icon name="eye-o" /> {{ article.viewCount || 0 }} 次阅读
        </span>
        <span class="create-time">{{ formatTime(article.createTime) }}</span>
      </div>
      <div class="article-body" v-html="article.content" />
    </div>

    <van-empty v-else description="文章不存在" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getArticleDetail } from '@/api/article'

const route = useRoute()
const article = ref<any>(null)
const loading = ref(true)

const fetchDetail = async () => {
  try {
    const id = Number(route.params.id)
    if (!id) return
    const res: any = await getArticleDetail(id)
    article.value = res.data || null
  } catch {
    article.value = null
  } finally {
    loading.value = false
  }
}

const formatTime = (time: string) => {
  if (!time) return ''
  const date = new Date(time)
  const y = date.getFullYear()
  const m = String(date.getMonth() + 1).padStart(2, '0')
  const d = String(date.getDate()).padStart(2, '0')
  return `${y}-${m}-${d}`
}

onMounted(() => {
  fetchDetail()
})
</script>

<style lang="scss" scoped>
.article-detail-page {
  min-height: 100vh;
  background: #fff;
}

.loading-box {
  display: flex;
  justify-content: center;
  padding: 100px 0;
}

.article-content {
  padding: 16px;

  .article-title {
    font-size: 20px;
    font-weight: bold;
    color: #333;
    line-height: 1.5;
  }

  .article-meta {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 12px 0;
    border-bottom: 1px solid #f5f5f5;
    margin-bottom: 16px;
    font-size: 13px;
    color: #999;

    .view-count {
      display: flex;
      align-items: center;
      gap: 4px;
    }
  }

  .article-body {
    font-size: 15px;
    line-height: 1.8;
    color: #333;

    :deep(img) {
      max-width: 100%;
      height: auto;
      border-radius: 6px;
      margin: 12px 0;
    }

    :deep(p) {
      margin-bottom: 12px;
    }

    :deep(h2),
    :deep(h3) {
      margin: 20px 0 12px;
      font-weight: bold;
    }
  }
}
</style>
