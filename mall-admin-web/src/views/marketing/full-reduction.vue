<template>
  <div class="full-reduction-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>满减管理</span>
          <el-button type="primary" @click="handleAdd">新增满减</el-button>
        </div>
      </template>
      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="活动名称" width="150" />
        <el-table-column label="类型" width="100">
          <template #default="{ row }">{{ row.scope === 1 ? '全场' : '分类' }}</template>
        </el-table-column>
        <el-table-column label="规则" min-width="200">
          <template #default="{ row }">
            <el-tag v-for="(rule, i) in parseRules(row.rules)" :key="i" size="small" style="margin: 2px">
              满{{ rule.full }}减{{ rule.reduce }}
            </el-tag>
          </template>
        </el-table-column>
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
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="form" ref="formRef" label-width="100px">
        <el-form-item label="活动名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="适用范围">
          <el-radio-group v-model="form.scope"><el-radio :value="1">全场</el-radio><el-radio :value="2">分类</el-radio></el-radio-group>
        </el-form-item>
        <el-form-item label="满减规则">
          <div v-for="(rule, i) in form.rulesList" :key="i" style="display: flex; gap: 8px; margin-bottom: 8px">
            <el-input-number v-model="rule.full" :min="0" placeholder="满" size="small" />
            <span>减</span>
            <el-input-number v-model="rule.reduce" :min="0" placeholder="减" size="small" />
            <el-button type="danger" link @click="form.rulesList.splice(i, 1)">删除</el-button>
          </div>
          <el-button size="small" @click="form.rulesList.push({ full: 0, reduce: 0 })">添加规则</el-button>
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
const loading = ref(false); const tableData = ref<any[]>([]); const dialogVisible = ref(false); const formRef = ref()
const form = reactive({ id: undefined as any, name: '', scope: 1, rulesList: [{ full: 200, reduce: 30 }], status: 1 })
const dialogTitle = computed(() => form.id ? '编辑满减' : '新增满减')
const parseRules = (rules: string) => { try { return JSON.parse(rules) } catch { return [] } }
const fetchList = async () => { loading.value = true; try { const res: any = await request.get('/admin/full-reduction/page', { params: { page: 1, pageSize: 50 } }); tableData.value = res.data.list } finally { loading.value = false } }
const handleAdd = () => { Object.assign(form, { id: undefined, name: '', scope: 1, rulesList: [{ full: 200, reduce: 30 }], status: 1 }); dialogVisible.value = true }
const handleEdit = (row: any) => { Object.assign(form, { ...row, rulesList: parseRules(row.rules) }); dialogVisible.value = true }
const handleDelete = async (row: any) => { await request.delete(`/admin/full-reduction/${row.id}`); ElMessage.success('删除成功'); fetchList() }
const handleSubmit = async () => {
  const data = { ...form, rules: JSON.stringify(form.rulesList) }
  if (form.id) { await request.put(`/admin/full-reduction/${form.id}`, data) } else { await request.post('/admin/full-reduction', data) }
  ElMessage.success('操作成功'); dialogVisible.value = false; fetchList()
}
onMounted(() => fetchList())
</script>
