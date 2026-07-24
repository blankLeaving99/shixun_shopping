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
          <div ref="salesChartRef" style="width: 100%; height: 350px;"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>订单状态</span>
            </div>
          </template>
          <div ref="orderChartRef" style="width: 100%; height: 350px;"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { getDashboardOverview, getSalesTrend } from '@/api/system'
import * as echarts from 'echarts'

const router = useRouter()
const overview = ref<any>({})
const trendDays = ref(7)
let timer: ReturnType<typeof setInterval> | null = null

const salesChartRef = ref<HTMLElement>()
const orderChartRef = ref<HTMLElement>()
let salesChart: echarts.ECharts | null = null
let orderChart: echarts.ECharts | null = null

const orderStatus = ref([
  { label: '待付款', value: 0 },
  { label: '待发货', value: 0 },
  { label: '待收货', value: 0 },
  { label: '已完成', value: 0 }
])

const goPage = (path: string) => {
  router.push(path)
}

const initSalesChart = (data: any[]) => {
  if (!salesChartRef.value) return
  if (!salesChart) {
    salesChart = echarts.init(salesChartRef.value)
  }
  salesChart.setOption({
    tooltip: {
      trigger: 'axis',
      formatter: '{b}<br/>销售额: ¥{c}'
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: data.map(d => d.date),
      axisLabel: {
        formatter: (val: string) => val.substring(5)
      }
    },
    yAxis: {
      type: 'value',
      axisLabel: {
        formatter: '¥{value}'
      }
    },
    series: [{
      name: '销售额',
      data: data.map(d => d.amount),
      type: 'line',
      smooth: true,
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
          { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
        ])
      },
      lineStyle: { color: '#409EFF', width: 2 },
      itemStyle: { color: '#409EFF' }
    }]
  })
}

const initOrderChart = (data: { label: string; value: number }[]) => {
  if (!orderChartRef.value) return
  if (!orderChart) {
    orderChart = echarts.init(orderChartRef.value)
  }
  orderChart.setOption({
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      left: 'left',
      top: 'center'
    },
    series: [{
      name: '订单状态',
      type: 'pie',
      radius: ['40%', '70%'],
      center: ['60%', '50%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 6,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: {
        show: true,
        formatter: '{b}\n{d}%'
      },
      emphasis: {
        label: { show: true, fontSize: 14, fontWeight: 'bold' }
      },
      data: data.map(d => ({ name: d.label, value: d.value }))
    }]
  })
}

const fetchOverview = async () => {
  try {
    const res: any = await getDashboardOverview()
    overview.value = res.data
    orderStatus.value = [
      { label: '待付款', value: res.data.waitPay ?? 0 },
      { label: '待发货', value: res.data.waitShip ?? 0 },
      { label: '待收货', value: res.data.waitReceive ?? 0 },
      { label: '已完成', value: res.data.completed ?? 0 }
    ]
    await nextTick()
    initOrderChart(orderStatus.value)
  } catch (error) {
    console.error(error)
  }
}

const fetchTrend = async () => {
  try {
    const res: any = await getSalesTrend({ days: trendDays.value })
    const data = res.data || []
    await nextTick()
    initSalesChart(data)
  } catch (error) {
    console.error(error)
  }
}

const handleResize = () => {
  salesChart?.resize()
  orderChart?.resize()
}

onMounted(() => {
  fetchOverview()
  fetchTrend()
  timer = setInterval(fetchOverview, 30000)
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
  salesChart?.dispose()
  orderChart?.dispose()
  window.removeEventListener('resize', handleResize)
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
</style>
