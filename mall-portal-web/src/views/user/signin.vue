<template>
  <div class="signin-page">
    <van-nav-bar title="签到" left-arrow @click-left="$router.back()" />

    <div class="signin-card">
      <div class="points-info">
        <div class="current-points">
          <span class="num">{{ userInfo?.points || 0 }}</span>
          <span class="label">当前积分</span>
        </div>
        <div class="signin-days">
          <span class="num">{{连续签到天数}}</span>
          <span class="label">连续签到</span>
        </div>
      </div>

      <van-button
        type="primary"
        block
        round
        size="large"
        :disabled="todaySigned"
        @click="handleSignin"
      >
        {{ todaySigned ? '今日已签到' : '立即签到' }}
      </van-button>
    </div>

    <div class="signin-calendar">
      <div class="section-title">本月签到记录</div>
      <div class="calendar-grid">
        <div
          v-for="day in calendarDays"
          :key="day.date"
          class="day-item"
          :class="{ signed: day.signed, today: day.isToday }"
        >
          <span class="day-num">{{ day.day }}</span>
          <van-icon v-if="day.signed" name="success" size="12" color="#07c160" />
        </div>
      </div>
    </div>

    <div class="signin-rules">
      <div class="section-title">签到规则</div>
      <van-cell-group inset>
        <van-cell title="每日签到" value="+5积分" />
        <van-cell title="连续7天" value="+20积分" />
        <van-cell title="连续15天" value="+50积分" />
        <van-cell title="连续30天" value="+100积分" />
      </van-cell-group>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { showToast } from 'vant'
import { useUserStore } from '@/stores/user'
import request from '@/utils/request'

const userStore = useUserStore()
const userInfo = computed(() => userStore.getUserInfo())
const todaySigned = ref(false)
const 连续签到天数 = ref(0)
const signRecords = ref<string[]>([])

const calendarDays = computed(() => {
  const now = new Date()
  const year = now.getFullYear()
  const month = now.getMonth()
  const daysInMonth = new Date(year, month + 1, 0).getDate()
  const today = now.getDate()
  const days = []

  for (let i = 1; i <= daysInMonth; i++) {
    const dateStr = `${year}-${String(month + 1).padStart(2, '0')}-${String(i).padStart(2, '0')}`
    days.push({
      date: dateStr,
      day: i,
      isToday: i === today,
      signed: signRecords.value.includes(dateStr)
    })
  }
  return days
})

const fetchSignInfo = async () => {
  try {
    const res: any = await request.get('/points/sign/info')
    todaySigned.value = res.data?.todaySigned || false
    连续签到天数.value = res.data?.continuousDays || 0
    signRecords.value = res.data?.records || []
  } catch {
    // 静默失败
  }
}

const handleSignin = async () => {
  try {
    const res: any = await request.post('/points/sign')
    showToast(`签到成功 +${res.data?.points || 5}积分`)
    todaySigned.value = true
    连续签到天数.value++
    fetchSignInfo()
    userStore.fetchUserInfo()
  } catch {
    // 静默失败
  }
}

onMounted(() => {
  fetchSignInfo()
})
</script>

<style lang="scss" scoped>
.signin-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.signin-card {
  margin: 12px;
  padding: 24px 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  color: #fff;

  .points-info {
    display: flex;
    justify-content: space-around;
    margin-bottom: 20px;

    .current-points, .signin-days {
      display: flex;
      flex-direction: column;
      align-items: center;

      .num {
        font-size: 28px;
        font-weight: bold;
      }

      .label {
        font-size: 12px;
        opacity: 0.8;
        margin-top: 4px;
      }
    }
  }
}

.signin-calendar {
  margin: 12px;
  padding: 16px;
  background: #fff;
  border-radius: 8px;

  .section-title {
    font-size: 15px;
    font-weight: bold;
    margin-bottom: 12px;
  }

  .calendar-grid {
    display: grid;
    grid-template-columns: repeat(7, 1fr);
    gap: 8px;

    .day-item {
      display: flex;
      flex-direction: column;
      align-items: center;
      padding: 8px 0;
      border-radius: 8px;

      &.signed {
        background: #f0fff4;
        color: #07c160;
      }

      &.today {
        border: 1px solid #667eea;
      }

      .day-num {
        font-size: 14px;
      }
    }
  }
}

.signin-rules {
  margin: 12px;
  padding: 16px;
  background: #fff;
  border-radius: 8px;

  .section-title {
    font-size: 15px;
    font-weight: bold;
    margin-bottom: 12px;
  }
}
</style>
