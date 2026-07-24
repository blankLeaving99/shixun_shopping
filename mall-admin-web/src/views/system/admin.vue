<template>
  <div class="admin-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>管理员管理</span>
          <el-button type="primary" @click="handleAdd">新增管理员</el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="realName" label="真实姓名" width="120" />
        <el-table-column prop="phone" label="手机号" width="120" />
        <el-table-column prop="email" label="邮箱" width="180" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="warning" link @click="handleAssignRoles(row)">分配角色</el-button>
            <el-popconfirm title="确定删除吗？" @confirm="handleDelete(row)">
              <template #reference>
                <el-button type="danger" link>删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" :disabled="!!form.id" />
        </el-form-item>
        <el-form-item v-if="!form.id" label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="form.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 分配角色弹窗 -->
    <el-dialog v-model="roleDialogVisible" :title="`分配角色 - ${currentAdmin?.username || ''}`" width="500px">
      <el-checkbox-group v-model="selectedRoleIds">
        <div v-for="role in allRoles" :key="role.id" style="margin-bottom: 10px;">
          <el-checkbox :value="role.id" :label="role.name">
            <span>{{ role.name }}</span>
            <el-tag size="small" style="margin-left: 8px;">{{ role.code }}</el-tag>
            <span v-if="role.remark" style="margin-left: 8px; color: #999; font-size: 12px;">{{ role.remark }}</span>
          </el-checkbox>
        </div>
      </el-checkbox-group>
      <div v-if="allRoles.length === 0" style="text-align: center; color: #999; padding: 20px;">
        暂无可用角色
      </div>
      <template #footer>
        <el-button @click="roleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveRoles">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  getAdminList, addAdmin, updateAdmin, deleteAdmin,
  getAdminRoles, assignAdminRoles, getAllRoles
} from '@/api/system'

const loading = ref(false)
const tableData = ref<any[]>([])
const dialogVisible = ref(false)
const formRef = ref()

const form = reactive({
  id: undefined as number | undefined,
  username: '',
  password: '',
  realName: '',
  phone: '',
  email: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }]
}

const dialogTitle = computed(() => form.id ? '编辑管理员' : '新增管理员')

// 角色分配相关
const roleDialogVisible = ref(false)
const currentAdmin = ref<any>(null)
const allRoles = ref<any[]>([])
const selectedRoleIds = ref<number[]>([])

const fetchList = async () => {
  loading.value = true
  try {
    const res: any = await getAdminList({ page: 1, pageSize: 50 })
    tableData.value = res.data.list
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  Object.assign(form, { id: undefined, username: '', password: '', realName: '', phone: '', email: '' })
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  Object.assign(form, { ...row, password: '' })
  dialogVisible.value = true
}

const handleDelete = async (row: any) => {
  await deleteAdmin(row.id)
  ElMessage.success('删除成功')
  fetchList()
}

const handleSubmit = async () => {
  await formRef.value?.validate()
  if (form.id) {
    await updateAdmin(form.id, form)
  } else {
    await addAdmin(form)
  }
  ElMessage.success('操作成功')
  dialogVisible.value = false
  fetchList()
}

const handleAssignRoles = async (row: any) => {
  currentAdmin.value = row
  selectedRoleIds.value = []
  roleDialogVisible.value = true

  // Load all roles
  try {
    const rolesRes: any = await getAllRoles()
    allRoles.value = rolesRes.data || []
  } catch (error) {
    console.error(error)
    allRoles.value = []
  }

  // Load current admin's roles
  try {
    const rolesRes: any = await getAdminRoles(row.id)
    selectedRoleIds.value = rolesRes.data || []
  } catch (error) {
    console.error(error)
  }
}

const handleSaveRoles = async () => {
  if (!currentAdmin.value) return
  try {
    await assignAdminRoles(currentAdmin.value.id, selectedRoleIds.value)
    ElMessage.success('角色分配成功')
    roleDialogVisible.value = false
  } catch (error) {
    ElMessage.error('角色分配失败')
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
