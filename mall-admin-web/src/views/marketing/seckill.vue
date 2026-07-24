<template>
  <div class="seckill-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>秒杀管理</span>
          <el-button type="primary" @click="handleAdd">新增场次</el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="场次名称" width="150" />
        <el-table-column prop="startTime" label="开始时间" width="180" />
        <el-table-column prop="endTime" label="结束时间" width="180" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : row.status === 0 ? 'info' : 'danger'">
              {{ ['未开始', '进行中', '已结束'][row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="success" link @click="handleViewProducts(row)">秒杀商品</el-button>
            <el-popconfirm title="确定删除吗？" @confirm="handleDelete(row)">
              <template #reference>
                <el-button type="danger" link>删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- Session add/edit dialog -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="场次名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入场次名称" />
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker v-model="form.startTime" type="datetime" placeholder="请选择开始时间" />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker v-model="form.endTime" type="datetime" placeholder="请选择结束时间" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- Seckill products dialog -->
    <el-dialog v-model="productDialogVisible" :title="`秒杀商品 - ${currentSession?.name || ''}`" width="800px">
      <div style="margin-bottom: 12px; text-align: right">
        <el-button type="primary" @click="handleAddProduct">添加秒杀商品</el-button>
      </div>
      <el-table :data="productList" v-loading="productLoading" border>
        <el-table-column prop="skuId" label="SKU ID" width="100" />
        <el-table-column prop="spuId" label="SPU ID" width="100" />
        <el-table-column prop="seckillPrice" label="秒杀价" width="120">
          <template #default="{ row }">
            <span style="color: #f56c6c; font-weight: bold">¥{{ row.seckillPrice }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="seckillStock" label="秒杀库存" width="100" />
        <el-table-column prop="limitCount" label="限购数量" width="100" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="productDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- Add seckill product dialog -->
    <el-dialog v-model="addProductDialogVisible" title="添加秒杀商品" width="500px">
      <el-form :model="productForm" :rules="productRules" ref="productFormRef" label-width="120px">
        <el-form-item label="SPU ID" prop="spuId">
          <el-input-number v-model="productForm.spuId" :min="1" />
        </el-form-item>
        <el-form-item label="SKU ID" prop="skuId">
          <el-input-number v-model="productForm.skuId" :min="1" />
        </el-form-item>
        <el-form-item label="秒杀价格" prop="seckillPrice">
          <el-input-number v-model="productForm.seckillPrice" :min="0.01" :precision="2" />
        </el-form-item>
        <el-form-item label="秒杀库存" prop="seckillStock">
          <el-input-number v-model="productForm.seckillStock" :min="1" />
        </el-form-item>
        <el-form-item label="限购数量" prop="limitCount">
          <el-input-number v-model="productForm.limitCount" :min="1" :max="9999" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addProductDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitProduct">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import request from '@/utils/request'

const loading = ref(false)
const submitting = ref(false)
const tableData = ref<any[]>([])
const dialogVisible = ref(false)
const formRef = ref<FormInstance>()

const form = reactive({
  id: undefined as number | undefined,
  name: '',
  startTime: '',
  endTime: ''
})

const rules: FormRules = {
  name: [{ required: true, message: '请输入场次名称', trigger: 'blur' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }]
}

const dialogTitle = computed(() => form.id ? '编辑场次' : '新增场次')

// Seckill product state
const productDialogVisible = ref(false)
const addProductDialogVisible = ref(false)
const productLoading = ref(false)
const productList = ref<any[]>([])
const currentSession = ref<any>(null)
const productFormRef = ref<FormInstance>()

const productForm = reactive({
  sessionId: undefined as number | undefined,
  spuId: 1,
  skuId: 1,
  seckillPrice: 0.01,
  seckillStock: 100,
  limitCount: 1
})

const productRules: FormRules = {
  spuId: [{ required: true, message: '请输入SPU ID', trigger: 'blur' }],
  skuId: [{ required: true, message: '请输入SKU ID', trigger: 'blur' }],
  seckillPrice: [{ required: true, message: '请输入秒杀价格', trigger: 'blur' }],
  seckillStock: [{ required: true, message: '请输入秒杀库存', trigger: 'blur' }],
  limitCount: [{ required: true, message: '请输入限购数量', trigger: 'blur' }]
}

const fetchList = async () => {
  loading.value = true
  try {
    const res: any = await request.get('/admin/seckill/session/list')
    tableData.value = res.data || []
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  Object.assign(form, { id: undefined, name: '', startTime: '', endTime: '' })
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleDelete = async (row: any) => {
  await request.delete(`/admin/seckill/session/${row.id}`)
  ElMessage.success('删除成功')
  fetchList()
}

const handleSubmit = async () => {
  await formRef.value?.validate()
  submitting.value = true
  try {
    if (form.id) {
      await request.put(`/admin/seckill/session/${form.id}`, form)
    } else {
      await request.post('/admin/seckill/session', form)
    }
    ElMessage.success('操作成功')
    dialogVisible.value = false
    fetchList()
  } finally {
    submitting.value = false
  }
}

// Seckill product handlers
const fetchProductList = async (sessionId: number) => {
  productLoading.value = true
  try {
    const res: any = await request.get(`/admin/seckill/product/${sessionId}`)
    productList.value = res.data || []
  } finally {
    productLoading.value = false
  }
}

const handleViewProducts = async (row: any) => {
  currentSession.value = row
  productDialogVisible.value = true
  await fetchProductList(row.id)
}

const handleAddProduct = () => {
  Object.assign(productForm, {
    sessionId: currentSession.value?.id,
    spuId: 1,
    skuId: 1,
    seckillPrice: 0.01,
    seckillStock: 100,
    limitCount: 1
  })
  addProductDialogVisible.value = true
}

const handleSubmitProduct = async () => {
  await productFormRef.value?.validate()
  submitting.value = true
  try {
    await request.post('/admin/seckill/product', productForm)
    ElMessage.success('添加成功')
    addProductDialogVisible.value = false
    if (currentSession.value) {
      await fetchProductList(currentSession.value.id)
    }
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
</style>
