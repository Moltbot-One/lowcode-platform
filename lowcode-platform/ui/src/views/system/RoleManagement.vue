<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Edit, Delete } from '@element-plus/icons-vue'
import type { Role, Menu } from '@/types'
import { getRoleList, createRole, updateRole, deleteRole, getMenuTree } from '@/api/system'

const loading = ref(false)
const roles = ref<Role[]>([])
const total = ref(0)

const searchForm = reactive({
  name: '',
  page: 1,
  pageSize: 20,
})

const dialogVisible = ref(false)
const dialogTitle = ref('创建角色')
const formRef = ref()
const submitLoading = ref(false)

const roleForm = reactive<Partial<Role>>({
  id: '',
  name: '',
  code: '',
  description: '',
  menuIds: [],
  status: 1,
})

const formRules = {
  name: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入角色编码', trigger: 'blur' }],
}

const menuTree = ref<Menu[]>([])
const menuTreeRef = ref()
const permDialogVisible = ref(false)
const permForm = reactive({ roleId: '', menuIds: [] as string[] })

const mockMenuTree: Menu[] = [
  {
    id: '1', parentId: '', name: '工作台', code: 'dashboard', type: 'menu', path: '/dashboard',
    component: '', icon: 'Odometer', sort: 1, visible: true, status: 1,
    children: [],
  },
  {
    id: '2', parentId: '', name: '应用管理', code: 'application', type: 'menu', path: '/applications',
    component: '', icon: 'Grid', sort: 2, visible: true, status: 1,
    children: [
      { id: '2-1', parentId: '2', name: '创建应用', code: 'application:create', type: 'button', path: '', component: '', icon: '', sort: 1, visible: true, status: 1 },
      { id: '2-2', parentId: '2', name: '删除应用', code: 'application:delete', type: 'button', path: '', component: '', icon: '', sort: 2, visible: true, status: 1 },
    ],
  },
  {
    id: '3', parentId: '', name: '数据模型', code: 'data-model', type: 'menu', path: '/data-models',
    component: '', icon: 'Coin', sort: 3, visible: true, status: 1,
    children: [],
  },
  {
    id: '4', parentId: '', name: '表单设计', code: 'form-designer', type: 'menu', path: '/form-designer',
    component: '', icon: 'Document', sort: 4, visible: true, status: 1,
    children: [],
  },
  {
    id: '5', parentId: '', name: '流程设计', code: 'process-designer', type: 'menu', path: '/process-designer',
    component: '', icon: 'Share', sort: 5, visible: true, status: 1,
    children: [],
  },
  {
    id: '6', parentId: '', name: '报表中心', code: 'report', type: 'menu', path: '/reports',
    component: '', icon: 'DataAnalysis', sort: 6, visible: true, status: 1,
    children: [],
  },
  {
    id: '7', parentId: '', name: '系统管理', code: 'system', type: 'directory', path: '/system',
    component: '', icon: 'Setting', sort: 7, visible: true, status: 1,
    children: [
      { id: '7-1', parentId: '7', name: '用户管理', code: 'system:user', type: 'menu', path: '/system/users', component: '', icon: 'User', sort: 1, visible: true, status: 1 },
      { id: '7-2', parentId: '7', name: '角色管理', code: 'system:role', type: 'menu', path: '/system/roles', component: '', icon: 'UserFilled', sort: 2, visible: true, status: 1 },
      { id: '7-3', parentId: '7', name: '菜单管理', code: 'system:menu', type: 'menu', path: '/system/menus', component: '', icon: 'Menu', sort: 3, visible: true, status: 1 },
      { id: '7-4', parentId: '7', name: '租户管理', code: 'system:tenant', type: 'menu', path: '/system/tenants', component: '', icon: 'OfficeBuilding', sort: 4, visible: true, status: 1 },
    ],
  },
]

async function loadData() {
  loading.value = true
  try {
    const res = await getRoleList(searchForm)
    roles.value = res.data.list
    total.value = res.data.total
  } catch {
    roles.value = []
  } finally {
    loading.value = false
  }
}

async function loadMenuTree() {
  try {
    const res = await getMenuTree()
    menuTree.value = res.data
  } catch {
    menuTree.value = mockMenuTree
  }
}

function handleSearch() {
  searchForm.page = 1
  loadData()
}

function handleReset() {
  searchForm.name = ''
  searchForm.page = 1
  loadData()
}

function handleCreate() {
  dialogTitle.value = '创建角色'
  Object.assign(roleForm, { id: '', name: '', code: '', description: '', menuIds: [], status: 1 })
  dialogVisible.value = true
}

function handleEdit(row: Role) {
  dialogTitle.value = '编辑角色'
  Object.assign(roleForm, { ...row })
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitLoading.value = true
  try {
    if (roleForm.id) {
      await updateRole(roleForm.id, roleForm)
      ElMessage.success('更新成功')
    } else {
      await createRole(roleForm)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitLoading.value = false
  }
}

async function handleDelete(row: Role) {
  await ElMessageBox.confirm(`确定要删除角色"${row.name}"吗？`, '删除确认', { type: 'warning' })
  await deleteRole(row.id)
  ElMessage.success('删除成功')
  loadData()
}

function handlePermission(row: Role) {
  permForm.roleId = row.id
  permForm.menuIds = row.menuIds || []
  permDialogVisible.value = true
  loadMenuTree()
}

async function handlePermSubmit() {
  const checkedKeys = menuTreeRef.value?.getCheckedKeys() || []
  const halfCheckedKeys = menuTreeRef.value?.getHalfCheckedKeys() || []
  const menuIds = [...checkedKeys, ...halfCheckedKeys]
  await updateRole(permForm.roleId, { menuIds } as Partial<Role>)
  ElMessage.success('权限分配成功')
  permDialogVisible.value = false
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
        <el-form-item label="角色名称">
          <el-input v-model="searchForm.name" placeholder="请输入角色名称" clearable :prefix-icon="Search" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="table-container">
      <div class="table-header">
        <span class="table-title">角色列表</span>
        <el-button type="primary" :icon="Plus" @click="handleCreate">创建角色</el-button>
      </div>

      <el-table :data="roles" v-loading="loading" stripe border style="width: 100%">
        <el-table-column prop="name" label="角色名称" width="160" />
        <el-table-column prop="code" label="角色编码" width="160" />
        <el-table-column prop="description" label="描述" min-width="200" />
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column label="操作" fixed="right" width="220">
          <template #default="{ row }">
            <el-button type="primary" :icon="Edit" size="small" text @click="handleEdit(row)">编辑</el-button>
            <el-button type="warning" size="small" text @click="handlePermission(row)">权限</el-button>
            <el-button type="danger" :icon="Delete" size="small" text @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="searchForm.page"
          :page-size="searchForm.pageSize"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="() => loadData()"
        />
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="520px" destroy-on-close>
      <el-form ref="formRef" :model="roleForm" :rules="formRules" label-width="80px">
        <el-form-item label="角色名称" prop="name">
          <el-input v-model="roleForm.name" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="角色编码" prop="code">
          <el-input v-model="roleForm.code" placeholder="请输入角色编码" :disabled="!!roleForm.id" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="roleForm.description" type="textarea" :rows="3" placeholder="请输入描述" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="roleForm.status">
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

    <el-dialog v-model="permDialogVisible" title="权限分配" width="480px" destroy-on-close>
      <el-tree
        ref="menuTreeRef"
        :data="menuTree"
        :props="{ label: 'name', children: 'children' }"
        node-key="id"
        show-checkbox
        default-expand-all
        :default-checked-keys="permForm.menuIds"
      />
      <template #footer>
        <el-button @click="permDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handlePermSubmit">确定</el-button>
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
