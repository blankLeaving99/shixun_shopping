<template>
  <div class="category-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>分类管理</span>
          <el-button type="primary" @click="handleAdd">新增分类</el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" border row-key="id" default-expand-all>
        <el-table-column prop="name" label="分类名称" min-width="200" />
        <el-table-column prop="level" label="级别" width="80">
          <template #default="{ row }">
            <el-tag>{{ row.level }}级</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '正常' : '禁用' }}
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
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getCategoryTree } from '@/api/product'

const loading = ref(false)
const tableData = ref<any[]>([])

const fetchList = async () => {
  loading.value = true
  try {
    const res: any = await getCategoryTree()
    tableData.value = res.data
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  ElMessage.info('新增分类功能开发中')
}

const handleEdit = (row: any) => {
  ElMessage.info('编辑分类功能开发中')
}

const handleDelete = (row: any) => {
  ElMessage.info('删除分类功能开发中')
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
