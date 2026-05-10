<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Edit, Delete } from '@element-plus/icons-vue'
import type { Tenant } from '@/types'
import { getTenantList, createTenant, updateTenant, deleteTenant } from '@/api/system'

const loading = ref(false)
const tenants = ref<Tenant[]>([])
const total = ref(0)

const searchForm = reactive({
  name: '',
  page: 1,
  pageSize: 20,
})

const dialogVisible = ref(false)
const dialogTitle = ref('创建租户')
const formRef = ref()
const submitLoading = ref(false)

const tenantForm = reactive<Partial<Tenant>>({
  id: '',
  name: '',
  code: '',
  contactName: '',
  contactPhone: '',
  contactEmail: '',
  status: 1,
  expireAt: '',
  quota: {
    maxUsers: 100,
    maxApplications: 20,
    maxDataModels: 50,
    storageLimit: 1024,
  },
})

const formRules = {
  name: [{ required: true, message: '请输入租户名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入租户编码', trigger: 'blur' }],
  contactName: [{ required: true, message: '请输入联系人', trigger: 'blur' }],
  contactPhone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
}

async function loadData() {
  loading.value = true
  try {
    const res = await getTenantList(searchForm)
    tenants.value = res.data.list
    total.value = res.data.total
  } catch {
    tenants.value = []
  } finally {
    loading.value = false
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
  dialogTitle.value = '创建租户'
  Object.assign(tenantForm, {
    id: '', name: '', code: '', contactName: '', contactPhone: '', contactEmail: '',
    status: 1, expireAt: '',
    quota: { maxUsers: 100, maxApplications: 20, maxDataModels: 50, storageLimit: 1024 },
  })
  dialogVisible.value = true
}

function handleEdit(row: Tenant) {
  dialogTitle.value = '编辑租户'
  Object.assign(tenantForm, { ...row, quota: { ...row.quota } })
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitLoading.value = true
  try {
    if (tenantForm.id) {
      await updateTenant(tenantForm.id, tenantForm)
      ElMessage.success('更新成功')
    } else {
      await createTenant(tenantForm)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitLoading.value = false
  }
}

async function handleDelete(row: Tenant) {
  await ElMessageBox.confirm(`确定要删除租户"${row.name}"吗？`, '删除确认', { type: 'warning' })
  await deleteTenant(row.id)
  ElMessage.success('删除成功')
  loadData()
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
        <el-form-item label="租户名称">
          <el-input v-model="searchForm.name" placeholder="请输入租户名称" clearable :prefix-icon="Search" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="table-container">
      <div class="table-header">
        <span class="table-title">租户列表</span>
        <el-button type="primary" :icon="Plus" @click="handleCreate">创建租户</el-button>
      </div>

      <el-table :data="tenants" v-loading="loading" stripe border style="width: 100%">
        <el-table-column prop="name" label="租户名称" width="160" />
        <el-table-column prop="code" label="租户编码" width="140" />
        <el-table-column prop="contactName" label="联系人" width="100" />
        <el-table-column prop="contactPhone" label="联系电话" width="140" />
        <el-table-column prop="contactEmail" label="联系邮箱" width="200" />
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="资源配额" min-width="200">
          <template #default="{ row }">
            <div class="quota-info">
              <span>用户: {{ row.quota?.maxUsers || '-' }}</span>
              <span>应用: {{ row.quota?.maxApplications || '-' }}</span>
              <span>模型: {{ row.quota?.maxDataModels || '-' }}</span>
              <span>存储: {{ row.quota?.storageLimit || '-' }}MB</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="expireAt" label="到期时间" width="120" />
        <el-table-column label="操作" fixed="right" width="150">
          <template #default="{ row }">
            <el-button type="primary" :icon="Edit" size="small" text @click="handleEdit(row)">编辑</el-button>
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="620px" destroy-on-close>
      <el-form ref="formRef" :model="tenantForm" :rules="formRules" label-width="80px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="租户名称" prop="name">
              <el-input v-model="tenantForm.name" placeholder="请输入租户名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="租户编码" prop="code">
              <el-input v-model="tenantForm.code" placeholder="请输入租户编码" :disabled="!!tenantForm.id" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="联系人" prop="contactName">
              <el-input v-model="tenantForm.contactName" placeholder="请输入联系人" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="contactPhone">
              <el-input v-model="tenantForm.contactPhone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="联系邮箱">
          <el-input v-model="tenantForm.contactEmail" placeholder="请输入联系邮箱" />
        </el-form-item>
        <el-form-item label="到期时间">
          <el-date-picker v-model="tenantForm.expireAt" type="date" placeholder="请选择到期时间" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="tenantForm.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-divider>资源配额</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="最大用户数">
              <el-input-number v-model="tenantForm.quota!.maxUsers" :min="1" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="最大应用数">
              <el-input-number v-model="tenantForm.quota!.maxApplications" :min="1" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="最大模型数">
              <el-input-number v-model="tenantForm.quota!.maxDataModels" :min="1" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="存储限制">
              <el-input-number v-model="tenantForm.quota!.storageLimit" :min="1" style="width: 100%" />
              <span style="margin-left: 4px; color: #909399; font-size: 12px;">MB</span>
            </el-form-item>
          </el-col>
        </el-row>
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

.quota-info {
  display: flex;
  gap: 12px;
  font-size: 12px;
  color: #606266;

  span {
    white-space: nowrap;
  }
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
