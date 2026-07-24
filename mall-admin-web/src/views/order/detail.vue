<template>
  <div class="order-detail">
    <el-card v-loading="loading">
      <template #header>
        <div class="card-header">
          <span>订单详情</span>
          <el-button @click="goBack">返回</el-button>
        </div>
      </template>

      <el-descriptions title="订单信息" :column="2" border>
        <el-descriptions-item label="订单号">{{ order.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="订单状态">
          <el-tag :type="getStatusType(order.status)">{{ order.statusText }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="下单时间">{{ order.createTime }}</el-descriptions-item>
        <el-descriptions-item label="支付时间">{{ order.payTime || '-' }}</el-descriptions-item>
      </el-descriptions>

      <el-descriptions title="收货信息" :column="2" border class="mt-20">
        <el-descriptions-item label="收货人">{{ order.receiverName }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ order.receiverPhone }}</el-descriptions-item>
        <el-descriptions-item label="收货地址" :span="2">{{ order.receiverAddress }}</el-descriptions-item>
      </el-descriptions>

      <el-descriptions title="金额信息" :column="2" border class="mt-20">
        <el-descriptions-item label="商品总额">¥{{ order.totalAmount }}</el-descriptions-item>
        <el-descriptions-item label="运费">¥{{ order.freightAmount }}</el-descriptions-item>
        <el-descriptions-item label="优惠金额">¥{{ order.discountAmount }}</el-descriptions-item>
        <el-descriptions-item label="实付金额">
          <span class="pay-amount">¥{{ order.payAmount }}</span>
        </el-descriptions-item>
      </el-descriptions>

      <el-divider>商品信息</el-divider>
      <el-table :data="order.items" border>
        <el-table-column prop="skuName" label="商品名称" min-width="200" />
        <el-table-column label="规格" width="150">
          <template #default="{ row }">
            {{ row.skuSpecs }}
          </template>
        </el-table-column>
        <el-table-column label="单价" width="100">
          <template #default="{ row }">
            ¥{{ row.price }}
          </template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" width="80" />
        <el-table-column label="小计" width="100">
          <template #default="{ row }">
            ¥{{ row.totalPrice }}
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getOrderDetail } from '@/api/order'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const order = ref<any>({})

const fetchDetail = async () => {
  loading.value = true
  try {
    const res: any = await getOrderDetail(Number(route.params.id))
    order.value = res.data
  } finally {
    loading.value = false
  }
}

const goBack = () => {
  router.push('/order/list')
}

const getStatusType = (status: number): 'warning' | 'primary' | 'info' | 'success' | 'danger' => {
  const map: Record<number, 'warning' | 'primary' | 'info' | 'success' | 'danger'> = {
    0: 'warning',
    1: 'primary',
    2: 'info',
    3: 'success',
    4: 'danger'
  }
  return map[status] || 'info'
}

onMounted(() => {
  fetchDetail()
})
</script>

<style lang="scss" scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.mt-20 {
  margin-top: 20px;
}

.pay-amount {
  font-size: 18px;
  font-weight: bold;
  color: #f56c6c;
}
</style>
