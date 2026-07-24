<template>
  <div class="aftersale-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>售后管理</span>
        </div>
      </template>

      <div class="filter-bar">
        <el-select v-model="filterStatus" placeholder="售后状态" clearable @change="fetchList">
          <el-option label="待审核" :value="0" />
          <el-option label="已通过" :value="1" />
          <el-option label="已拒绝" :value="2" />
          <el-option label="已退货" :value="3" />
          <el-option label="已完成" :value="4" />
        </el-select>
      </div>

      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column prop="afterSaleNo" label="售后单号" width="180" />
        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column label="售后类型" width="100">
          <template #default="{ row }">
            <el-tag>{{ ['', '仅退款', '退货退款', '换货'][row.type] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="原因" min-width="150" />
        <el-table-column prop="refundAmount" label="退款金额" width="100" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTypes[row.status]">{{ statusTexts[row.status] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="申请时间" width="170" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" type="success" link @click="handleAudit(row, true)">通过</el-button>
            <el-button v-if="row.status === 0" type="danger" link @click="handleAudit(row, false)">拒绝</el-button>
            <el-button type="primary" link @click="handleDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="page"
        v-model:page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="fetchList"
      />
    </el-card>

    <el-dialog v-model="detailVisible" title="售后详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="售后单号">{{ currentRow.afterSaleNo }}</el-descriptions-item>
        <el-descriptions-item label="订单号">{{ currentRow.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="售后类型">{{ ['', '仅退款', '退货退款', '换货'][currentRow.type] }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ statusTexts[currentRow.status] }}</el-descriptions-item>
        <el-descriptions-item label="原因" :span="2">{{ currentRow.reason }}</el-descriptions-item>
        <el-descriptions-item label="问题描述" :span="2">{{ currentRow.description }}</el-descriptions-item>
        <el-descriptions-item label="退款金额">¥{{ currentRow.refundAmount }}</el-descriptions-item>
        <el-descriptions-item label="申请时间">{{ currentRow.createTime }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const loading = ref(false)
const tableData = ref<any[]>([])
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const filterStatus = ref<number | null>(null)
const detailVisible = ref(false)
const currentRow = ref<any>({})

const statusTexts: Record<number, string> = {
  0: '待审核',
  1: '已通过',
  2: '已拒绝',
  3: '已退货',
  4: '已完成'
}

const statusTypes: Record<number, string> = {
  0: 'warning',
  1: 'success',
  2: 'danger',
  3: 'info',
  4: ''
}

const fetchList = async () => {
  loading.value = true
  try {
    const params: any = { page: page.value, pageSize: pageSize.value }
    if (filterStatus.value !== null) params.status = filterStatus.value
    const res: any = await request.get('/admin/aftersale/page', { params })
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const handleDetail = (row: any) => {
  currentRow.value = row
  detailVisible.value = true
}

const handleAudit = async (row: any, approved: boolean) => {
  const action = approved ? '通过' : '拒绝'
  const { value: remark } = await ElMessageBox.prompt(`请输入${action}备注`, `${action}售后`, {
    inputPlaceholder: '备注',
    confirmButtonText: '确定',
    cancelButtonText: '取消'
  }).catch(() => ({ value: '' }))

  if (remark === null) return

  await request.put(`/admin/aftersale/${row.id}/audit`, { approved, remark })
  ElMessage.success(`已${action}`)
  fetchList()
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

.filter-bar {
  margin-bottom: 16px;
}

.el-pagination {
  margin-top: 16px;
  justify-content: flex-end;
}
</style>
