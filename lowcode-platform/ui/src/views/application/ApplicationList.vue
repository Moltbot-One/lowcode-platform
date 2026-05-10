<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Edit, Delete, VideoPlay, VideoPause, View } from '@element-plus/icons-vue'
import type { Application } from '@/types'
import { getApplicationList, createApplication, updateApplication, deleteApplication, publishApplication, stopApplication } from '@/api/application'

const router = useRouter()
const loading = ref(false)
const applications = ref<Application[]>([])
const total = ref(0)

const searchForm = reactive({
  name: '',
  status: '',
  page: 1,
  pageSize: 12,
})

const dialogVisible = ref(false)
const dialogTitle = ref('创建应用')
const formRef = ref()
const submitLoading = ref(false)

const appForm = reactive<Partial<Application>>({
  id: '',
  name: '',
  code: '',
  description: '',
  icon: 'Grid',
  status: 'draft',
})

const formRules = {
  name: [{ required: true, message: '请输入应用名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入应用编码', trigger: 'blur' }],
}

const iconOptions = ['Grid', 'Coin', 'Document', 'Share', 'DataAnalysis', 'Setting', 'User', 'OfficeBuilding']

const statusMap: Record<string, { label: string; type: string }> = {
  draft: { label: '草稿', type: 'warning' },
  published: { label: '已发布', type: 'success' },
  stopped: { label: '已停用', type: 'danger' },
}

async function loadData() {
  loading.value = true
  try {
    const res = await getApplicationList(searchForm)
    applications.value = res.data.list
    total.value = res.data.total
  } catch {
    applications.value = []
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
  searchForm.status = ''
  searchForm.page = 1
  loadData()
}

function handleCreate() {
  dialogTitle.value = '创建应用'
  Object.assign(appForm, { id: '', name: '', code: '', description: '', icon: 'Grid', status: 'draft' })
  dialogVisible.value = true
}

function handleEdit(row: Application) {
  dialogTitle.value = '编辑应用'
  Object.assign(appForm, { ...row })
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    if (appForm.id) {
      await updateApplication(appForm.id, appForm)
      ElMessage.success('更新成功')
    } else {
      await createApplication(appForm)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitLoading.value = false
  }
}

async function handleDelete(row: Application) {
  await ElMessageBox.confirm(`确定要删除应用"${row.name}"吗？`, '删除确认', {
    type: 'warning',
    confirmButtonText: '确定',
    cancelButtonText: '取消',
  })
  await deleteApplication(row.id)
  ElMessage.success('删除成功')
  loadData()
}

async function handlePublish(row: Application) {
  await publishApplication(row.id)
  ElMessage.success('发布成功')
  loadData()
}

async function handleStop(row: Application) {
  await stopApplication(row.id)
  ElMessage.success('已停用')
  loadData()
}

function handleDesign(row: Application) {
  router.push(`/applications/${row.id}/designer`)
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
        <el-form-item label="应用名称">
          <el-input v-model="searchForm.name" placeholder="请输入应用名称" clearable :prefix-icon="Search" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable style="width: 140px">
            <el-option label="草稿" value="draft" />
            <el-option label="已发布" value="published" />
            <el-option label="已停用" value="stopped" />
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
        <span class="table-title">应用列表</span>
        <el-button type="primary" :icon="Plus" @click="handleCreate">创建应用</el-button>
      </div>

      <el-row :gutter="20" v-loading="loading">
        <el-col v-for="app in applications" :key="app.id" :xs="24" :sm="12" :md="8" :lg="6">
          <el-card class="app-card" shadow="hover">
            <div class="app-card-content">
              <div class="app-icon">
                <el-icon :size="36"><component :is="app.icon || 'Grid'" /></el-icon>
              </div>
              <div class="app-info">
                <div class="app-name">{{ app.name }}</div>
                <div class="app-desc">{{ app.description || '暂无描述' }}</div>
              </div>
              <el-tag
                :type="(statusMap[app.status]?.type as any) || 'info'"
                size="small"
                class="app-status"
              >
                {{ statusMap[app.status]?.label || app.status }}
              </el-tag>
              <div class="app-meta">
                <span>版本: {{ app.version || '1.0.0' }}</span>
                <span>{{ app.updatedAt?.slice(0, 10) || '-' }}</span>
              </div>
              <div class="app-actions">
                <el-tooltip content="设计">
                  <el-button type="primary" :icon="Edit" size="small" text @click="handleDesign(app)" />
                </el-tooltip>
                <el-tooltip content="编辑">
                  <el-button :icon="Edit" size="small" text @click="handleEdit(app)" />
                </el-tooltip>
                <el-tooltip v-if="app.status === 'draft'" content="发布">
                  <el-button type="success" :icon="VideoPlay" size="small" text @click="handlePublish(app)" />
                </el-tooltip>
                <el-tooltip v-if="app.status === 'published'" content="停用">
                  <el-button type="warning" :icon="VideoPause" size="small" text @click="handleStop(app)" />
                </el-tooltip>
                <el-tooltip content="删除">
                  <el-button type="danger" :icon="Delete" size="small" text @click="handleDelete(app)" />
                </el-tooltip>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-empty v-if="!loading && applications.length === 0" description="暂无应用" />

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="searchForm.page"
          :page-size="searchForm.pageSize"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="handlePageChange"
        />
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="520px" destroy-on-close>
      <el-form ref="formRef" :model="appForm" :rules="formRules" label-width="80px">
        <el-form-item label="应用名称" prop="name">
          <el-input v-model="appForm.name" placeholder="请输入应用名称" />
        </el-form-item>
        <el-form-item label="应用编码" prop="code">
          <el-input v-model="appForm.code" placeholder="请输入应用编码" />
        </el-form-item>
        <el-form-item label="应用图标">
          <el-select v-model="appForm.icon" placeholder="选择图标">
            <el-option v-for="icon in iconOptions" :key="icon" :label="icon" :value="icon">
              <div style="display: flex; align-items: center; gap: 8px;">
                <el-icon><component :is="icon" /></el-icon>
                <span>{{ icon }}</span>
              </div>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="appForm.description" type="textarea" :rows="3" placeholder="请输入应用描述" />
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
  margin-bottom: 20px;

  .table-title {
    font-size: 16px;
    font-weight: 600;
    color: #303133;
  }
}

.app-card {
  margin-bottom: 20px;
  transition: transform 0.3s;

  &:hover {
    transform: translateY(-4px);
  }

  .app-card-content {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 12px;
    padding: 8px 0;
  }

  .app-icon {
    width: 64px;
    height: 64px;
    border-radius: 16px;
    background: linear-gradient(135deg, #409eff, #79bbff);
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
  }

  .app-info {
    text-align: center;
    width: 100%;

    .app-name {
      font-size: 16px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 4px;
    }

    .app-desc {
      font-size: 12px;
      color: #909399;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
  }

  .app-status {
    align-self: flex-start;
  }

  .app-meta {
    display: flex;
    justify-content: space-between;
    width: 100%;
    font-size: 12px;
    color: #c0c4cc;
  }

  .app-actions {
    display: flex;
    gap: 4px;
    width: 100%;
    justify-content: center;
    border-top: 1px solid #f0f2f5;
    padding-top: 12px;
  }
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>
