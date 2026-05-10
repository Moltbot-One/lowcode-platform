<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Edit, Delete, Upload, Refresh } from '@element-plus/icons-vue'
import type { DataModel, DataField } from '@/types'
import { getDataModelList, createDataModel, updateDataModel, deleteDataModel, publishDataModel, getFields, addField, updateField, deleteField } from '@/api/dataModel'
import { generateId } from '@/utils'

const loading = ref(false)
const models = ref<DataModel[]>([])
const total = ref(0)
const selectedModel = ref<DataModel | null>(null)
const fields = ref<DataField[]>([])
const fieldsLoading = ref(false)

const searchForm = reactive({ name: '', page: 1, pageSize: 50 })

const modelDialogVisible = ref(false)
const modelFormRef = ref()
const modelForm = reactive<Partial<DataModel>>({ id: '', name: '', code: '', tableName: '', description: '' })
const modelRules = {
  name: [{ required: true, message: '请输入模型名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入模型编码', trigger: 'blur' }],
  tableName: [{ required: true, message: '请输入表名', trigger: 'blur' }],
}

const fieldDialogVisible = ref(false)
const fieldFormRef = ref()
const fieldForm = reactive<Partial<DataField>>({
  id: '',
  name: '',
  code: '',
  type: 'varchar',
  length: 255,
  precision: 0,
  isPk: false,
  isRequired: false,
  isUnique: false,
  isIndex: false,
  defaultValue: '',
  description: '',
  sort: 0,
})
const fieldRules = {
  name: [{ required: true, message: '请输入字段名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入字段编码', trigger: 'blur' }],
  type: [{ required: true, message: '请选择字段类型', trigger: 'change' }],
}

const fieldTypeOptions = [
  { label: '字符串 (varchar)', value: 'varchar' },
  { label: '整数 (int)', value: 'int' },
  { label: '长整数 (bigint)', value: 'bigint' },
  { label: '小数 (decimal)', value: 'decimal' },
  { label: '日期时间 (datetime)', value: 'datetime' },
  { label: '长文本 (text)', value: 'text' },
  { label: 'JSON', value: 'json' },
  { label: '布尔 (boolean)', value: 'boolean' },
]

const statusMap: Record<string, { label: string; type: string }> = {
  draft: { label: '草稿', type: 'warning' },
  published: { label: '已发布', type: 'success' },
}

async function loadModels() {
  loading.value = true
  try {
    const res = await getDataModelList(searchForm)
    models.value = res.data.list
    total.value = res.data.total
    if (models.value.length > 0 && !selectedModel.value) {
      selectModel(models.value[0])
    }
  } catch {
    models.value = []
  } finally {
    loading.value = false
  }
}

async function selectModel(model: DataModel) {
  selectedModel.value = model
  await loadFields(model.id)
}

async function loadFields(modelId: string) {
  fieldsLoading.value = true
  try {
    const res = await getFields(modelId)
    fields.value = res.data
  } catch {
    fields.value = []
  } finally {
    fieldsLoading.value = false
  }
}

function handleCreateModel() {
  Object.assign(modelForm, { id: '', name: '', code: '', tableName: '', description: '' })
  modelDialogVisible.value = true
}

function handleEditModel(model: DataModel) {
  Object.assign(modelForm, { ...model })
  modelDialogVisible.value = true
}

async function handleModelSubmit() {
  const valid = await modelFormRef.value?.validate().catch(() => false)
  if (!valid) return
  try {
    if (modelForm.id) {
      await updateDataModel(modelForm.id, modelForm)
      ElMessage.success('更新成功')
    } else {
      await createDataModel(modelForm)
      ElMessage.success('创建成功')
    }
    modelDialogVisible.value = false
    loadModels()
  } catch {}
}

async function handleDeleteModel(model: DataModel) {
  await ElMessageBox.confirm(`确定要删除模型"${model.name}"吗？`, '删除确认', { type: 'warning' })
  await deleteDataModel(model.id)
  ElMessage.success('删除成功')
  if (selectedModel.value?.id === model.id) {
    selectedModel.value = null
    fields.value = []
  }
  loadModels()
}

async function handlePublishModel(model: DataModel) {
  await publishDataModel(model.id)
  ElMessage.success('发布成功')
  loadModels()
}

function handleAddField() {
  Object.assign(fieldForm, {
    id: '', name: '', code: '', type: 'varchar', length: 255, precision: 0,
    isPk: false, isRequired: false, isUnique: false, isIndex: false,
    defaultValue: '', description: '', sort: fields.value.length,
  })
  fieldDialogVisible.value = true
}

function handleEditField(field: DataField) {
  Object.assign(fieldForm, { ...field })
  fieldDialogVisible.value = true
}

async function handleFieldSubmit() {
  const valid = await fieldFormRef.value?.validate().catch(() => false)
  if (!valid) return
  if (!selectedModel.value) return
  try {
    if (fieldForm.id) {
      await updateField(selectedModel.value.id, fieldForm.id, fieldForm)
      ElMessage.success('更新成功')
    } else {
      await addField(selectedModel.value.id, fieldForm)
      ElMessage.success('添加成功')
    }
    fieldDialogVisible.value = false
    loadFields(selectedModel.value.id)
  } catch {}
}

async function handleDeleteField(field: DataField) {
  if (!selectedModel.value) return
  await ElMessageBox.confirm(`确定要删除字段"${field.name}"吗？`, '删除确认', { type: 'warning' })
  await deleteField(selectedModel.value.id, field.id)
  ElMessage.success('删除成功')
  loadFields(selectedModel.value.id)
}

onMounted(() => {
  loadModels()
})
</script>

<template>
  <div class="page-container datamodel-container">
    <div class="model-left">
      <div class="panel-header">
        <span class="panel-title">数据模型</span>
        <el-button type="primary" :icon="Plus" size="small" @click="handleCreateModel">新建</el-button>
      </div>
      <div class="model-list" v-loading="loading">
        <div
          v-for="model in models"
          :key="model.id"
          class="model-item"
          :class="{ active: selectedModel?.id === model.id }"
          @click="selectModel(model)"
        >
          <div class="model-info">
            <div class="model-name">
              <el-icon><Coin /></el-icon>
              <span>{{ model.name }}</span>
            </div>
            <div class="model-code">{{ model.tableName }}</div>
          </div>
          <div class="model-actions">
            <el-tag :type="(statusMap[model.status]?.type as any)" size="small">
              {{ statusMap[model.status]?.label }}
            </el-tag>
            <el-dropdown trigger="click">
              <el-icon class="more-btn"><More /></el-icon>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="handleEditModel(model)">
                    <el-icon><Edit /></el-icon>编辑
                  </el-dropdown-item>
                  <el-dropdown-item v-if="model.status === 'draft'" @click="handlePublishModel(model)">
                    <el-icon><Upload /></el-icon>发布
                  </el-dropdown-item>
                  <el-dropdown-item @click="handleDeleteModel(model)">
                    <el-icon><Delete /></el-icon>删除
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
        <el-empty v-if="!loading && models.length === 0" description="暂无模型" :image-size="60" />
      </div>
    </div>

    <div class="model-right">
      <div v-if="selectedModel" class="field-panel">
        <div class="panel-header">
          <span class="panel-title">{{ selectedModel.name }} - 字段列表</span>
          <el-button type="primary" :icon="Plus" size="small" @click="handleAddField">添加字段</el-button>
        </div>
        <el-table :data="fields" v-loading="fieldsLoading" stripe border style="width: 100%">
          <el-table-column prop="name" label="字段名称" width="140" />
          <el-table-column prop="code" label="字段编码" width="140" />
          <el-table-column prop="type" label="类型" width="100">
            <template #default="{ row }">
              <el-tag size="small">{{ row.type }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="length" label="长度" width="80" />
          <el-table-column label="主键" width="60" align="center">
            <template #default="{ row }">
              <el-icon v-if="row.isPk" color="#409eff"><Check /></el-icon>
            </template>
          </el-table-column>
          <el-table-column label="必填" width="60" align="center">
            <template #default="{ row }">
              <el-icon v-if="row.isRequired" color="#e6a23c"><Check /></el-icon>
            </template>
          </el-table-column>
          <el-table-column label="唯一" width="60" align="center">
            <template #default="{ row }">
              <el-icon v-if="row.isUnique" color="#67c23a"><Check /></el-icon>
            </template>
          </el-table-column>
          <el-table-column label="索引" width="60" align="center">
            <template #default="{ row }">
              <el-icon v-if="row.isIndex" color="#409eff"><Check /></el-icon>
            </template>
          </el-table-column>
          <el-table-column prop="defaultValue" label="默认值" width="100" />
          <el-table-column prop="description" label="描述" min-width="120" />
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" :icon="Edit" size="small" text @click="handleEditField(row)" />
              <el-button type="danger" :icon="Delete" size="small" text @click="handleDeleteField(row)" />
            </template>
          </el-table-column>
        </el-table>
      </div>
      <div v-else class="empty-panel">
        <el-icon :size="48" color="#c0c4cc"><Coin /></el-icon>
        <p>请从左侧选择数据模型</p>
      </div>
    </div>

    <el-dialog v-model="modelDialogVisible" :title="modelForm.id ? '编辑模型' : '创建模型'" width="520px" destroy-on-close>
      <el-form ref="modelFormRef" :model="modelForm" :rules="modelRules" label-width="80px">
        <el-form-item label="模型名称" prop="name">
          <el-input v-model="modelForm.name" placeholder="请输入模型名称" />
        </el-form-item>
        <el-form-item label="模型编码" prop="code">
          <el-input v-model="modelForm.code" placeholder="请输入模型编码" />
        </el-form-item>
        <el-form-item label="表名" prop="tableName">
          <el-input v-model="modelForm.tableName" placeholder="请输入数据库表名" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="modelForm.description" type="textarea" :rows="3" placeholder="请输入描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="modelDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleModelSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="fieldDialogVisible" :title="fieldForm.id ? '编辑字段' : '添加字段'" width="600px" destroy-on-close>
      <el-form ref="fieldFormRef" :model="fieldForm" :rules="fieldRules" label-width="80px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="字段名称" prop="name">
              <el-input v-model="fieldForm.name" placeholder="请输入字段名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="字段编码" prop="code">
              <el-input v-model="fieldForm.code" placeholder="请输入字段编码" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="字段类型" prop="type">
              <el-select v-model="fieldForm.type" placeholder="请选择" style="width: 100%">
                <el-option v-for="t in fieldTypeOptions" :key="t.value" :label="t.label" :value="t.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="长度">
              <el-input-number v-model="fieldForm.length" :min="1" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="精度">
              <el-input-number v-model="fieldForm.precision" :min="0" :max="10" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="默认值">
              <el-input v-model="fieldForm.defaultValue" placeholder="请输入默认值" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="6">
            <el-form-item label="主键">
              <el-switch v-model="fieldForm.isPk" />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="必填">
              <el-switch v-model="fieldForm.isRequired" />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="唯一">
              <el-switch v-model="fieldForm.isUnique" />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="索引">
              <el-switch v-model="fieldForm.isIndex" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="描述">
          <el-input v-model="fieldForm.description" type="textarea" :rows="2" placeholder="请输入描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="fieldDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleFieldSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style lang="scss" scoped>
.datamodel-container {
  display: flex;
  gap: 20px;
  min-height: calc(100vh - 152px);
}

.model-left {
  width: 280px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.04);
  display: flex;
  flex-direction: column;
  flex-shrink: 0;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  border-bottom: 1px solid #f0f2f5;

  .panel-title {
    font-size: 15px;
    font-weight: 600;
    color: #303133;
  }
}

.model-list {
  flex: 1;
  overflow-y: auto;
  padding: 8px;
}

.model-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.2s;
  margin-bottom: 4px;

  &:hover {
    background: #f5f7fa;
  }

  &.active {
    background: #ecf5ff;
    border-left: 3px solid #409eff;
  }

  .model-info {
    .model-name {
      display: flex;
      align-items: center;
      gap: 6px;
      font-size: 14px;
      font-weight: 500;
      color: #303133;
    }

    .model-code {
      font-size: 12px;
      color: #909399;
      margin-top: 4px;
      margin-left: 22px;
    }
  }

  .model-actions {
    display: flex;
    align-items: center;
    gap: 8px;

    .more-btn {
      cursor: pointer;
      color: #909399;
      &:hover { color: #409eff; }
    }
  }
}

.model-right {
  flex: 1;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.04);
  display: flex;
  flex-direction: column;
}

.field-panel {
  flex: 1;
  display: flex;
  flex-direction: column;

  .panel-header {
    padding: 16px;
  }
}

.empty-panel {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  flex: 1;
  color: #c0c4cc;

  p {
    margin-top: 12px;
    font-size: 14px;
  }
}
</style>
