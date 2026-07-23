<template>
  <div class="category-attr-manage">
    <el-card>
      <template #header><span>分类属性管理</span></template>
      <el-form inline>
        <el-form-item label="选择分类">
          <el-cascader v-model="selectedCategory" :options="categoryOptions" :props="{ value: 'id', label: 'name', children: 'children' }" @change="fetchAttributes" />
        </el-form-item>
        <el-form-item><el-button type="primary" @click="handleAdd">新增属性</el-button></el-form-item>
      </el-form>
      <el-table :data="attributes" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="attrName" label="属性名称" width="150" />
        <el-table-column prop="attrValues" label="可选值" min-width="200">
          <template #default="{ row }">
            <el-tag v-for="val in parseValues(row.attrValues)" :key="val" size="small" style="margin: 2px">{{ val }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-popconfirm title="确定删除？" @confirm="handleDelete(row)">
              <template #reference><el-button type="danger" link>删除</el-button></template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form :model="form" ref="formRef" label-width="100px">
        <el-form-item label="属性名称"><el-input v-model="form.attrName" /></el-form-item>
        <el-form-item label="可选值"><el-input v-model="form.attrValues" placeholder="逗号分隔，如：红色,蓝色,黑色" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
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
const selectedCategory = ref<any>(null)
const categoryOptions = ref<any[]>([])
const attributes = ref<any[]>([])
const loading = ref(false)
const dialogVisible = ref(false)
const formRef = ref()
const form = reactive({ id: undefined as any, categoryId: 0, attrName: '', attrValues: '', sort: 0 })
const dialogTitle = computed(() => form.id ? '编辑属性' : '新增属性')
const parseValues = (val: string) => { try { return val ? val.replace(/[\[\]"]/g, '').split(',') : [] } catch { return [] } }
const fetchCategories = async () => { const res: any = await request.get('/admin/category/tree'); categoryOptions.value = res.data || [] }
const fetchAttributes = async () => {
  if (!selectedCategory.value) return
  loading.value = true
  try { const res: any = await request.get('/admin/category-attribute/list', { params: { categoryId: selectedCategory.value[selectedCategory.value.length - 1] } }); attributes.value = res.data || [] } finally { loading.value = false }
}
const handleAdd = () => {
  if (!selectedCategory.value) { ElMessage.warning('请先选择分类'); return }
  Object.assign(form, { id: undefined, categoryId: selectedCategory.value[selectedCategory.value.length - 1], attrName: '', attrValues: '', sort: 0 })
  dialogVisible.value = true
}
const handleEdit = (row: any) => { Object.assign(form, { ...row, attrValues: row.attrValues?.replace(/[\[\]"]/g, '') || '' }); dialogVisible.value = true }
const handleDelete = async (row: any) => { await request.delete(`/admin/category-attribute/${row.id}`); ElMessage.success('删除成功'); fetchAttributes() }
const handleSubmit = async () => {
  form.attrValues = JSON.stringify(form.attrValues.split(',').map((v: string) => v.trim()))
  if (form.id) { await request.put(`/admin/category-attribute/${form.id}`, form) } else { await request.post('/admin/category-attribute', form) }
  ElMessage.success('操作成功'); dialogVisible.value = false; fetchAttributes()
}
onMounted(() => fetchCategories())
</script>
