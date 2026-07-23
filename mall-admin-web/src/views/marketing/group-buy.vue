<template>
  <div class="group-buy-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>拼团管理</span>
          <el-button type="primary" @click="handleAdd">新增拼团</el-button>
        </div>
      </template>
      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="活动名称" width="150" />
        <el-table-column prop="groupPrice" label="拼团价" width="100" />
        <el-table-column prop="groupCount" label="成团人数" width="100" />
        <el-table-column prop="timeLimit" label="时限(小时)" width="100" />
        <el-table-column prop="currentGroups" label="当前团数" width="100" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '停用' }}</el-tag>
          </template>
        </el-table-column>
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
        <el-form-item label="活动名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="SPU ID"><el-input-number v-model="form.spuId" :min="1" /></el-form-item>
        <el-form-item label="SKU ID"><el-input-number v-model="form.skuId" :min="1" /></el-form-item>
        <el-form-item label="拼团价"><el-input-number v-model="form.groupPrice" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="成团人数"><el-input-number v-model="form.groupCount" :min="2" :max="10" /></el-form-item>
        <el-form-item label="时限(小时)"><el-input-number v-model="form.timeLimit" :min="1" :max="72" /></el-form-item>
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
const loading = ref(false); const tableData = ref<any[]>([]); const dialogVisible = ref(false); const formRef = ref()
const form = reactive({ id: undefined as any, name: '', spuId: 1, skuId: 1, groupPrice: 99, groupCount: 2, timeLimit: 24, status: 1 })
const dialogTitle = computed(() => form.id ? '编辑拼团' : '新增拼团')
const fetchList = async () => { loading.value = true; try { const res: any = await request.get('/admin/group-buy/page', { params: { page: 1, pageSize: 50 } }); tableData.value = res.data.list } finally { loading.value = false } }
const handleAdd = () => { Object.assign(form, { id: undefined, name: '', spuId: 1, skuId: 1, groupPrice: 99, groupCount: 2, timeLimit: 24, status: 1 }); dialogVisible.value = true }
const handleEdit = (row: any) => { Object.assign(form, row); dialogVisible.value = true }
const handleDelete = async (row: any) => { await request.delete(`/admin/group-buy/${row.id}`); ElMessage.success('删除成功'); fetchList() }
const handleSubmit = async () => {
  if (form.id) { await request.put(`/admin/group-buy/${form.id}`, form) } else { await request.post('/admin/group-buy', form) }
  ElMessage.success('操作成功'); dialogVisible.value = false; fetchList()
}
onMounted(() => fetchList())
</script>
