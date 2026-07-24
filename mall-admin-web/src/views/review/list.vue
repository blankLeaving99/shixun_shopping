<template>
  <div class="review-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>评价管理</span>
        </div>
      </template>

      <el-tabs v-model="activeTab" @tab-click="fetchList">
        <el-tab-pane label="全部" :name="-1" />
        <el-tab-pane label="待审核" :name="0" />
        <el-tab-pane label="已通过" :name="1" />
        <el-tab-pane label="已拒绝" :name="2" />
      </el-tabs>

      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="userId" label="用户ID" width="80" />
        <el-table-column prop="spuId" label="商品ID" width="80" />
        <el-table-column label="评分" width="100">
          <template #default="{ row }">
            <el-rate v-model="row.rating" disabled />
          </template>
        </el-table-column>
        <el-table-column prop="content" label="评价内容" min-width="200" show-overflow-tooltip />
        <el-table-column label="审核状态" width="100">
          <template #default="{ row }">
            <el-tag :type="(['warning', 'success', 'danger'] as const)[row.auditStatus]">
              {{ ['待审核', '已通过', '已拒绝'][row.auditStatus] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="评价时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <template v-if="row.auditStatus === 0">
              <el-button type="success" link @click="handleAudit(row, true)">通过</el-button>
              <el-button type="danger" link @click="handleAudit(row, false)">拒绝</el-button>
            </template>
            <el-button type="primary" link @click="handleReply(row)">回复</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="page"
        :page-size="10"
        :total="total"
        layout="total, prev, pager, next"
        class="mt-20"
        @current-change="fetchList"
      />
    </el-card>

    <!-- 拒绝原因弹窗 -->
    <el-dialog v-model="rejectDialogVisible" title="拒绝原因" width="400px">
      <el-input v-model="rejectReason" type="textarea" :rows="3" placeholder="请输入拒绝原因" />
      <template #footer>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmReject">确定</el-button>
      </template>
    </el-dialog>

    <!-- 回复弹窗 -->
    <el-dialog v-model="replyDialogVisible" title="回复评价" width="400px">
      <el-input v-model="replyContent" type="textarea" :rows="3" placeholder="请输入回复内容" />
      <template #footer>
        <el-button @click="replyDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmReply">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const loading = ref(false)
const tableData = ref<any[]>([])
const total = ref(0)
const page = ref(1)
const activeTab = ref(-1)

const rejectDialogVisible = ref(false)
const rejectReason = ref('')
const currentRejectId = ref(0)

const replyDialogVisible = ref(false)
const replyContent = ref('')
const currentReplyId = ref(0)

const fetchList = async () => {
  loading.value = true
  try {
    const params: any = { page: page.value, pageSize: 10 }
    if (activeTab.value !== -1) {
      params.auditStatus = activeTab.value
    }
    const res: any = await request.get('/admin/review/page', { params })
    tableData.value = res.data.list
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const handleAudit = async (row: any, approved: boolean) => {
  if (approved) {
    await request.put(`/admin/review/${row.id}/audit`, null, { params: { approved: true } })
    ElMessage.success('审核通过')
    fetchList()
  } else {
    currentRejectId.value = row.id
    rejectReason.value = ''
    rejectDialogVisible.value = true
  }
}

const confirmReject = async () => {
  await request.put(`/admin/review/${currentRejectId.value}/audit`, null, {
    params: { approved: false, remark: rejectReason.value }
  })
  ElMessage.success('已拒绝')
  rejectDialogVisible.value = false
  fetchList()
}

const handleReply = (row: any) => {
  currentReplyId.value = row.id
  replyContent.value = ''
  replyDialogVisible.value = true
}

const confirmReply = async () => {
  await request.post(`/admin/review/${currentReplyId.value}/reply`, null, {
    params: { reply: replyContent.value }
  })
  ElMessage.success('回复成功')
  replyDialogVisible.value = false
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
.mt-20 { margin-top: 20px; }
</style>
