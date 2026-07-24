<template>
  <div class="after-sale-list-page">
    <van-nav-bar title="我的售后" left-arrow @click-left="$router.back()" />

    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
      <van-list v-model:loading="loading" :finished="finished" finished-text="没有更多了" @load="fetchList">
        <div
          class="after-sale-item"
          v-for="item in list"
          :key="item.id"
          @click="$router.push(`/user/after-sale/${item.id}`)"
        >
          <div class="item-header">
            <span class="sale-no">{{ item.afterSaleNo }}</span>
            <van-tag :type="statusTagType(item.status)" size="medium">{{ statusText(item.status) }}</van-tag>
          </div>
          <div class="item-body">
            <div class="item-row">
              <span class="label">售后类型</span>
              <span>{{ typeText(item.type) }}</span>
            </div>
            <div class="item-row">
              <span class="label">售后原因</span>
              <span>{{ item.reason }}</span>
            </div>
            <div class="item-row">
              <span class="label">退款金额</span>
              <span class="refund-amount">¥{{ item.refundAmount }}</span>
            </div>
            <div class="item-row">
              <span class="label">申请时间</span>
              <span>{{ item.createTime }}</span>
            </div>
          </div>
        </div>

        <van-empty v-if="!loading && list.length === 0" description="暂无售后记录" />
      </van-list>
    </van-pull-refresh>

    <div class="bottom-bar">
      <van-button type="primary" block round @click="$router.push('/user/after-sale-apply')">
        申请售后
      </van-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { getAfterSaleList } from '@/api/after-sale'

const list = ref<any[]>([])
const loading = ref(false)
const finished = ref(false)
const refreshing = ref(false)

const statusText = (status: number) => {
  const map: Record<number, string> = {
    0: '待审核', 1: '审核通过', 2: '审核拒绝',
    3: '用户寄回', 4: '商家确认', 5: '已完成', 6: '已取消'
  }
  return map[status] || '未知'
}

const statusTagType = (status: number) => {
  const map: Record<number, string> = {
    0: 'warning', 1: 'success', 2: 'danger',
    3: 'primary', 4: 'primary', 5: 'success', 6: 'default'
  }
  return map[status] as any || 'default'
}

const typeText = (type: number) => {
  const map: Record<number, string> = { 1: '仅退款', 2: '退货退款', 3: '换货' }
  return map[type] || '未知'
}

const fetchList = async () => {
  try {
    const res: any = await getAfterSaleList()
    list.value = res.data || []
    finished.value = true
  } catch {
    finished.value = true
  } finally {
    loading.value = false
    refreshing.value = false
  }
}

const onRefresh = () => {
  list.value = []
  finished.value = false
  loading.value = true
  fetchList()
}
</script>

<style lang="scss" scoped>
.after-sale-list-page {
  min-height: 100vh;
  background: #f5f5f5;
  padding-bottom: 70px;
}

.after-sale-item {
  margin: 12px;
  background: #fff;
  border-radius: 8px;
  overflow: hidden;

  .item-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 12px 16px;
    border-bottom: 1px solid #f5f5f5;

    .sale-no {
      font-size: 13px;
      color: #666;
    }
  }

  .item-body {
    padding: 12px 16px;

    .item-row {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 4px 0;

      .label {
        font-size: 13px;
        color: #999;
      }

      span:last-child {
        font-size: 13px;
        color: #333;
      }

      .refund-amount {
        color: #f44336;
        font-weight: bold;
      }
    }
  }
}

.bottom-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 12px 16px;
  background: #fff;
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.05);
}
</style>
