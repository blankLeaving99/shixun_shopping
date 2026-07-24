<template>
  <div class="points-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>积分管理</span>
        </div>
      </template>

      <el-tabs v-model="activeTab" @tab-change="onTabChange">
        <el-tab-pane label="积分规则" name="rules">
          <el-table :data="rulesList" v-loading="loading" border>
            <el-table-column prop="name" label="规则名称" min-width="150" />
            <el-table-column prop="points" label="积分值" width="100" />
            <el-table-column prop="description" label="描述" min-width="200" />
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'danger'">
                  {{ row.status === 1 ? '启用' : '禁用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link @click="handleEditRule(row)">编辑</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="积分流水" name="records">
          <el-table :data="recordsList" v-loading="loading" border>
            <el-table-column prop="userId" label="用户ID" width="100" />
            <el-table-column prop="nickname" label="用户昵称" width="120" />
            <el-table-column prop="type" label="类型" width="100">
              <template #default="{ row }">
                <el-tag :type="row.points > 0 ? 'success' : 'danger'">
                  {{ row.points > 0 ? '收入' : '支出' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="points" label="积分" width="100" />
            <el-table-column prop="description" label="描述" min-width="200" />
            <el-table-column prop="createTime" label="时间" width="170" />
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import request from '@/utils/request'

const activeTab = ref('rules')
const loading = ref(false)
const rulesList = ref<any[]>([])
const recordsList = ref<any[]>([])

const fetchRules = async () => {
  loading.value = true
  try {
    const res: any = await request.get('/admin/points/rules')
    rulesList.value = res.data || []
  } finally {
    loading.value = false
  }
}

const fetchRecords = async () => {
  loading.value = true
  try {
    const res: any = await request.get('/admin/points/records')
    recordsList.value = res.data || []
  } finally {
    loading.value = false
  }
}

const onTabChange = () => {
  if (activeTab.value === 'rules') fetchRules()
  else fetchRecords()
}

const handleEditRule = (row: any) => {
  // TODO: 编辑规则弹窗
}

onMounted(() => {
  fetchRules()
})
</script>

<style lang="scss" scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
