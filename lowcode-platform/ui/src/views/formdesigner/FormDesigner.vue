<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { ElMessage } from 'element-plus'
import draggable from 'vuedraggable'
import { generateId, deepClone } from '@/utils'
import {
  RefreshLeft,
  RefreshRight,
  View,
  Delete,
  Download,
  Upload,
} from '@element-plus/icons-vue'

interface FormFieldItem {
  id: string
  type: string
  label: string
  icon: string
  props: Record<string, unknown>
  rules: Array<{ type: string; message: string; trigger: string; value?: unknown; min?: number; max?: number }>
}

const fieldTypes: Omit<FormFieldItem, 'id' | 'rules'>[] = [
  { type: 'input', label: '单行文本', icon: 'Edit', props: { placeholder: '请输入', maxlength: 255, clearable: true, fieldCode: '' } },
  { type: 'textarea', label: '多行文本', icon: 'Document', props: { placeholder: '请输入', rows: 4, fieldCode: '' } },
  { type: 'number', label: '数字', icon: 'Coin', props: { placeholder: '请输入', min: 0, max: 999999, precision: 2, fieldCode: '' } },
  { type: 'select', label: '下拉选择', icon: 'ArrowDown', props: { placeholder: '请选择', options: [{ label: '选项1', value: '1' }, { label: '选项2', value: '2' }], fieldCode: '' } },
  { type: 'radio', label: '单选框组', icon: 'CircleCheck', props: { options: [{ label: '选项1', value: '1' }, { label: '选项2', value: '2' }], fieldCode: '' } },
  { type: 'checkbox', label: '复选框组', icon: 'Check', props: { options: [{ label: '选项1', value: '1' }, { label: '选项2', value: '2' }], fieldCode: '' } },
  { type: 'switch', label: '开关', icon: 'Open', props: { activeText: '是', inactiveText: '否', fieldCode: '' } },
  { type: 'datepicker', label: '日期选择', icon: 'Calendar', props: { format: 'YYYY-MM-DD', type: 'date', fieldCode: '' } },
  { type: 'timepicker', label: '时间选择', icon: 'Clock', props: { format: 'HH:mm:ss', fieldCode: '' } },
  { type: 'rate', label: '评分', icon: 'Star', props: { max: 5, allowHalf: true, fieldCode: '' } },
  { type: 'color', label: '颜色选择', icon: 'Brush', props: { fieldCode: '' } },
  { type: 'slider', label: '滑块', icon: 'DCaret', props: { min: 0, max: 100, step: 1, fieldCode: '' } },
  { type: 'upload', label: '文件上传', icon: 'Upload', props: { limit: 5, accept: '', fieldCode: '' } },
  { type: 'cascader', label: '级联选择', icon: 'Connection', props: { placeholder: '请选择', options: [], fieldCode: '' } },
]

const formFields = ref<FormFieldItem[]>([])
const selectedField = ref<FormFieldItem | null>(null)
const previewVisible = ref(false)
const formLabelWidth = ref(100)
const formLabelPosition = ref<'left' | 'right' | 'top'>('right')
const formSize = ref('default')

const historyStack = ref<string[]>([])
const historyIndex = ref(-1)
const canUndo = computed(() => historyIndex.value > 0)
const canRedo = computed(() => historyIndex.value < historyStack.value.length - 1)

function cloneField(item: Omit<FormFieldItem, 'id' | 'rules'>): FormFieldItem {
  return {
    ...deepClone(item),
    id: generateId(),
    rules: [],
  }
}

function handleCanvasAdd() {
  if (formFields.value.length > 0) {
    const field = formFields.value[formFields.value.length - 1]
    if (field) selectedField.value = field
    saveHistory()
  }
}

function selectField(field: FormFieldItem) {
  selectedField.value = field
}

function deleteField(field: FormFieldItem) {
  const idx = formFields.value.findIndex((f) => f.id === field.id)
  if (idx > -1) {
    formFields.value.splice(idx, 1)
    if (selectedField.value?.id === field.id) selectedField.value = null
    saveHistory()
  }
}

function clearForm() {
  formFields.value = []
  selectedField.value = null
  saveHistory()
}

function saveHistory() {
  const json = JSON.stringify(formFields.value)
  historyStack.value = historyStack.value.slice(0, historyIndex.value + 1)
  historyStack.value.push(json)
  historyIndex.value = historyStack.value.length - 1
}

function handleUndo() {
  if (!canUndo.value) return
  historyIndex.value--
  formFields.value = JSON.parse(historyStack.value[historyIndex.value])
  selectedField.value = null
}

function handleRedo() {
  if (!canRedo.value) return
  historyIndex.value++
  formFields.value = JSON.parse(historyStack.value[historyIndex.value])
  selectedField.value = null
}

function handleSave() {
  const schema = {
    fields: formFields.value,
    layout: 'horizontal',
    labelWidth: formLabelWidth.value,
    labelPosition: formLabelPosition.value,
  }
  console.log('Form Schema:', JSON.stringify(schema, null, 2))
  ElMessage.success('保存成功')
}

function handlePreview() {
  previewVisible.value = true
}

function handleExport() {
  const schema = {
    fields: formFields.value,
    layout: 'horizontal',
    labelWidth: formLabelWidth.value,
    labelPosition: formLabelPosition.value,
  }
  const blob = new Blob([JSON.stringify(schema, null, 2)], { type: 'application/json' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = 'form-schema.json'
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
        formFields.value = data.fields || []
        if (data.labelWidth) formLabelWidth.value = data.labelWidth
        if (data.labelPosition) formLabelPosition.value = data.labelPosition
        saveHistory()
        ElMessage.success('导入成功')
      } catch {
        ElMessage.error('导入失败')
      }
    }
    reader.readAsText(file)
  }
  input.click()
}

function addRule() {
  if (selectedField.value) {
    selectedField.value.rules.push({ type: 'required', message: '此字段为必填项', trigger: 'blur' })
  }
}

function removeRule(index: number) {
  selectedField.value?.rules.splice(index, 1)
}

const typeLabelMap: Record<string, string> = {}
fieldTypes.forEach((f) => { typeLabelMap[f.type] = f.label })
</script>

<template>
  <div class="form-designer-container">
    <div class="form-designer-toolbar">
      <div class="toolbar-left">
        <el-button :icon="RefreshLeft" text :disabled="!canUndo" @click="handleUndo">撤销</el-button>
        <el-button :icon="RefreshRight" text :disabled="!canRedo" @click="handleRedo">重做</el-button>
      </div>
      <div class="toolbar-center">
        <span class="toolbar-title">表单设计器</span>
      </div>
      <div class="toolbar-right">
        <el-button :icon="View" @click="handlePreview">预览</el-button>
        <el-button :icon="Download" @click="handleExport">导出JSON</el-button>
        <el-button :icon="Upload" @click="handleImport">导入JSON</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </div>
    </div>

    <div class="form-designer-body">
      <div class="field-palette">
        <div class="palette-title">字段类型</div>
        <draggable
          :list="fieldTypes"
          :group="{ name: 'formFields', pull: 'clone', put: false }"
          :clone="cloneField"
          item-key="type"
          class="palette-grid"
        >
          <template #item="{ element }">
            <div class="palette-item">
              <el-icon :size="18"><component :is="element.icon" /></el-icon>
              <span>{{ element.label }}</span>
            </div>
          </template>
        </draggable>
      </div>

      <div class="form-canvas-wrapper">
        <div class="canvas-config">
          <span>表单配置:</span>
          <el-input-number v-model="formLabelWidth" :min="60" :max="200" :step="10" size="small" style="width: 120px" />
          <span class="config-label">标签宽度</span>
          <el-radio-group v-model="formLabelPosition" size="small">
            <el-radio-button value="left">左对齐</el-radio-button>
            <el-radio-button value="right">右对齐</el-radio-button>
            <el-radio-button value="top">顶部</el-radio-button>
          </el-radio-group>
          <el-button :icon="Delete" text type="danger" size="small" @click="clearForm">清空</el-button>
        </div>
        <div class="form-canvas">
          <draggable
            v-model="formFields"
            :group="{ name: 'formFields', put: true }"
            item-key="id"
            class="canvas-drop-zone"
            ghost-class="canvas-ghost"
            @add="handleCanvasAdd"
          >
            <template #item="{ element }">
              <div
                class="canvas-field"
                :class="{ selected: selectedField?.id === element.id }"
                @click.stop="selectField(element)"
              >
                <div class="field-wrapper">
                  <div class="field-label">
                    <span v-if="element.props.required" class="required-mark">*</span>
                    {{ element.label }}
                  </div>
                  <div class="field-control">
                    <el-input v-if="element.type === 'input'" :placeholder="(element.props.placeholder as string)" disabled size="small" />
                    <el-input v-else-if="element.type === 'textarea'" type="textarea" :rows="2" :placeholder="(element.props.placeholder as string)" disabled size="small" />
                    <el-input-number v-else-if="element.type === 'number'" disabled size="small" controls-position="right" style="width: 100%" />
                    <el-select v-else-if="element.type === 'select'" :placeholder="(element.props.placeholder as string)" disabled size="small" style="width: 100%" />
                    <el-radio-group v-else-if="element.type === 'radio'" disabled size="small">
                      <el-radio v-for="opt in (element.props.options as any[])" :key="opt.value" :value="opt.value">{{ opt.label }}</el-radio>
                    </el-radio-group>
                    <el-checkbox-group v-else-if="element.type === 'checkbox'" disabled size="small">
                      <el-checkbox v-for="opt in (element.props.options as any[])" :key="opt.value" :value="opt.value">{{ opt.label }}</el-checkbox>
                    </el-checkbox-group>
                    <el-switch v-else-if="element.type === 'switch'" disabled size="small" />
                    <el-date-picker v-else-if="element.type === 'datepicker'" disabled size="small" style="width: 100%" />
                    <el-time-picker v-else-if="element.type === 'timepicker'" disabled size="small" style="width: 100%" />
                    <el-rate v-else-if="element.type === 'rate'" disabled size="small" />
                    <el-color-picker v-else-if="element.type === 'color'" disabled size="small" />
                    <el-slider v-else-if="element.type === 'slider'" disabled size="small" />
                    <el-upload v-else-if="element.type === 'upload'" disabled>
                      <el-button size="small" disabled>点击上传</el-button>
                    </el-upload>
                    <el-cascader v-else-if="element.type === 'cascader'" disabled size="small" style="width: 100%" />
                    <div v-else class="field-placeholder">{{ typeLabelMap[element.type] || element.type }}</div>
                  </div>
                </div>
                <div class="field-actions">
                  <el-icon class="action-delete" @click.stop="deleteField(element)"><Delete /></el-icon>
                </div>
              </div>
            </template>
            <template #footer>
              <div v-if="formFields.length === 0" class="canvas-empty">
                <el-icon :size="48" color="#c0c4cc"><Document /></el-icon>
                <p>从左侧拖拽字段到此处</p>
              </div>
            </template>
          </draggable>
        </div>
      </div>

      <div class="field-props">
        <div class="props-title">属性配置</div>
        <div v-if="selectedField" class="props-content">
          <el-form label-width="80px" size="small">
            <el-form-item label="字段类型">
              <el-tag>{{ typeLabelMap[selectedField.type] || selectedField.type }}</el-tag>
            </el-form-item>
            <el-form-item label="标签">
              <el-input v-model="selectedField.label" />
            </el-form-item>
            <el-form-item label="字段编码">
              <el-input v-model="selectedField.props.fieldCode" placeholder="绑定数据字段" />
            </el-form-item>
            <el-form-item v-if="'placeholder' in selectedField.props" label="占位文本">
              <el-input v-model="selectedField.props.placeholder" />
            </el-form-item>
            <el-form-item label="必填">
              <el-switch v-model="selectedField.props.required" />
            </el-form-item>
            <el-form-item label="只读">
              <el-switch v-model="selectedField.props.readonly" />
            </el-form-item>
            <el-form-item label="禁用">
              <el-switch v-model="selectedField.props.disabled" />
            </el-form-item>
            <el-form-item label="隐藏">
              <el-switch v-model="selectedField.props.hidden" />
            </el-form-item>
            <el-form-item v-if="'maxlength' in selectedField.props" label="最大长度">
              <el-input-number v-model="selectedField.props.maxlength" :min="1" style="width: 100%" />
            </el-form-item>
            <el-form-item v-if="'rows' in selectedField.props" label="行数">
              <el-input-number v-model="selectedField.props.rows" :min="1" :max="20" style="width: 100%" />
            </el-form-item>
            <el-form-item v-if="'min' in selectedField.props && selectedField.type !== 'slider'" label="最小值">
              <el-input-number v-model="selectedField.props.min" style="width: 100%" />
            </el-form-item>
            <el-form-item v-if="'max' in selectedField.props && selectedField.type !== 'slider'" label="最大值">
              <el-input-number v-model="selectedField.props.max" style="width: 100%" />
            </el-form-item>
            <el-form-item label="默认值">
              <el-input v-model="selectedField.props.defaultValue" placeholder="请输入默认值" />
            </el-form-item>

            <el-divider>选项配置</el-divider>
            <div v-if="'options' in selectedField.props" class="options-editor">
              <div v-for="(opt, idx) in (selectedField.props.options as any[])" :key="idx" class="option-row">
                <el-input v-model="opt.label" placeholder="标签" size="small" style="width: 45%" />
                <el-input v-model="opt.value" placeholder="值" size="small" style="width: 45%" />
                <el-icon class="option-delete" @click="(selectedField.props.options as any[]).splice(idx, 1)"><Delete /></el-icon>
              </div>
              <el-button size="small" @click="(selectedField.props.options as any[]).push({ label: '', value: '' })">添加选项</el-button>
            </div>

            <el-divider>校验规则</el-divider>
            <div class="rules-editor">
              <div v-for="(rule, idx) in selectedField.rules" :key="idx" class="rule-row">
                <el-select v-model="rule.type" size="small" style="width: 100px">
                  <el-option label="必填" value="required" />
                  <el-option label="邮箱" value="email" />
                  <el-option label="手机号" value="phone" />
                  <el-option label="自定义" value="custom" />
                </el-select>
                <el-input v-model="rule.message" placeholder="提示信息" size="small" style="flex: 1" />
                <el-icon class="rule-delete" @click="removeRule(idx)"><Delete /></el-icon>
              </div>
              <el-button size="small" @click="addRule">添加规则</el-button>
            </div>
          </el-form>
        </div>
        <div v-else class="props-empty">
          <el-icon :size="40" color="#c0c4cc"><Setting /></el-icon>
          <p>请选择字段</p>
        </div>
      </div>
    </div>

    <el-dialog v-model="previewVisible" title="表单预览" width="680px" destroy-on-close>
      <el-form
        :label-width="formLabelWidth + 'px'"
        :label-position="formLabelPosition"
        :size="formSize as any"
      >
        <template v-for="field in formFields" :key="field.id">
          <el-form-item :label="field.label" :required="!!field.props.required">
            <el-input v-if="field.type === 'input'" :placeholder="(field.props.placeholder as string)" :maxlength="(field.props.maxlength as number)" clearable />
            <el-input v-else-if="field.type === 'textarea'" type="textarea" :rows="(field.props.rows as number)" :placeholder="(field.props.placeholder as string)" />
            <el-input-number v-else-if="field.type === 'number'" :min="(field.props.min as number)" :max="(field.props.max as number)" :precision="(field.props.precision as number)" controls-position="right" style="width: 100%" />
            <el-select v-else-if="field.type === 'select'" :placeholder="(field.props.placeholder as string)" style="width: 100%">
              <el-option v-for="opt in (field.props.options as any[])" :key="opt.value" :label="opt.label" :value="opt.value" />
            </el-select>
            <el-radio-group v-else-if="field.type === 'radio'">
              <el-radio v-for="opt in (field.props.options as any[])" :key="opt.value" :value="opt.value">{{ opt.label }}</el-radio>
            </el-radio-group>
            <el-checkbox-group v-else-if="field.type === 'checkbox'">
              <el-checkbox v-for="opt in (field.props.options as any[])" :key="opt.value" :value="opt.value">{{ opt.label }}</el-checkbox>
            </el-checkbox-group>
            <el-switch v-else-if="field.type === 'switch'" :active-text="(field.props.activeText as string)" :inactive-text="(field.props.inactiveText as string)" />
            <el-date-picker v-else-if="field.type === 'datepicker'" :type="(field.props.type as any)" :format="(field.props.format as string)" style="width: 100%" />
            <el-time-picker v-else-if="field.type === 'timepicker'" :format="(field.props.format as string)" style="width: 100%" />
            <el-rate v-else-if="field.type === 'rate'" :max="(field.props.max as number)" :allow-half="(field.props.allowHalf as boolean)" />
            <el-color-picker v-else-if="field.type === 'color'" />
            <el-slider v-else-if="field.type === 'slider'" :min="(field.props.min as number)" :max="(field.props.max as number)" :step="(field.props.step as number)" />
            <el-upload v-else-if="field.type === 'upload'" :limit="(field.props.limit as number)">
              <el-button>点击上传</el-button>
            </el-upload>
          </el-form-item>
        </template>
      </el-form>
    </el-dialog>
  </div>
</template>

<style lang="scss" scoped>
.form-designer-container {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 112px);
  margin: -20px;
  background: #f0f2f5;
}

.form-designer-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 48px;
  padding: 0 16px;
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
  flex-shrink: 0;

  .toolbar-title {
    font-size: 16px;
    font-weight: 600;
    color: #303133;
  }
}

.form-designer-body {
  display: flex;
  flex: 1;
  overflow: hidden;
}

.field-palette {
  width: 240px;
  background: #fff;
  border-right: 1px solid #e4e7ed;
  flex-shrink: 0;

  .palette-title {
    padding: 12px 16px;
    font-size: 14px;
    font-weight: 600;
    color: #303133;
    border-bottom: 1px solid #f0f2f5;
  }

  .palette-grid {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 8px;
    padding: 12px;
    min-height: 60px;
  }

  .palette-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 4px;
    padding: 10px 6px;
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
  }
}

.form-canvas-wrapper {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.canvas-config {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 16px;
  background: #fff;
  border-bottom: 1px solid #f0f2f5;
  font-size: 13px;
  color: #606266;

  .config-label {
    color: #909399;
  }
}

.form-canvas {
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
  padding: 20px;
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

.canvas-field {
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

  .field-wrapper {
    display: flex;
    align-items: flex-start;
    gap: 12px;

    .field-label {
      width: 100px;
      text-align: right;
      font-size: 13px;
      color: #606266;
      flex-shrink: 0;
      line-height: 32px;

      .required-mark {
        color: #f56c6c;
        margin-right: 2px;
      }
    }

    .field-control {
      flex: 1;
      pointer-events: none;
    }
  }

  .field-actions {
    position: absolute;
    top: 4px;
    right: 4px;
    display: none;

    .action-delete {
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

  &:hover .field-actions {
    display: block;
  }
}

.canvas-ghost {
  opacity: 0.5;
  border: 2px dashed #409eff !important;
  background: #ecf5ff !important;
}

.field-placeholder {
  padding: 8px;
  text-align: center;
  color: #909399;
  font-size: 13px;
  background: #f5f7fa;
  border-radius: 4px;
}

.field-props {
  width: 300px;
  background: #fff;
  border-left: 1px solid #e4e7ed;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;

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

.options-editor {
  .option-row {
    display: flex;
    align-items: center;
    gap: 6px;
    margin-bottom: 6px;

    .option-delete {
      cursor: pointer;
      color: #f56c6c;
      &:hover { background: #fef0f0; border-radius: 4px; }
    }
  }
}

.rules-editor {
  .rule-row {
    display: flex;
    align-items: center;
    gap: 6px;
    margin-bottom: 6px;

    .rule-delete {
      cursor: pointer;
      color: #f56c6c;
      &:hover { background: #fef0f0; border-radius: 4px; }
    }
  }
}
</style>
