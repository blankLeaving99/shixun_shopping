<template>
  <div class="apply-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>店铺申请列表</span>
        </div>
      </template>

      <el-form :model="searchForm" inline class="search-form">
        <el-form-item label="店铺名称">
          <el-input v-model="searchForm.keyword" placeholder="请输入店铺名称" clearable />
        </el-form-item>
        <el-form-item label="审核状态">
          <el-select v-model="searchForm.auditStatus" placeholder="请选择" clearable>
            <el-option label="待审核" :value="0" />
            <el-option label="审核通过" :value="1" />
            <el-option label="审核拒绝" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchList">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="shopName" label="店铺名称" min-width="150" />
        <el-table-column prop="contactName" label="联系人" width="100" />
        <el-table-column prop="contactPhone" label="联系电话" width="130" />
        <el-table-column prop="businessLicense" label="营业执照" width="120" show-overflow-tooltip />
        <el-table-column label="审核状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getAuditStatusType(row.auditStatus)">
              {{ getAuditStatusText(row.auditStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="auditRemark" label="审核备注" min-width="150" show-overflow-tooltip />
        <el-table-column prop="createTime" label="申请时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">详情</el-button>
            <el-button v-if="row.auditStatus === 0" type="success" link @click="handleAudit(row, 1)">通过</el-button>
            <el-button v-if="row.auditStatus === 0" type="danger" link @click="handleAudit(row, 2)">拒绝</el-button>
          </template>
        </el-table-column>
      </el-table>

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

    <el-dialog v-model="auditDialogVisible" title="审核店铺申请" width="500px">
      <el-form ref="auditFormRef" :model="auditForm" :rules="auditRules" label-width="100px">
        <el-form-item label="审核结果">
          <el-radio-group v-model="auditForm.auditStatus">
            <el-radio :value="1">通过</el-radio>
            <el-radio :value="2">拒绝</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审核备注" prop="auditRemark">
          <el-input v-model="auditForm.auditRemark" type="textarea" :rows="3" placeholder="请输入审核备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="auditDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmitAudit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { getApplyList, auditApply, getApplyDetail } from '@/api/shop'

const loading = ref(false)
const tableData = ref<any[]>([])
const total = ref(0)

const searchForm = reactive({
  keyword: '',
  auditStatus: undefined as number | undefined,
  page: 1,
  pageSize: 10
})

const fetchList = async () => {
  loading.value = true
  try {
    const res: any = await getApplyList(searchForm)
    tableData.value = res.data.list
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const resetSearch = () => {
  searchForm.keyword = ''
  searchForm.auditStatus = undefined
  searchForm.page = 1
  fetchList()
}

const getAuditStatusType = (status: number): 'warning' | 'success' | 'danger' | 'info' => {
  const map: Record<number, 'warning' | 'success' | 'danger' | 'info'> = {
    0: 'warning',
    1: 'success',
    2: 'danger'
  }
  return map[status] || 'info'
}

const getAuditStatusText = (status: number): string => {
  const map: Record<number, string> = {
    0: '待审核',
    1: '审核通过',
    2: '审核拒绝'
  }
  return map[status] || '未知'
}

const handleView = (row: any) => {
  auditForm.id = row.id
  auditForm.applyDetail = row
  auditDialogVisible.value = true
}

const auditDialogVisible = ref(false)
const submitting = ref(false)
const auditFormRef = ref<FormInstance>()

const auditForm = reactive({
  id: 0,
  auditStatus: 1,
  auditRemark: '',
  applyDetail: null as any
})

const auditRules: FormRules = {
  auditRemark: [{ required: true, message: '请输入审核备注', trigger: 'blur' }]
}

const handleAudit = async (row: any, status: number) => {
  const action = status === 1 ? '通过' : '拒绝'
  const { value: remark } = await ElMessageBox.prompt(`请输入${action}原因`, `审核${action}`, {
    inputPlaceholder: '请输入审核备注',
    inputValidator: (val) => !!val?.trim() || '请输入审核备注',
    inputType: 'textarea'
  })
  await auditApply(row.id, { auditStatus: status, auditRemark: remark })
  ElMessage.success(`审核${action}成功`)
  fetchList()
}

const handleSubmitAudit = async () => {
  const valid = await auditFormRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    await auditApply(auditForm.id, {
      auditStatus: auditForm.auditStatus,
      auditRemark: auditForm.auditRemark
    })
    ElMessage.success('审核成功')
    auditDialogVisible.value = false
    fetchList()
  } finally {
    submitting.value = false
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
