<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card shadow="hover" class="clickable" @click="goPage('/order/list')">
          <template #header>
            <div class="card-header">
              <span>今日销售额</span>
            </div>
          </template>
          <div class="card-value">¥ {{ overview.todaySales?.toFixed(2) || '0.00' }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="clickable" @click="goPage('/order/list')">
          <template #header>
            <div class="card-header">
              <span>今日订单数</span>
            </div>
          </template>
          <div class="card-value">{{ overview.todayOrders ?? 0 }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="clickable" @click="goPage('/user/list')">
          <template #header>
            <div class="card-header">
              <span>新增用户</span>
            </div>
          </template>
          <div class="card-value">{{ overview.newUsers ?? 0 }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="clickable" @click="goPage('/order/list')">
          <template #header>
            <div class="card-header">
              <span>待处理订单</span>
            </div>
          </template>
          <div class="card-value">{{ overview.pendingOrders ?? 0 }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="mt-20">
      <el-col :span="16">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>销售趋势</span>
              <el-radio-group v-model="trendDays" size="small" @change="fetchTrend">
                <el-radio-button :value="7">近7天</el-radio-button>
                <el-radio-button :value="30">近30天</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div class="chart-placeholder">图表区域（需集成ECharts）</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>订单状态</span>
            </div>
          </template>
          <div class="order-status-list">
            <div class="status-item" v-for="item in orderStatus" :key="item.label" @click="goPage(item.path)" style="cursor:pointer">
              <span class="label">{{ item.label }}</span>
              <span class="value">{{ item.value }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { getDashboardOverview, getSalesTrend } from '@/api/system'

const router = useRouter()
const overview = ref<any>({})
const trendDays = ref(7)
let timer: ReturnType<typeof setInterval> | null = null

const orderStatus = ref([
  { label: '待付款', value: 0, path: '/order/list' },
  { label: '待发货', value: 0, path: '/order/list' },
  { label: '待收货', value: 0, path: '/order/list' },
  { label: '已完成', value: 0, path: '/order/list' }
])

const goPage = (path: string) => {
  router.push(path)
}

const fetchOverview = async () => {
  try {
    const res: any = await getDashboardOverview()
    overview.value = res.data
    orderStatus.value = [
      { label: '待付款', value: res.data.waitPay ?? 0, path: '/order/list' },
      { label: '待发货', value: res.data.waitShip ?? 0, path: '/order/list' },
      { label: '待收货', value: res.data.waitReceive ?? 0, path: '/order/list' },
      { label: '已完成', value: res.data.completed ?? 0, path: '/order/list' }
    ]
  } catch (error) {
    console.error(error)
  }
}

const fetchTrend = async () => {
  try {
    await getSalesTrend({ days: trendDays.value })
  } catch (error) {
    console.error(error)
  }
}

onMounted(() => {
  fetchOverview()
  timer = setInterval(fetchOverview, 30000)
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})
</script>

<style lang="scss" scoped>
.dashboard {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-value {
  font-size: 28px;
  font-weight: bold;
  color: #409EFF;
  text-align: center;
  padding: 20px 0;
}

.clickable {
  cursor: pointer;
}

.mt-20 {
  margin-top: 20px;
}

.chart-placeholder {
  height: 300px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
  color: #999;
}

.order-status-list {
  .status-item {
    display: flex;
    justify-content: space-between;
    padding: 12px 0;
    border-bottom: 1px solid #eee;

    &:last-child {
      border-bottom: none;
    }

    .label {
      color: #666;
    }

    .value {
      font-weight: bold;
      color: #409EFF;
    }
  }
}
</style>
