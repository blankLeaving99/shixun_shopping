<template>
  <div class="realname-manage">
    <el-card>
      <template #header><span>实名认证管理</span></template>
      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="userId" label="用户ID" width="100" />
        <el-table-column prop="realName" label="真实姓名" width="120" />
        <el-table-column prop="idCard" label="身份证号" width="180" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : row.status === 2 ? 'danger' : 'warning'">
              {{ ['待审核', '已通过', '已拒绝'][row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="申请时间" width="180" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <template v-if="row.status === 0">
              <el-button type="success" link @click="handleAudit(row, true)">通过</el-button>
              <el-button type="danger" link @click="handleAudit(row, false)">拒绝</el-button>
            </template>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>
<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'
const loading = ref(false)
const tableData = ref<any[]>([])
const fetchList = async () => {
  loading.value = true
  try { const res: any = await request.get('/admin/realname/page', { params: { page: 1, pageSize: 50 } }); tableData.value = res.data.list } finally { loading.value = false }
}
const handleAudit = async (row: any, approved: boolean) => {
  if (!approved) {
    const { value } = await ElMessageBox.prompt('请输入拒绝原因', '拒绝', { inputType: 'textarea' }).catch(() => ({ value: null }))
    if (value === null) return
    await request.put(`/admin/realname/${row.id}/audit`, null, { params: { approved: false, reason: value } })
  } else {
    await request.put(`/admin/realname/${row.id}/audit`, null, { params: { approved: true } })
  }
  ElMessage.success('操作成功'); fetchList()
}
onMounted(() => fetchList())
</script>
