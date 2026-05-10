<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Edit, Delete, Key } from '@element-plus/icons-vue'
import type { UserInfo } from '@/types'
import { getUserList, createUser, updateUser, deleteUser, resetPassword, assignRoles } from '@/api/system'

const loading = ref(false)
const users = ref<UserInfo[]>([])
const total = ref(0)

const searchForm = reactive({
  username: '',
  nickname: '',
  status: undefined as number | undefined,
  page: 1,
  pageSize: 20,
})

const dialogVisible = ref(false)
const dialogTitle = ref('创建用户')
const formRef = ref()
const submitLoading = ref(false)

const userForm = reactive<Partial<UserInfo> & { password?: string }>({
  id: '',
  username: '',
  nickname: '',
  email: '',
  phone: '',
  status: 1,
  password: '',
})

const formRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}

const roleDialogVisible = ref(false)
const roleForm = reactive({ userId: '', roleIds: [] as string[] })
const roleOptions = ref([
  { id: '1', name: '超级管理员' },
  { id: '2', name: '系统管理员' },
  { id: '3', name: '普通用户' },
  { id: '4', name: '访客' },
])

async function loadData() {
  loading.value = true
  try {
    const res = await getUserList(searchForm)
    users.value = res.data.list
    total.value = res.data.total
  } catch {
    users.value = []
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  searchForm.page = 1
  loadData()
}

function handleReset() {
  searchForm.username = ''
  searchForm.nickname = ''
  searchForm.status = undefined
  searchForm.page = 1
  loadData()
}

function handleCreate() {
  dialogTitle.value = '创建用户'
  Object.assign(userForm, { id: '', username: '', nickname: '', email: '', phone: '', status: 1, password: '' })
  dialogVisible.value = true
}

function handleEdit(row: UserInfo) {
  dialogTitle.value = '编辑用户'
  Object.assign(userForm, { ...row, password: '' })
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitLoading.value = true
  try {
    if (userForm.id) {
      await updateUser(userForm.id, userForm)
      ElMessage.success('更新成功')
    } else {
      await createUser(userForm)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitLoading.value = false
  }
}

async function handleDelete(row: UserInfo) {
  await ElMessageBox.confirm(`确定要删除用户"${row.username}"吗？`, '删除确认', { type: 'warning' })
  await deleteUser(row.id)
  ElMessage.success('删除成功')
  loadData()
}

async function handleResetPassword(row: UserInfo) {
  await ElMessageBox.confirm(`确定要重置用户"${row.username}"的密码吗？`, '重置密码', { type: 'warning' })
  await resetPassword(row.id, '123456')
  ElMessage.success('密码已重置为 123456')
}

function handleAssignRoles(row: UserInfo) {
  roleForm.userId = row.id
  roleForm.roleIds = []
  roleDialogVisible.value = true
}

async function handleRoleSubmit() {
  await assignRoles(roleForm.userId, roleForm.roleIds)
  ElMessage.success('角色分配成功')
  roleDialogVisible.value = false
}

function handlePageChange(page: number) {
  searchForm.page = page
  loadData()
}

onMounted(() => {
  loadData()
})
</script>

<template>
  <div class="page-container">
    <div class="search-bar">
      <el-form :model="searchForm" inline>
        <el-form-item label="用户名">
          <el-input v-model="searchForm.username" placeholder="请输入用户名" clearable :prefix-icon="Search" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="searchForm.nickname" placeholder="请输入昵称" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width: 120px">
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="table-container">
      <div class="table-header">
        <span class="table-title">用户列表</span>
        <el-button type="primary" :icon="Plus" @click="handleCreate">创建用户</el-button>
      </div>

      <el-table :data="users" v-loading="loading" stripe border style="width: 100%">
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="nickname" label="昵称" width="120" />
        <el-table-column prop="email" label="邮箱" width="180" />
        <el-table-column prop="phone" label="手机号" width="140" />
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column label="操作" fixed="right" width="280">
          <template #default="{ row }">
            <el-button type="primary" :icon="Edit" size="small" text @click="handleEdit(row)">编辑</el-button>
            <el-button :icon="Key" size="small" text @click="handleAssignRoles(row)">角色</el-button>
            <el-button :icon="Key" size="small" text @click="handleResetPassword(row)">重置密码</el-button>
            <el-button type="danger" :icon="Delete" size="small" text @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="searchForm.page"
          :page-size="searchForm.pageSize"
          :total="total"
          layout="total, sizes, prev, pager, next"
          @current-change="handlePageChange"
        />
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="520px" destroy-on-close>
      <el-form ref="formRef" :model="userForm" :rules="formRules" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="userForm.username" placeholder="请输入用户名" :disabled="!!userForm.id" />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="userForm.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item v-if="!userForm.id" label="密码" prop="password">
          <el-input v-model="userForm.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="userForm.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="userForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="userForm.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="roleDialogVisible" title="分配角色" width="480px" destroy-on-close>
      <el-checkbox-group v-model="roleForm.roleIds">
        <el-checkbox v-for="role in roleOptions" :key="role.id" :value="role.id" :label="role.id">
          {{ role.name }}
        </el-checkbox>
      </el-checkbox-group>
      <template #footer>
        <el-button @click="roleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleRoleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style lang="scss" scoped>
.table-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;

  .table-title {
    font-size: 16px;
    font-weight: 600;
    color: #303133;
  }
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
