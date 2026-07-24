<template>
  <div class="points-page">
    <van-nav-bar title="我的积分" left-arrow @click-left="$router.back()" />

    <!-- 积分概览卡片 -->
    <div class="points-card">
      <div class="total-points">
        <span class="points-value">{{ pointsData.totalPoints || 0 }}</span>
        <span class="points-label">总积分</span>
      </div>
      <div class="points-detail">
        <div class="detail-item">
          <span class="detail-value">{{ pointsData.availablePoints || 0 }}</span>
          <span class="detail-label">可用积分</span>
        </div>
        <div class="detail-divider" />
        <div class="detail-item">
          <span class="detail-value">{{ pointsData.usedPoints || 0 }}</span>
          <span class="detail-label">已使用</span>
        </div>
      </div>
    </div>

    <!-- 积分明细 -->
    <div class="log-section">
      <div class="section-title">积分明细</div>
      <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
        <van-list v-model:loading="loading" :finished="finished" finished-text="没有更多了" @load="fetchLog">
          <div class="log-item" v-for="item in logList" :key="item.id">
            <div class="log-info">
              <div class="log-type">
                <van-tag :type="item.type === '获得' ? 'success' : 'danger'" size="medium">
                  {{ item.type }}
                </van-tag>
                <span class="log-source">{{ item.source }}</span>
              </div>
              <div class="log-remark">{{ item.remark }}</div>
              <div class="log-time">{{ item.createTime }}</div>
            </div>
            <div class="log-points" :class="item.type === '获得' ? 'points-add' : 'points-sub'">
              {{ item.type === '获得' ? '+' : '-' }}{{ item.points }}
            </div>
          </div>

          <van-empty v-if="!loading && logList.length === 0" description="暂无积分记录" />
        </van-list>
      </van-pull-refresh>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getUserPoints, getPointsLog } from '@/api/points'

const pointsData = ref<any>({})
const logList = ref<any[]>([])
const loading = ref(false)
const finished = ref(false)
const refreshing = ref(false)

const fetchPoints = async () => {
  try {
    const res: any = await getUserPoints()
    pointsData.value = res.data || {}
  } catch {
    // 静默
  }
}

const fetchLog = async () => {
  try {
    const res: any = await getPointsLog()
    logList.value = res.data || []
    finished.value = true
  } catch {
    finished.value = true
  } finally {
    loading.value = false
    refreshing.value = false
  }
}

const onRefresh = () => {
  logList.value = []
  finished.value = false
  loading.value = true
  fetchLog()
  fetchPoints()
}

onMounted(() => {
  fetchPoints()
})
</script>

<style lang="scss" scoped>
.points-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.points-card {
  margin: 12px;
  padding: 24px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  color: #fff;

  .total-points {
    text-align: center;
    margin-bottom: 20px;

    .points-value {
      font-size: 36px;
      font-weight: bold;
      display: block;
    }

    .points-label {
      font-size: 13px;
      opacity: 0.8;
    }
  }

  .points-detail {
    display: flex;
    justify-content: space-around;
    background: rgba(255, 255, 255, 0.15);
    border-radius: 8px;
    padding: 12px;

    .detail-item {
      text-align: center;

      .detail-value {
        font-size: 18px;
        font-weight: bold;
        display: block;
      }

      .detail-label {
        font-size: 12px;
        opacity: 0.8;
      }
    }

    .detail-divider {
      width: 1px;
      background: rgba(255, 255, 255, 0.3);
    }
  }
}

.log-section {
  margin: 12px;
  background: #fff;
  border-radius: 8px;
  overflow: hidden;

  .section-title {
    padding: 12px 16px;
    font-size: 15px;
    font-weight: bold;
    border-bottom: 1px solid #f5f5f5;
  }
}

.log-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-bottom: 1px solid #f5f5f5;

  .log-info {
    flex: 1;

    .log-type {
      display: flex;
      align-items: center;
      gap: 8px;
      margin-bottom: 4px;

      .log-source {
        font-size: 14px;
        color: #333;
        font-weight: 500;
      }
    }

    .log-remark {
      font-size: 12px;
      color: #999;
      margin-bottom: 2px;
    }

    .log-time {
      font-size: 11px;
      color: #ccc;
    }
  }

  .log-points {
    font-size: 16px;
    font-weight: bold;
    margin-left: 12px;

    &.points-add {
      color: #f44336;
    }

    &.points-sub {
      color: #999;
    }
  }
}
</style>
