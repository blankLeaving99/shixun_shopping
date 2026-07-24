<template>
  <div class="message-page">
    <van-nav-bar title="消息中心" left-arrow @click-left="$router.back()" />

    <van-tabs v-model:active="activeTab" @change="onTabChange">
      <van-tab title="订单通知" name="order" />
      <van-tab title="活动通知" name="activity" />
      <van-tab title="系统通知" name="system" />
    </van-tabs>

    <div class="message-list" v-if="messages.length">
      <div
        class="message-item"
        v-for="item in messages"
        :key="item.id"
        :class="{ unread: !item.read }"
      >
        <div class="message-icon">
          <van-icon :name="getMessageIcon(item.type)" size="24" />
        </div>
        <div class="message-content">
          <div class="message-title">{{ item.title }}</div>
          <div class="message-desc">{{ item.content }}</div>
          <div class="message-time">{{ item.createTime }}</div>
        </div>
        <van-icon v-if="!item.read" name="flag-o" color="#f44336" size="16" />
      </div>
    </div>

    <van-empty v-else description="暂无消息" />

    <div class="bottom-actions" v-if="messages.length">
      <van-button plain size="small" @click="markAllRead">全部已读</van-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { showToast } from 'vant'
import request from '@/utils/request'

const activeTab = ref('order')
const messages = ref<any[]>([])

const getMessageIcon = (type: string) => {
  const map: Record<string, string> = {
    order: 'orders-o',
    activity: 'gift-o',
    system: 'info-o'
  }
  return map[type] || 'info-o'
}

const fetchMessages = async () => {
  try {
    const res: any = await request.get('/message/list', { params: { type: activeTab.value } })
    messages.value = res.data || []
  } catch {
    // 静默失败
  }
}

const onTabChange = () => {
  fetchMessages()
}

const markAllRead = async () => {
  try {
    await request.put('/message/read-all', { type: activeTab.value })
    messages.value.forEach(msg => msg.read = true)
    showToast('已全部标记为已读')
  } catch {
    // 静默失败
  }
}

onMounted(() => {
  fetchMessages()
})
</script>

<style lang="scss" scoped>
.message-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.message-list {
  padding: 12px;

  .message-item {
    display: flex;
    align-items: flex-start;
    padding: 16px;
    background: #fff;
    border-radius: 8px;
    margin-bottom: 12px;

    &.unread {
      background: #fff9f0;
    }

    .message-icon {
      width: 44px;
      height: 44px;
      border-radius: 22px;
      background: linear-gradient(135deg, #f5f5f5, #eee);
      display: flex;
      align-items: center;
      justify-content: center;
      margin-right: 12px;
      flex-shrink: 0;
    }

    .message-content {
      flex: 1;

      .message-title {
        font-size: 15px;
        font-weight: bold;
        margin-bottom: 4px;
      }

      .message-desc {
        font-size: 13px;
        color: #666;
        line-height: 1.5;
      }

      .message-time {
        font-size: 12px;
        color: #999;
        margin-top: 8px;
      }
    }
  }
}

.bottom-actions {
  padding: 12px;
  text-align: center;
}
</style>
