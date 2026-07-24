<template>
  <div class="order-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>订单列表</span>
          <el-button type="success" @click="handleExport">导出Excel</el-button>
        </div>
      </template>

      <!-- 搜索区域 -->
      <el-form :model="searchForm" inline class="search-form">
        <el-form-item label="订单号">
          <el-input v-model="searchForm.orderNo" placeholder="请输入订单号" clearable />
        </el-form-item>
        <el-form-item label="订单状态">
          <el-select v-model="searchForm.status" placeholder="请选择" clearable>
            <el-option label="待付款" :value="0" />
            <el-option label="待发货" :value="1" />
            <el-option label="待收货" :value="2" />
            <el-option label="已完成" :value="3" />
            <el-option label="已取消" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="下单时间">
          <el-date-picker
            v-model="searchForm.dateRange"
            type="daterange"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchList">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 表格 -->
      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column prop="receiverName" label="收货人" width="100" />
        <el-table-column prop="receiverPhone" label="联系电话" width="120" />
        <el-table-column label="订单金额" width="120">
          <template #default="{ row }">
            ¥{{ row.payAmount }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="下单时间" width="180" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleDetail(row)">详情</el-button>
            <el-button v-if="row.status === 1" type="primary" link @click="handleDeliver(row)">发货</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="searchForm.page"
        v-model:page-size="searchForm.pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next"
        class="mt-20"
        @size-change="fetchList"
        @current-change="fetchList"
      />
    </el-card>

    <!-- 发货弹窗 -->
    <el-dialog v-model="deliverVisible" title="订单发货" width="400px">
      <el-form :model="deliverForm" label-width="80px">
        <el-form-item label="快递公司">
          <el-select v-model="deliverForm.company" placeholder="请选择快递公司">
            <el-option label="顺丰速运" value="SF" />
            <el-option label="中通快递" value="ZT" />
            <el-option label="圆通速递" value="YT" />
            <el-option label="韵达快递" value="YD" />
            <el-option label="申通快递" value="ST" />
          </el-select>
        </el-form-item>
        <el-form-item label="快递单号">
          <el-input v-model="deliverForm.trackingNo" placeholder="请输入快递单号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="deliverVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmDeliver">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getOrderList, deliverOrder } from '@/api/order'

const router = useRouter()
const loading = ref(false)
const tableData = ref<any[]>([])
const total = ref(0)
const deliverVisible = ref(false)
const currentOrderId = ref(0)

const searchForm = reactive({
  orderNo: '',
  status: undefined as number | undefined,
  dateRange: null,
  page: 1,
  pageSize: 10
})

const deliverForm = reactive({
  company: '',
  trackingNo: ''
})

const fetchList = async () => {
  loading.value = true
  try {
    const res: any = await getOrderList(searchForm)
    tableData.value = res.data.list
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const resetSearch = () => {
  searchForm.orderNo = ''
  searchForm.status = undefined
  searchForm.dateRange = null
  searchForm.page = 1
  fetchList()
}

const handleDetail = (row: any) => {
  router.push(`/order/detail/${row.id}`)
}

const handleDeliver = (row: any) => {
  currentOrderId.value = row.id
  deliverVisible.value = true
}

const confirmDeliver = async () => {
  if (!deliverForm.company || !deliverForm.trackingNo) {
    ElMessage.warning('请填写完整信息')
    return
  }
  await deliverOrder(currentOrderId.value, deliverForm)
  ElMessage.success('发货成功')
  deliverVisible.value = false
  fetchList()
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

const getStatusText = (status: number) => {
  const map: Record<number, string> = {
    0: '待付款',
    1: '待发货',
    2: '待收货',
    3: '已完成',
    4: '已取消'
  }
  return map[status] || '未知'
}

const handleExport = async () => {
  try {
    const res = await fetch('/api/admin/order/export', {
      headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
    })
    const blob = await res.blob()
    const url = window.URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `订单列表_${new Date().toISOString().slice(0, 10)}.xlsx`
    a.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch {
    ElMessage.error('导出失败')
  }
}

onMounted(() => {
  fetchList()
})
</script>

<style lang="scss" scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
}

.mt-20 {
  margin-top: 20px;
}
</style>
