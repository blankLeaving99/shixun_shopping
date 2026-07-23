<template>
  <div class="brand-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>品牌管理</span>
          <el-button type="primary" @click="handleAdd">新增品牌</el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="品牌名称" width="150" />
        <el-table-column prop="firstLetter" label="首字母" width="80" />
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="primary" link @click="handleBindCategory(row)">关联分类</el-button>
            <el-popconfirm title="确定删除吗？" @confirm="handleDelete(row)">
              <template #reference>
                <el-button type="danger" link>删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑品牌弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form :model="form" ref="formRef" label-width="80px">
        <el-form-item label="品牌名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="Logo"><el-input v-model="form.logo" placeholder="请输入Logo URL" /></el-form-item>
        <el-form-item label="首字母"><el-input v-model="form.firstLetter" maxlength="1" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 关联分类弹窗 -->
    <el-dialog v-model="categoryDialogVisible" title="关联分类" width="500px">
      <el-tree
        ref="treeRef"
        :data="categoryOptions"
        :props="{ label: 'name', children: 'children' }"
        show-checkbox
        node-key="id"
        :default-checked-keys="checkedCategoryIds"
      />
      <template #footer>
        <el-button @click="categoryDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveCategory">确定</el-button>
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
const categoryDialogVisible = ref(false)
const formRef = ref()
const treeRef = ref()
const categoryOptions = ref<any[]>([])
const checkedCategoryIds = ref<number[]>([])
const currentBrandId = ref(0)

const form = reactive({
  id: undefined as number | undefined,
  name: '',
  logo: '',
  firstLetter: '',
  sort: 0,
  status: 1
})

const dialogTitle = computed(() => form.id ? '编辑品牌' : '新增品牌')

const fetchList = async () => {
  loading.value = true
  try {
    const res: any = await request.get('/admin/brand/page', { params: { page: 1, pageSize: 50 } })
    tableData.value = res.data.list
  } finally {
    loading.value = false
  }
}

const fetchCategories = async () => {
  const res: any = await request.get('/admin/category/tree')
  categoryOptions.value = res.data || []
}

const handleAdd = () => {
  Object.assign(form, { id: undefined, name: '', logo: '', firstLetter: '', sort: 0, status: 1 })
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleDelete = async (row: any) => {
  await request.delete(`/admin/brand/${row.id}`)
  ElMessage.success('删除成功')
  fetchList()
}

const handleSubmit = async () => {
  if (form.id) {
    await request.put(`/admin/brand/${form.id}`, form)
  } else {
    await request.post('/admin/brand', form)
  }
  ElMessage.success('操作成功')
  dialogVisible.value = false
  fetchList()
}

const handleBindCategory = async (row: any) => {
  currentBrandId.value = row.id
  await fetchCategories()
  const res: any = await request.get(`/admin/brand/${row.id}/categories`)
  checkedCategoryIds.value = res.data || []
  categoryDialogVisible.value = true
}

const handleSaveCategory = async () => {
  const checkedKeys = treeRef.value.getCheckedKeys()
  const halfCheckedKeys = treeRef.value.getHalfCheckedKeys()
  const allKeys = [...checkedKeys, ...halfCheckedKeys]
  await request.post(`/admin/brand/${currentBrandId.value}/categories`, allKeys)
  ElMessage.success('关联成功')
  categoryDialogVisible.value = false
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
