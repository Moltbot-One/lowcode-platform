<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Edit, Delete } from '@element-plus/icons-vue'
import type { Menu } from '@/types'
import { getMenuTree, createMenu, updateMenu, deleteMenu } from '@/api/system'

const loading = ref(false)
const menuData = ref<Menu[]>([])

const mockMenuData: Menu[] = [
  { id: '1', parentId: '', name: '工作台', code: 'dashboard', type: 'menu', path: '/dashboard', component: 'dashboard/DashboardView', icon: 'Odometer', sort: 1, visible: true, status: 1, children: [] },
  { id: '2', parentId: '', name: '应用管理', code: 'application', type: 'menu', path: '/applications', component: 'application/ApplicationList', icon: 'Grid', sort: 2, visible: true, status: 1, children: [
    { id: '2-1', parentId: '2', name: '创建应用', code: 'application:create', type: 'button', path: '', component: '', icon: '', sort: 1, visible: true, status: 1, children: [] },
    { id: '2-2', parentId: '2', name: '删除应用', code: 'application:delete', type: 'button', path: '', component: '', icon: '', sort: 2, visible: true, status: 1, children: [] },
  ] },
  { id: '3', parentId: '', name: '数据模型', code: 'data-model', type: 'menu', path: '/data-models', component: 'datamodel/DataModelList', icon: 'Coin', sort: 3, visible: true, status: 1, children: [] },
  { id: '4', parentId: '', name: '表单设计', code: 'form-designer', type: 'menu', path: '/form-designer', component: 'formdesigner/FormDesigner', icon: 'Document', sort: 4, visible: true, status: 1, children: [] },
  { id: '5', parentId: '', name: '流程设计', code: 'process-designer', type: 'menu', path: '/process-designer', component: 'process/ProcessDesigner', icon: 'Share', sort: 5, visible: true, status: 1, children: [] },
  { id: '6', parentId: '', name: '报表中心', code: 'report', type: 'menu', path: '/reports', component: 'report/ReportCenter', icon: 'DataAnalysis', sort: 6, visible: true, status: 1, children: [] },
  { id: '7', parentId: '', name: '系统管理', code: 'system', type: 'directory', path: '/system', component: '', icon: 'Setting', sort: 7, visible: true, status: 1, children: [
    { id: '7-1', parentId: '7', name: '用户管理', code: 'system:user', type: 'menu', path: '/system/users', component: 'system/UserManagement', icon: 'User', sort: 1, visible: true, status: 1, children: [] },
    { id: '7-2', parentId: '7', name: '角色管理', code: 'system:role', type: 'menu', path: '/system/roles', component: 'system/RoleManagement', icon: 'UserFilled', sort: 2, visible: true, status: 1, children: [] },
    { id: '7-3', parentId: '7', name: '菜单管理', code: 'system:menu', type: 'menu', path: '/system/menus', component: 'system/MenuManagement', icon: 'Menu', sort: 3, visible: true, status: 1, children: [] },
    { id: '7-4', parentId: '7', name: '租户管理', code: 'system:tenant', type: 'menu', path: '/system/tenants', component: 'system/TenantManagement', icon: 'OfficeBuilding', sort: 4, visible: true, status: 1, children: [] },
  ] },
]

const dialogVisible = ref(false)
const dialogTitle = ref('创建菜单')
const formRef = ref()
const submitLoading = ref(false)

const menuForm = reactive<Partial<Menu>>({
  id: '',
  parentId: '',
  name: '',
  code: '',
  type: 'menu',
  path: '',
  component: '',
  icon: '',
  sort: 0,
  visible: true,
  status: 1,
})

const formRules = {
  name: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入菜单编码', trigger: 'blur' }],
  type: [{ required: true, message: '请选择菜单类型', trigger: 'change' }],
}

const menuTypeOptions = [
  { label: '目录', value: 'directory' },
  { label: '菜单', value: 'menu' },
  { label: '按钮', value: 'button' },
]

const iconOptions = ['Odometer', 'Grid', 'Coin', 'Document', 'Share', 'DataAnalysis', 'Setting', 'User', 'UserFilled', 'Menu', 'OfficeBuilding']

async function loadData() {
  loading.value = true
  try {
    const res = await getMenuTree()
    menuData.value = res.data
  } catch {
    menuData.value = mockMenuData
  } finally {
    loading.value = false
  }
}

function handleCreate(parentId = '') {
  dialogTitle.value = '创建菜单'
  Object.assign(menuForm, { id: '', parentId, name: '', code: '', type: 'menu', path: '', component: '', icon: '', sort: 0, visible: true, status: 1 })
  dialogVisible.value = true
}

function handleEdit(row: Menu) {
  dialogTitle.value = '编辑菜单'
  Object.assign(menuForm, { ...row })
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitLoading.value = true
  try {
    if (menuForm.id) {
      await updateMenu(menuForm.id, menuForm)
      ElMessage.success('更新成功')
    } else {
      await createMenu(menuForm)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitLoading.value = false
  }
}

async function handleDelete(row: Menu) {
  await ElMessageBox.confirm(`确定要删除菜单"${row.name}"吗？`, '删除确认', { type: 'warning' })
  await deleteMenu(row.id)
  ElMessage.success('删除成功')
  loadData()
}

const typeMap: Record<string, { label: string; type: string }> = {
  directory: { label: '目录', type: '' },
  menu: { label: '菜单', type: 'success' },
  button: { label: '按钮', type: 'warning' },
}

onMounted(() => {
  loadData()
})
</script>

<template>
  <div class="page-container">
    <div class="table-container">
      <div class="table-header">
        <span class="table-title">菜单管理</span>
        <el-button type="primary" :icon="Plus" @click="handleCreate()">创建菜单</el-button>
      </div>

      <el-table
        :data="menuData"
        v-loading="loading"
        row-key="id"
        :tree-props="{ children: 'children' }"
        border
        default-expand-all
        style="width: 100%"
      >
        <el-table-column prop="name" label="菜单名称" width="200" />
        <el-table-column prop="icon" label="图标" width="80" align="center">
          <template #default="{ row }">
            <el-icon v-if="row.icon"><component :is="row.icon" /></el-icon>
          </template>
        </el-table-column>
        <el-table-column label="类型" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="(typeMap[row.type]?.type as any)" size="small">
              {{ typeMap[row.type]?.label }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="code" label="编码" width="160" />
        <el-table-column prop="path" label="路由路径" width="180" />
        <el-table-column prop="component" label="组件路径" width="200" />
        <el-table-column prop="sort" label="排序" width="70" align="center" />
        <el-table-column label="可见" width="70" align="center">
          <template #default="{ row }">
            <el-icon v-if="row.visible" color="#67c23a"><Check /></el-icon>
            <el-icon v-else color="#f56c6c"><Close /></el-icon>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="220">
          <template #default="{ row }">
            <el-button v-if="row.type !== 'button'" type="primary" :icon="Plus" size="small" text @click="handleCreate(row.id)">新增</el-button>
            <el-button type="primary" :icon="Edit" size="small" text @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" :icon="Delete" size="small" text @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="560px" destroy-on-close>
      <el-form ref="formRef" :model="menuForm" :rules="formRules" label-width="80px">
        <el-form-item label="上级菜单">
          <el-tree-select
            v-model="menuForm.parentId"
            :data="menuData"
            :props="{ label: 'name', value: 'id', children: 'children' }"
            placeholder="顶级菜单"
            check-strictly
            clearable
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="菜单类型" prop="type">
          <el-radio-group v-model="menuForm.type">
            <el-radio v-for="t in menuTypeOptions" :key="t.value" :value="t.value">{{ t.label }}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="菜单名称" prop="name">
              <el-input v-model="menuForm.name" placeholder="请输入菜单名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="菜单编码" prop="code">
              <el-input v-model="menuForm.code" placeholder="请输入菜单编码" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row v-if="menuForm.type !== 'button'" :gutter="20">
          <el-col :span="12">
            <el-form-item label="路由路径">
              <el-input v-model="menuForm.path" placeholder="请输入路由路径" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="组件路径">
              <el-input v-model="menuForm.component" placeholder="请输入组件路径" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="图标">
              <el-select v-model="menuForm.icon" placeholder="选择图标" clearable style="width: 100%">
                <el-option v-for="icon in iconOptions" :key="icon" :label="icon" :value="icon">
                  <div style="display: flex; align-items: center; gap: 8px;">
                    <el-icon><component :is="icon" /></el-icon>
                    <span>{{ icon }}</span>
                  </div>
                </el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="排序">
              <el-input-number v-model="menuForm.sort" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="可见">
          <el-switch v-model="menuForm.visible" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="menuForm.status">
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
</style>
