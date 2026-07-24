<template>
  <div class="sensitive-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>敏感词管理</span>
          <el-button type="primary" @click="handleAdd">新增敏感词</el-button>
        </div>
      </template>
      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="word" label="敏感词" width="150" />
        <el-table-column label="级别" width="100">
          <template #default="{ row }">
            <el-tag :type="(['success', 'warning', 'danger'] as const)[row.level - 1]">{{ ['低', '中', '高'][row.level - 1] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-popconfirm title="确定删除？" @confirm="handleDelete(row)">
              <template #reference><el-button type="danger" link>删除</el-button></template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    <el-dialog v-model="dialogVisible" title="新增敏感词" width="400px">
      <el-form :model="form" ref="formRef" label-width="80px">
        <el-form-item label="敏感词"><el-input v-model="form.word" placeholder="请输入敏感词" /></el-form-item>
        <el-form-item label="级别">
          <el-select v-model="form.level">
            <el-option label="低" :value="1" /><el-option label="中" :value="2" /><el-option label="高" :value="3" />
          </el-select>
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'
const loading = ref(false); const tableData = ref<any[]>([]); const dialogVisible = ref(false); const formRef = ref()
const form = reactive({ word: '', level: 2, status: 1 })
const fetchList = async () => { loading.value = true; try { const res: any = await request.get('/admin/sensitive-word/page', { params: { page: 1, pageSize: 50 } }); tableData.value = res.data.list } finally { loading.value = false } }
const handleAdd = () => { form.word = ''; form.level = 2; dialogVisible.value = true }
const handleDelete = async (row: any) => { await request.delete(`/admin/sensitive-word/${row.id}`); ElMessage.success('删除成功'); fetchList() }
const handleSubmit = async () => { await request.post('/admin/sensitive-word', form); ElMessage.success('添加成功'); dialogVisible.value = false; fetchList() }
onMounted(() => fetchList())
</script>
