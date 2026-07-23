<template>
  <div class="review-page">
    <van-nav-bar title="我的评价" left-arrow @click-left="$router.back()" />

    <van-tabs v-model:active="activeTab">
      <van-tab title="待评价" />
      <van-tab title="已评价" />
    </van-tabs>

    <div class="review-list" v-if="activeTab === 1">
      <div class="review-card" v-for="item in reviews" :key="item.id">
        <div class="review-header">
          <span class="rating">{{ '★'.repeat(item.rating) }}{{ '☆'.repeat(5 - item.rating) }}</span>
          <span class="time">{{ item.createTime }}</span>
        </div>
        <div class="content">{{ item.content }}</div>
        <div class="append" v-if="item.appendContent">
          <div class="append-title">追评：</div>
          <div class="append-content">{{ item.appendContent }}</div>
        </div>
        <div class="reply" v-if="item.reply">
          <div class="reply-title">商家回复：</div>
          <div class="reply-content">{{ item.reply }}</div>
        </div>
      </div>

      <van-empty v-if="!reviews.length" description="暂无评价" />
    </div>

    <div v-else class="pending-list">
      <div class="pending-card" v-for="item in pendingOrders" :key="item.orderNo">
        <div class="order-info">
          <span class="order-no">订单号: {{ item.orderNo }}</span>
          <span class="time">{{ item.createTime }}</span>
        </div>
        <div class="items">
          <div class="item" v-for="sub in item.items" :key="sub.skuId">
            <van-image :src="sub.skuImage" fit="cover" class="item-img" />
            <div class="item-info">
              <div class="name">{{ sub.skuName }}</div>
              <van-button size="small" type="primary" @click="handleReview(sub)">评价</van-button>
            </div>
          </div>
        </div>
      </div>

      <van-empty v-if="!pendingOrders.length" description="暂无待评价订单" />
    </div>

    <!-- 评价弹窗 -->
    <van-popup v-model:show="showReview" position="bottom" round :style="{ maxHeight: '80%' }">
      <div class="review-form">
        <div class="form-title">发表评价</div>
        <van-rate v-model="reviewForm.rating" />
        <van-field v-model="reviewForm.content" type="textarea" rows="4" placeholder="请输入评价内容" />
        <van-button type="primary" block @click="submitReview">提交评价</van-button>
      </div>
    </van-popup>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { showToast } from 'vant'
import request from '@/utils/request'

const activeTab = ref(0)
const reviews = ref<any[]>([])
const pendingOrders = ref<any[]>([])
const showReview = ref(false)

const reviewForm = reactive({
  orderId: 0,
  skuId: 0,
  spuId: 0,
  rating: 5,
  content: ''
})

const fetchReviews = async () => {
  try {
    const res: any = await request.get('/review/mine')
    reviews.value = res.data || []
  } catch (error) {
    console.error(error)
  }
}

const fetchPendingOrders = async () => {
  try {
    const res: any = await request.get('/order/list', { params: { status: 3 } })
    pendingOrders.value = res.data || []
  } catch (error) {
    console.error(error)
  }
}

const handleReview = (item: any) => {
  reviewForm.orderId = item.orderId
  reviewForm.skuId = item.skuId
  reviewForm.spuId = item.spuId
  reviewForm.rating = 5
  reviewForm.content = ''
  showReview.value = true
}

const submitReview = async () => {
  if (!reviewForm.content) {
    showToast('请输入评价内容')
    return
  }
  try {
    await request.post('/review/add', reviewForm)
    showToast('评价成功')
    showReview.value = false
    fetchPendingOrders()
  } catch (error) {
    console.error(error)
  }
}

onMounted(() => {
  fetchReviews()
  fetchPendingOrders()
})
</script>

<style lang="scss" scoped>
.review-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.review-list, .pending-list {
  padding: 12px;
}

.review-card, .pending-card {
  background: #fff;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 12px;

  .review-header, .order-info {
    display: flex;
    justify-content: space-between;
    margin-bottom: 8px;

    .rating {
      color: #ff9800;
    }

    .time, .order-no {
      font-size: 12px;
      color: #999;
    }
  }

  .content {
    font-size: 14px;
    line-height: 1.6;
  }

  .append, .reply {
    margin-top: 12px;
    padding: 12px;
    background: #f5f5f5;
    border-radius: 4px;

    .append-title, .reply-title {
      font-size: 12px;
      color: #999;
      margin-bottom: 4px;
    }

    .append-content, .reply-content {
      font-size: 13px;
    }
  }
}

.item {
  display: flex;
  padding: 8px 0;

  .item-img {
    width: 60px;
    height: 60px;
  }

  .item-info {
    flex: 1;
    margin-left: 12px;
    display: flex;
    justify-content: space-between;
    align-items: center;

    .name {
      font-size: 14px;
    }
  }
}

.review-form {
  padding: 20px;

  .form-title {
    font-size: 18px;
    font-weight: bold;
    text-align: center;
    margin-bottom: 20px;
  }
}
</style>
