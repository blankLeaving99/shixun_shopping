<template>
  <div class="coupon-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>优惠券管理</span>
          <el-button type="primary" @click="handleAdd">新增优惠券</el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="券名称" width="150" />
        <el-table-column label="类型" width="100">
          <template #default="{ row }">
            {{ ['满减', '折扣', '无门槛'][row.type - 1] }}
          </template>
        </el-table-column>
        <el-table-column label="面额/折扣" width="100">
          <template #default="{ row }">
            {{ row.type === 2 ? row.discountValue + '折' : '¥' + row.discountValue }}
          </template>
        </el-table-column>
        <el-table-column label="使用门槛" width="100">
          <template #default="{ row }">
            {{ row.minAmount > 0 ? '满' + row.minAmount + '可用' : '无门槛' }}
          </template>
        </el-table-column>
        <el-table-column label="库存" width="100">
          <template #default="{ row }">
            {{ row.remainCount }} / {{ row.totalCount }}
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="有效期" width="180">
          <template #default="{ row }">
            {{ row.startTime }} ~ {{ row.endTime }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-popconfirm title="确定删除吗？" @confirm="handleDelete(row)">
              <template #reference>
                <el-button type="danger" link>删除</el-button>
              </template>
            </el-popconfirm>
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="120px">
        <el-form-item label="券名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入优惠券名称" />
        </el-form-item>
        <el-form-item label="类型" prop="type">
          <el-radio-group v-model="form.type">
            <el-radio :value="1">满减</el-radio>
            <el-radio :value="2">折扣</el-radio>
            <el-radio :value="3">无门槛</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="面额/折扣" prop="discountValue">
          <el-input-number v-model="form.discountValue" :min="0.1" :precision="2" />
        </el-form-item>
        <el-form-item label="最低消费" v-if="form.type === 1">
          <el-input-number v-model="form.minAmount" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="发行总量" prop="totalCount">
          <el-input-number v-model="form.totalCount" :min="1" />
        </el-form-item>
        <el-form-item label="每人限领">
          <el-input-number v-model="form.perLimit" :min="1" :max="10" />
        </el-form-item>
        <el-form-item label="有效期" prop="startTime">
          <el-date-picker
            v-model="dateRange"
            type="datetimerange"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            @change="onDateChange"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const loading = ref(false)
const tableData = ref<any[]>([])
const total = ref(0)
const page = ref(1)
const dialogVisible = ref(false)
const formRef = ref()
const dateRange = ref<any>(null)

const form = reactive({
  id: undefined as number | undefined,
  name: '',
  type: 1,
  discountValue: 10,
  minAmount: 100,
  totalCount: 100,
  perLimit: 1,
  startTime: '',
  endTime: '',
  status: 1
})

const rules = {
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  discountValue: [{ required: true, message: '请输入面额', trigger: 'blur' }],
  totalCount: [{ required: true, message: '请输入总量', trigger: 'blur' }]
}

const dialogTitle = computed(() => form.id ? '编辑优惠券' : '新增优惠券')

const onDateChange = (val: any) => {
  if (val) {
    form.startTime = val[0]
    form.endTime = val[1]
  }
}

const fetchList = async () => {
  loading.value = true
  try {
    const res: any = await request.get('/admin/coupon/page', { params: { page: page.value, pageSize: 10 } })
    tableData.value = res.data.list
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  Object.assign(form, {
    id: undefined, name: '', type: 1, discountValue: 10,
    minAmount: 100, totalCount: 100, perLimit: 1,
    startTime: '', endTime: '', status: 1
  })
  dateRange.value = null
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  Object.assign(form, row)
  dateRange.value = [row.startTime, row.endTime]
  dialogVisible.value = true
}

const handleDelete = async (row: any) => {
  await request.delete(`/admin/coupon/${row.id}`)
  ElMessage.success('删除成功')
  fetchList()
}

const handleSubmit = async () => {
  await formRef.value?.validate()
  if (form.id) {
    await request.put(`/admin/coupon/${form.id}`, form)
  } else {
    await request.post('/admin/coupon', form)
  }
  ElMessage.success('操作成功')
  dialogVisible.value = false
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
