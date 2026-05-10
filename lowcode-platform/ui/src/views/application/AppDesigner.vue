<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import draggable from 'vuedraggable'
import { generateId, deepClone } from '@/utils'
import {
  RefreshLeft,
  RefreshRight,
  View,
  Upload,
  Download,
  Delete,
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const appId = computed(() => route.params.id as string)

interface ComponentItem {
  id: string
  type: string
  label: string
  icon: string
  category: string
  props: Record<string, unknown>
  children?: ComponentItem[]
}

const basicComponents: Omit<ComponentItem, 'id'>[] = [
  { type: 'input', label: '输入框', icon: 'Edit', category: 'basic', props: { placeholder: '请输入', maxlength: 255, clearable: true } },
  { type: 'textarea', label: '文本域', icon: 'Document', category: 'basic', props: { placeholder: '请输入', rows: 4 } },
  { type: 'number', label: '数字输入', icon: 'Coin', category: 'basic', props: { min: 0, max: 999999, precision: 2 } },
  { type: 'select', label: '下拉选择', icon: 'ArrowDown', category: 'basic', props: { placeholder: '请选择', options: [] } },
  { type: 'radio', label: '单选框', icon: 'CircleCheck', category: 'basic', props: { options: [] } },
  { type: 'checkbox', label: '复选框', icon: 'Check', category: 'basic', props: { options: [] } },
  { type: 'switch', label: '开关', icon: 'Open', category: 'basic', props: { activeText: '是', inactiveText: '否' } },
  { type: 'datepicker', label: '日期选择', icon: 'Calendar', category: 'basic', props: { format: 'YYYY-MM-DD', type: 'date' } },
  { type: 'timepicker', label: '时间选择', icon: 'Clock', category: 'basic', props: { format: 'HH:mm:ss' } },
  { type: 'upload', label: '文件上传', icon: 'Upload', category: 'basic', props: { limit: 5, accept: '' } },
]

const layoutComponents: Omit<ComponentItem, 'id'>[] = [
  { type: 'row', label: '行容器', icon: 'Grid', category: 'layout', props: { gutter: 20, columns: 2 }, children: [] },
  { type: 'card', label: '卡片容器', icon: 'Postcard', category: 'layout', props: { title: '' }, children: [] },
  { type: 'tabs', label: '标签页', icon: 'Notebook', category: 'layout', props: { tabs: [{ label: '标签1' }, { label: '标签2' }] }, children: [] },
  { type: 'divider', label: '分割线', icon: 'Minus', category: 'layout', props: { text: '' } },
]

const businessComponents: Omit<ComponentItem, 'id'>[] = [
  { type: 'user-select', label: '用户选择', icon: 'User', category: 'business', props: { multiple: false } },
  { type: 'dept-select', label: '部门选择', icon: 'OfficeBuilding', category: 'business', props: { multiple: false } },
  { type: 'data-link', label: '数据关联', icon: 'Link', category: 'business', props: { modelId: '', field: '' } },
  { type: 'rich-text', label: '富文本', icon: 'Notebook', category: 'business', props: { placeholder: '请输入内容' } },
  { type: 'sub-table', label: '子表', icon: 'List', category: 'business', props: { columns: [] } },
]

const canvasComponents = ref<ComponentItem[]>([])
const selectedComponent = ref<ComponentItem | null>(null)
const activePaletteTab = ref('basic')
const historyStack = ref<string[]>([])
const historyIndex = ref(-1)

const canUndo = computed(() => historyIndex.value > 0)
const canRedo = computed(() => historyIndex.value < historyStack.value.length - 1)

function cloneComponent(item: Omit<ComponentItem, 'id'>): ComponentItem {
  return {
    ...deepClone(item),
    id: generateId(),
  }
}

function handleCanvasAdd(event: any) {
  if (event.newIndex !== undefined) {
    const comp = canvasComponents.value[event.newIndex]
    if (comp) {
      selectedComponent.value = comp
      saveHistory()
    }
  }
}

function selectComponent(comp: ComponentItem) {
  selectedComponent.value = comp
}

function deleteComponent(comp: ComponentItem) {
  const index = canvasComponents.value.findIndex((c) => c.id === comp.id)
  if (index > -1) {
    canvasComponents.value.splice(index, 1)
    if (selectedComponent.value?.id === comp.id) {
      selectedComponent.value = null
    }
    saveHistory()
  }
}

function clearCanvas() {
  canvasComponents.value = []
  selectedComponent.value = null
  saveHistory()
}

function saveHistory() {
  const json = JSON.stringify(canvasComponents.value)
  historyStack.value = historyStack.value.slice(0, historyIndex.value + 1)
  historyStack.value.push(json)
  historyIndex.value = historyStack.value.length - 1
}

function handleUndo() {
  if (!canUndo.value) return
  historyIndex.value--
  canvasComponents.value = JSON.parse(historyStack.value[historyIndex.value])
  selectedComponent.value = null
}

function handleRedo() {
  if (!canRedo.value) return
  historyIndex.value++
  canvasComponents.value = JSON.parse(historyStack.value[historyIndex.value])
  selectedComponent.value = null
}

function handleSave() {
  const schema = JSON.stringify(canvasComponents.value, null, 2)
  console.log('Saving schema:', schema)
  ElMessage.success('保存成功')
}

function handlePreview() {
  ElMessage.info('预览功能')
}

function handlePublish() {
  ElMessage.success('发布成功')
}

function handleExport() {
  const schema = JSON.stringify(canvasComponents.value, null, 2)
  const blob = new Blob([schema], { type: 'application/json' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = `app-${appId.value}-schema.json`
  a.click()
  URL.revokeObjectURL(url)
}

function handleImport() {
  const input = document.createElement('input')
  input.type = 'file'
  input.accept = '.json'
  input.onchange = (e: Event) => {
    const file = (e.target as HTMLInputElement).files?.[0]
    if (!file) return
    const reader = new FileReader()
    reader.onload = (ev) => {
      try {
        const data = JSON.parse(ev.target?.result as string)
        canvasComponents.value = data
        saveHistory()
        ElMessage.success('导入成功')
      } catch {
        ElMessage.error('导入失败，文件格式不正确')
      }
    }
    reader.readAsText(file)
  }
  input.click()
}

function updateSelectedProp(key: string, value: unknown) {
  if (selectedComponent.value) {
    selectedComponent.value.props[key] = value
  }
}

const componentTypeMap: Record<string, string> = {
  input: '输入框',
  textarea: '文本域',
  number: '数字输入',
  select: '下拉选择',
  radio: '单选框',
  checkbox: '复选框',
  switch: '开关',
  datepicker: '日期选择',
  timepicker: '时间选择',
  upload: '文件上传',
  row: '行容器',
  card: '卡片容器',
  tabs: '标签页',
  divider: '分割线',
  'user-select': '用户选择',
  'dept-select': '部门选择',
  'data-link': '数据关联',
  'rich-text': '富文本',
  'sub-table': '子表',
}
</script>

<template>
  <div class="designer-container">
    <div class="designer-toolbar">
      <div class="toolbar-left">
        <el-button :icon="RefreshLeft" text :disabled="!canUndo" @click="handleUndo">撤销</el-button>
        <el-button :icon="RefreshRight" text :disabled="!canRedo" @click="handleRedo">重做</el-button>
      </div>
      <div class="toolbar-center">
        <span class="app-name">应用设计器</span>
      </div>
      <div class="toolbar-right">
        <el-button :icon="View" @click="handlePreview">预览</el-button>
        <el-button :icon="Download" @click="handleExport">导出</el-button>
        <el-button :icon="Upload" @click="handleImport">导入</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
        <el-button type="success" @click="handlePublish">发布</el-button>
      </div>
    </div>

    <div class="designer-body">
      <div class="designer-palette">
        <div class="palette-title">组件面板</div>
        <el-tabs v-model="activePaletteTab" class="palette-tabs">
          <el-tab-pane label="基础组件" name="basic">
            <draggable
              :list="basicComponents"
              :group="{ name: 'components', pull: 'clone', put: false }"
              :clone="cloneComponent"
              item-key="type"
              class="palette-grid"
            >
              <template #item="{ element }">
                <div class="palette-item">
                  <el-icon :size="20"><component :is="element.icon" /></el-icon>
                  <span>{{ element.label }}</span>
                </div>
              </template>
            </draggable>
          </el-tab-pane>
          <el-tab-pane label="布局组件" name="layout">
            <draggable
              :list="layoutComponents"
              :group="{ name: 'components', pull: 'clone', put: false }"
              :clone="cloneComponent"
              item-key="type"
              class="palette-grid"
            >
              <template #item="{ element }">
                <div class="palette-item">
                  <el-icon :size="20"><component :is="element.icon" /></el-icon>
                  <span>{{ element.label }}</span>
                </div>
              </template>
            </draggable>
          </el-tab-pane>
          <el-tab-pane label="业务组件" name="business">
            <draggable
              :list="businessComponents"
              :group="{ name: 'components', pull: 'clone', put: false }"
              :clone="cloneComponent"
              item-key="type"
              class="palette-grid"
            >
              <template #item="{ element }">
                <div class="palette-item">
                  <el-icon :size="20"><component :is="element.icon" /></el-icon>
                  <span>{{ element.label }}</span>
                </div>
              </template>
            </draggable>
          </el-tab-pane>
        </el-tabs>
      </div>

      <div class="designer-canvas-wrapper">
        <div class="canvas-header">
          <span>画布区域</span>
          <el-button :icon="Delete" text type="danger" size="small" @click="clearCanvas">清空</el-button>
        </div>
        <div class="designer-canvas">
          <draggable
            v-model="canvasComponents"
            :group="{ name: 'components', put: true }"
            item-key="id"
            class="canvas-drop-zone"
            ghost-class="canvas-ghost"
            @add="handleCanvasAdd"
          >
            <template #item="{ element }">
              <div
                class="canvas-component"
                :class="{ selected: selectedComponent?.id === element.id }"
                @click.stop="selectComponent(element)"
              >
                <div class="component-label">
                  <el-icon :size="14"><component :is="element.icon" /></el-icon>
                  <span>{{ element.label }}</span>
                </div>
                <div class="component-preview">
                  <el-input v-if="element.type === 'input'" :placeholder="(element.props.placeholder as string)" disabled size="small" />
                  <el-input v-else-if="element.type === 'textarea'" type="textarea" :rows="2" :placeholder="(element.props.placeholder as string)" disabled size="small" />
                  <el-input-number v-else-if="element.type === 'number'" :placeholder="(element.props.placeholder as string)" disabled size="small" controls-position="right" style="width: 100%" />
                  <el-select v-else-if="element.type === 'select'" :placeholder="(element.props.placeholder as string)" disabled size="small" style="width: 100%" />
                  <el-radio-group v-else-if="element.type === 'radio'" disabled size="small">
                    <el-radio>选项1</el-radio>
                  </el-radio-group>
                  <el-checkbox-group v-else-if="element.type === 'checkbox'" disabled size="small">
                    <el-checkbox>选项1</el-checkbox>
                  </el-checkbox-group>
                  <el-switch v-else-if="element.type === 'switch'" disabled size="small" />
                  <el-date-picker v-else-if="element.type === 'datepicker'" disabled size="small" style="width: 100%" />
                  <el-time-picker v-else-if="element.type === 'timepicker'" disabled size="small" style="width: 100%" />
                  <el-upload v-else-if="element.type === 'upload'" disabled>
                    <el-button size="small" disabled>点击上传</el-button>
                  </el-upload>
                  <el-divider v-else-if="element.type === 'divider'">{{ (element.props.text as string) }}</el-divider>
                  <div v-else class="component-placeholder">{{ componentTypeMap[element.type] || element.type }}</div>
                </div>
                <div class="component-actions">
                  <el-icon class="action-icon" @click.stop="deleteComponent(element)"><Delete /></el-icon>
                </div>
              </div>
            </template>
            <template #footer>
              <div v-if="canvasComponents.length === 0" class="canvas-empty">
                <el-icon :size="48" color="#c0c4cc"><Document /></el-icon>
                <p>从左侧拖拽组件到此处</p>
              </div>
            </template>
          </draggable>
        </div>
      </div>

      <div class="designer-props">
        <div class="props-title">属性配置</div>
        <div v-if="selectedComponent" class="props-content">
          <el-form label-width="80px" size="small">
            <el-form-item label="组件类型">
              <el-tag>{{ componentTypeMap[selectedComponent.type] || selectedComponent.type }}</el-tag>
            </el-form-item>
            <el-form-item label="标签">
              <el-input v-model="selectedComponent.label" />
            </el-form-item>
            <el-form-item label="字段编码">
              <el-input v-model="selectedComponent.props.fieldCode" placeholder="请输入字段编码" />
            </el-form-item>
            <el-form-item v-if="'placeholder' in selectedComponent.props" label="占位文本">
              <el-input v-model="selectedComponent.props.placeholder" />
            </el-form-item>
            <el-form-item label="必填">
              <el-switch v-model="selectedComponent.props.required" />
            </el-form-item>
            <el-form-item label="只读">
              <el-switch v-model="selectedComponent.props.readonly" />
            </el-form-item>
            <el-form-item label="禁用">
              <el-switch v-model="selectedComponent.props.disabled" />
            </el-form-item>
            <el-form-item label="隐藏">
              <el-switch v-model="selectedComponent.props.hidden" />
            </el-form-item>
            <el-form-item v-if="'maxlength' in selectedComponent.props" label="最大长度">
              <el-input-number v-model="selectedComponent.props.maxlength" :min="1" :max="65535" style="width: 100%" />
            </el-form-item>
            <el-form-item v-if="'rows' in selectedComponent.props" label="行数">
              <el-input-number v-model="selectedComponent.props.rows" :min="1" :max="20" style="width: 100%" />
            </el-form-item>
            <el-form-item v-if="'precision' in selectedComponent.props" label="精度">
              <el-input-number v-model="selectedComponent.props.precision" :min="0" :max="6" style="width: 100%" />
            </el-form-item>
            <el-form-item v-if="'min' in selectedComponent.props" label="最小值">
              <el-input-number v-model="selectedComponent.props.min" style="width: 100%" />
            </el-form-item>
            <el-form-item v-if="'max' in selectedComponent.props" label="最大值">
              <el-input-number v-model="selectedComponent.props.max" style="width: 100%" />
            </el-form-item>
            <el-form-item label="默认值">
              <el-input v-model="selectedComponent.props.defaultValue" placeholder="请输入默认值" />
            </el-form-item>
          </el-form>
        </div>
        <div v-else class="props-empty">
          <el-icon :size="40" color="#c0c4cc"><Setting /></el-icon>
          <p>请选择组件</p>
        </div>
      </div>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.designer-container {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 112px);
  margin: -20px;
  background: #f0f2f5;
}

.designer-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 48px;
  padding: 0 16px;
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
  flex-shrink: 0;

  .toolbar-center {
    .app-name {
      font-size: 16px;
      font-weight: 600;
      color: #303133;
    }
  }
}

.designer-body {
  display: flex;
  flex: 1;
  overflow: hidden;
}

.designer-palette {
  width: 260px;
  background: #fff;
  border-right: 1px solid #e4e7ed;
  display: flex;
  flex-direction: column;
  flex-shrink: 0;

  .palette-title {
    padding: 12px 16px;
    font-size: 14px;
    font-weight: 600;
    color: #303133;
    border-bottom: 1px solid #f0f2f5;
  }

  .palette-tabs {
    flex: 1;
    overflow-y: auto;

    :deep(.el-tabs__header) {
      margin: 0;
      padding: 0 12px;
    }

    :deep(.el-tabs__content) {
      padding: 12px;
    }
  }

  .palette-grid {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 8px;
    min-height: 60px;
  }

  .palette-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 6px;
    padding: 12px 8px;
    border: 1px solid #e4e7ed;
    border-radius: 6px;
    cursor: grab;
    transition: all 0.2s;
    font-size: 12px;
    color: #606266;
    background: #fafafa;

    &:hover {
      border-color: #409eff;
      color: #409eff;
      background: #ecf5ff;
    }

    &:active {
      cursor: grabbing;
    }
  }
}

.designer-canvas-wrapper {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;

  .canvas-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 8px 16px;
    background: #fff;
    border-bottom: 1px solid #f0f2f5;
    font-size: 14px;
    font-weight: 600;
    color: #303133;
  }
}

.designer-canvas {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background: #f5f7fa;
}

.canvas-drop-zone {
  min-height: 100%;
  background: #fff;
  border: 2px dashed #dcdfe6;
  border-radius: 8px;
  padding: 16px;
}

.canvas-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 0;
  color: #c0c4cc;

  p {
    margin-top: 12px;
    font-size: 14px;
  }
}

.canvas-component {
  position: relative;
  padding: 12px;
  margin-bottom: 8px;
  border: 1px solid #e4e7ed;
  border-radius: 6px;
  background: #fff;
  cursor: pointer;
  transition: all 0.2s;

  &:hover {
    border-color: #409eff;
  }

  &.selected {
    border-color: #409eff;
    box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
  }

  .component-label {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 12px;
    color: #909399;
    margin-bottom: 8px;
  }

  .component-preview {
    pointer-events: none;
  }

  .component-actions {
    position: absolute;
    top: 4px;
    right: 4px;
    display: none;
    gap: 4px;

    .action-icon {
      font-size: 14px;
      color: #f56c6c;
      cursor: pointer;
      padding: 4px;
      border-radius: 4px;

      &:hover {
        background: #fef0f0;
      }
    }
  }

  &:hover .component-actions {
    display: flex;
  }
}

.canvas-ghost {
  opacity: 0.5;
  border: 2px dashed #409eff !important;
  background: #ecf5ff !important;
}

.component-placeholder {
  padding: 12px;
  text-align: center;
  color: #909399;
  font-size: 13px;
  background: #f5f7fa;
  border-radius: 4px;
}

.designer-props {
  width: 300px;
  background: #fff;
  border-left: 1px solid #e4e7ed;
  display: flex;
  flex-direction: column;
  flex-shrink: 0;

  .props-title {
    padding: 12px 16px;
    font-size: 14px;
    font-weight: 600;
    color: #303133;
    border-bottom: 1px solid #f0f2f5;
  }

  .props-content {
    flex: 1;
    overflow-y: auto;
    padding: 16px;
  }

  .props-empty {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    flex: 1;
    color: #c0c4cc;

    p {
      margin-top: 8px;
      font-size: 13px;
    }
  }
}
</style>
