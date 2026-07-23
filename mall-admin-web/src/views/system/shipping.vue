<template>
  <div class="shipping-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>运费模板</span>
          <el-button type="primary" @click="handleAdd">新增模板</el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="模板名称" width="150" />
        <el-table-column label="计费方式" width="100">
          <template #default="{ row }">
            {{ row.chargeType === 1 ? '按件' : '按重量' }}
          </template>
        </el-table-column>
        <el-table-column label="首费" width="100">
          <template #default="{ row }">¥{{ row.firstFee }}</template>
        </el-table-column>
        <el-table-column label="续费" width="100">
          <template #default="{ row }">¥{{ row.addFee }}</template>
        </el-table-column>
        <el-table-column label="包邮金额" width="100">
          <template #default="{ row }">
            {{ row.freeAmount > 0 ? '满¥' + row.freeAmount + '包邮' : '不包邮' }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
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
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="模板名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入模板名称" />
        </el-form-item>
        <el-form-item label="计费方式">
          <el-radio-group v-model="form.chargeType">
            <el-radio :value="1">按件</el-radio>
            <el-radio :value="2">按重量</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="首费">
          <el-input-number v-model="form.firstFee" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="首件数/首重">
          <el-input-number v-model="form.firstCount" :min="1" />
        </el-form-item>
        <el-form-item label="续费">
          <el-input-number v-model="form.addFee" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="续件数/续重">
          <el-input-number v-model="form.addCount" :min="1" />
        </el-form-item>
        <el-form-item label="包邮金额">
          <el-input-number v-model="form.freeAmount" :min="0" :precision="2" />
          <span style="margin-left: 8px; color: #999">0表示不包邮</span>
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
const dialogVisible = ref(false)
const formRef = ref()

const form = reactive({
  id: undefined as number | undefined,
  name: '',
  chargeType: 1,
  firstFee: 10,
  firstCount: 1,
  addFee: 5,
  addCount: 1,
  freeAmount: 99,
  status: 1
})

const rules = {
  name: [{ required: true, message: '请输入模板名称', trigger: 'blur' }]
}

const dialogTitle = computed(() => form.id ? '编辑模板' : '新增模板')

const fetchList = async () => {
  loading.value = true
  try {
    const res: any = await request.get('/admin/shipping-template/page', { params: { page: 1, pageSize: 50 } })
    tableData.value = res.data.list
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  Object.assign(form, {
    id: undefined, name: '', chargeType: 1,
    firstFee: 10, firstCount: 1, addFee: 5, addCount: 1, freeAmount: 99, status: 1
  })
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleDelete = async (row: any) => {
  await request.delete(`/admin/shipping-template/${row.id}`)
  ElMessage.success('删除成功')
  fetchList()
}

const handleSubmit = async () => {
  await formRef.value?.validate()
  if (form.id) {
    await request.put(`/admin/shipping-template/${form.id}`, form)
  } else {
    await request.post('/admin/shipping-template', form)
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
</style>
