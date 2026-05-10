<script setup lang="ts">
import { ref, reactive, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage } from 'element-plus'
import { generateId } from '@/utils'
import { Plus, Delete, Connection, Upload } from '@element-plus/icons-vue'

interface ProcessNode {
  id: string
  type: 'start' | 'end' | 'userTask' | 'serviceTask' | 'gateway'
  name: string
  x: number
  y: number
  properties: Record<string, unknown>
}

interface ProcessEdge {
  id: string
  sourceId: string
  targetId: string
  condition: string
}

const nodes = ref<ProcessNode[]>([
  { id: generateId(), type: 'start', name: '开始', x: 100, y: 200, properties: {} },
  { id: generateId(), type: 'userTask', name: '审批人', x: 300, y: 200, properties: { assignee: '' } },
  { id: generateId(), type: 'end', name: '结束', x: 500, y: 200, properties: {} },
])

const edges = ref<ProcessEdge[]>([
  { id: generateId(), sourceId: nodes.value[0].id, targetId: nodes.value[1].id, condition: '' },
  { id: generateId(), sourceId: nodes.value[1].id, targetId: nodes.value[2].id, condition: '' },
])

const selectedNode = ref<ProcessNode | null>(null)
const connecting = ref(false)
const connectSource = ref<string>('')
const dragging = ref(false)
const dragOffset = reactive({ x: 0, y: 0 })
const dragNodeId = ref('')

const canvasRef = ref<HTMLDivElement>()
const svgRef = ref<SVGSVGElement>()

const nodeTypeConfig: Record<string, { color: string; icon: string; label: string }> = {
  start: { color: '#67c23a', icon: 'VideoPlay', label: '开始节点' },
  end: { color: '#f56c6c', icon: 'SwitchButton', label: '结束节点' },
  userTask: { color: '#409eff', icon: 'User', label: '用户任务' },
  serviceTask: { color: '#e6a23c', icon: 'Monitor', label: '服务任务' },
  gateway: { color: '#909399', icon: 'Share', label: '网关' },
}

function addNode(type: ProcessNode['type']) {
  const config = nodeTypeConfig[type]
  const node: ProcessNode = {
    id: generateId(),
    type,
    name: config.label,
    x: 200 + Math.random() * 200,
    y: 100 + Math.random() * 200,
    properties: type === 'userTask' ? { assignee: '' } : type === 'gateway' ? { type: 'exclusive' } : {},
  }
  nodes.value.push(node)
  selectedNode.value = node
}

function deleteNode(node: ProcessNode) {
  if (node.type === 'start') {
    ElMessage.warning('不能删除开始节点')
    return
  }
  const idx = nodes.value.findIndex((n) => n.id === node.id)
  if (idx > -1) {
    nodes.value.splice(idx, 1)
    edges.value = edges.value.filter((e) => e.sourceId !== node.id && e.targetId !== node.id)
    if (selectedNode.value?.id === node.id) selectedNode.value = null
  }
}

function selectNode(node: ProcessNode) {
  selectedNode.value = node
  connecting.value = false
}

function startConnect(nodeId: string) {
  connecting.value = true
  connectSource.value = nodeId
}

function completeConnect(targetId: string) {
  if (!connecting.value || !connectSource.value) return
  if (connectSource.value === targetId) return
  const exists = edges.value.find((e) => e.sourceId === connectSource.value && e.targetId === targetId)
  if (exists) {
    ElMessage.warning('连接已存在')
    return
  }
  edges.value.push({
    id: generateId(),
    sourceId: connectSource.value,
    targetId: targetId,
    condition: '',
  })
  connecting.value = false
  connectSource.value = ''
}

function deleteEdge(edge: ProcessEdge) {
  const idx = edges.value.findIndex((e) => e.id === edge.id)
  if (idx > -1) edges.value.splice(idx, 1)
}

function handleCanvasClick() {
  selectedNode.value = null
  connecting.value = false
}

function startDrag(event: MouseEvent, node: ProcessNode) {
  if (connecting.value) return
  dragging.value = true
  dragNodeId.value = node.id
  const rect = (canvasRef.value as HTMLDivElement).getBoundingClientRect()
  dragOffset.x = event.clientX - rect.left - node.x
  dragOffset.y = event.clientY - rect.top - node.y
  selectedNode.value = node
  event.preventDefault()
}

function handleMouseMove(event: MouseEvent) {
  if (!dragging.value || !canvasRef.value) return
  const rect = canvasRef.value.getBoundingClientRect()
  const node = nodes.value.find((n) => n.id === dragNodeId.value)
  if (node) {
    node.x = Math.max(0, event.clientX - rect.left - dragOffset.x)
    node.y = Math.max(0, event.clientY - rect.top - dragOffset.y)
  }
}

function handleMouseUp() {
  dragging.value = false
  dragNodeId.value = ''
}

function handleSave() {
  const definition = { nodes: nodes.value, edges: edges.value }
  console.log('Process Definition:', JSON.stringify(definition, null, 2))
  ElMessage.success('保存成功')
}

function handlePublish() {
  ElMessage.success('发布成功')
}

function getNodeCenter(node: ProcessNode) {
  const w = node.type === 'gateway' ? 50 : 140
  const h = 50
  return { x: node.x + w / 2, y: node.y + h / 2 }
}

function getEdgePath(edge: ProcessEdge) {
  const source = nodes.value.find((n) => n.id === edge.sourceId)
  const target = nodes.value.find((n) => n.id === edge.targetId)
  if (!source || !target) return ''
  const s = getNodeCenter(source)
  const t = getNodeCenter(target)
  const cx = (s.x + t.x) / 2
  return `M ${s.x} ${s.y} C ${cx} ${s.y}, ${cx} ${t.y}, ${t.x} ${t.y}`
}

onMounted(() => {
  window.addEventListener('mousemove', handleMouseMove)
  window.addEventListener('mouseup', handleMouseUp)
})

onBeforeUnmount(() => {
  window.removeEventListener('mousemove', handleMouseMove)
  window.removeEventListener('mouseup', handleMouseUp)
})
</script>

<template>
  <div class="process-designer-container">
    <div class="process-toolbar">
      <div class="toolbar-left">
        <span class="toolbar-title">流程设计器</span>
      </div>
      <div class="toolbar-center">
        <el-button @click="addNode('start')" :disabled="nodes.some(n => n.type === 'start')">
          <el-icon><VideoPlay /></el-icon>开始节点
        </el-button>
        <el-button @click="addNode('userTask')">
          <el-icon><User /></el-icon>用户任务
        </el-button>
        <el-button @click="addNode('serviceTask')">
          <el-icon><Monitor /></el-icon>服务任务
        </el-button>
        <el-button @click="addNode('gateway')">
          <el-icon><Share /></el-icon>网关
        </el-button>
        <el-button @click="addNode('end')" :disabled="nodes.some(n => n.type === 'end')">
          <el-icon><SwitchButton /></el-icon>结束节点
        </el-button>
      </div>
      <div class="toolbar-right">
        <el-button type="primary" @click="handleSave">保存</el-button>
        <el-button type="success" @click="handlePublish">发布</el-button>
      </div>
    </div>

    <div class="process-body">
      <div class="process-canvas" ref="canvasRef" @click.self="handleCanvasClick">
        <svg class="edges-layer" ref="svgRef">
          <defs>
            <marker id="arrowhead" markerWidth="10" markerHeight="7" refX="10" refY="3.5" orient="auto">
              <polygon points="0 0, 10 3.5, 0 7" fill="#909399" />
            </marker>
          </defs>
          <g v-for="edge in edges" :key="edge.id" class="edge-group" @click.stop="deleteEdge(edge)">
            <path :d="getEdgePath(edge)" fill="none" stroke="#909399" stroke-width="2" marker-end="url(#arrowhead)" class="edge-path" />
            <path :d="getEdgePath(edge)" fill="none" stroke="transparent" stroke-width="12" class="edge-hit" />
            <text v-if="edge.condition" :x="(getNodeCenter(nodes.find(n => n.id === edge.sourceId) || nodes[0]).x + getNodeCenter(nodes.find(n => n.id === edge.targetId) || nodes[0]).x) / 2" :y="(getNodeCenter(nodes.find(n => n.id === edge.sourceId) || nodes[0]).y + getNodeCenter(nodes.find(n => n.id === edge.targetId) || nodes[0]).y) / 2 - 8" text-anchor="middle" fill="#909399" font-size="12">{{ edge.condition }}</text>
          </g>
        </svg>

        <div
          v-for="node in nodes"
          :key="node.id"
          class="process-node"
          :class="[`node-${node.type}`, { selected: selectedNode?.id === node.id }]"
          :style="{ left: node.x + 'px', top: node.y + 'px' }"
          @mousedown="startDrag($event, node)"
          @click.stop="selectNode(node)"
        >
          <div class="node-icon" :style="{ background: nodeTypeConfig[node.type].color }">
            <el-icon :size="20" color="#fff"><component :is="nodeTypeConfig[node.type].icon" /></el-icon>
          </div>
          <div class="node-name">{{ node.name }}</div>
          <div class="node-ports">
            <div class="port port-in" @click.stop="completeConnect(node.id)" :class="{ active: connecting }"></div>
            <div class="port port-out" @click.stop="startConnect(node.id)"></div>
          </div>
        </div>

        <div v-if="connecting" class="connecting-hint">
          点击目标节点的输入端口完成连接
        </div>
      </div>

      <div class="process-props">
        <div class="props-title">属性配置</div>
        <div v-if="selectedNode" class="props-content">
          <el-form label-width="80px" size="small">
            <el-form-item label="节点类型">
              <el-tag :color="nodeTypeConfig[selectedNode.type].color" effect="dark" style="border: none">
                {{ nodeTypeConfig[selectedNode.type].label }}
              </el-tag>
            </el-form-item>
            <el-form-item label="节点名称">
              <el-input v-model="selectedNode.name" />
            </el-form-item>
            <el-form-item v-if="selectedNode.type === 'userTask'" label="处理人">
              <el-input v-model="selectedNode.properties.assignee" placeholder="请输入处理人" />
            </el-form-item>
            <el-form-item v-if="selectedNode.type === 'serviceTask'" label="服务地址">
              <el-input v-model="selectedNode.properties.serviceUrl" placeholder="请输入服务地址" />
            </el-form-item>
            <el-form-item v-if="selectedNode.type === 'gateway'" label="网关类型">
              <el-select v-model="selectedNode.properties.type" style="width: 100%">
                <el-option label="排他网关" value="exclusive" />
                <el-option label="并行网关" value="parallel" />
                <el-option label="包容网关" value="inclusive" />
              </el-select>
            </el-form-item>
            <el-form-item label="备注">
              <el-input v-model="selectedNode.properties.remark" type="textarea" :rows="3" placeholder="请输入备注" />
            </el-form-item>
            <el-form-item v-if="selectedNode.type !== 'start'">
              <el-button type="danger" :icon="Delete" @click="deleteNode(selectedNode)">删除节点</el-button>
            </el-form-item>
          </el-form>

          <el-divider>连线配置</el-divider>
          <div class="edges-config">
            <div v-for="edge in edges.filter(e => e.sourceId === selectedNode!.id)" :key="edge.id" class="edge-config-item">
              <span class="edge-label">→ {{ nodes.find(n => n.id === edge.targetId)?.name }}</span>
              <el-input v-model="edge.condition" placeholder="条件表达式" size="small" />
              <el-icon class="edge-delete" @click="deleteEdge(edge)"><Delete /></el-icon>
            </div>
            <el-empty v-if="!edges.some(e => e.sourceId === selectedNode!.id)" description="无出线" :image-size="40" />
          </div>
        </div>
        <div v-else class="props-empty">
          <el-icon :size="40" color="#c0c4cc"><Setting /></el-icon>
          <p>请选择节点</p>
        </div>
      </div>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.process-designer-container {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 112px);
  margin: -20px;
  background: #f0f2f5;
}

.process-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 56px;
  padding: 0 16px;
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
  flex-shrink: 0;

  .toolbar-title {
    font-size: 16px;
    font-weight: 600;
    color: #303133;
  }

  .toolbar-center {
    display: flex;
    gap: 8px;
  }
}

.process-body {
  display: flex;
  flex: 1;
  overflow: hidden;
}

.process-canvas {
  flex: 1;
  position: relative;
  overflow: auto;
  background:
    linear-gradient(90deg, #f0f0f0 1px, transparent 1px),
    linear-gradient(#f0f0f0 1px, transparent 1px);
  background-size: 20px 20px;
  min-height: 600px;
}

.edges-layer {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;

  .edge-group {
    pointer-events: auto;
    cursor: pointer;

    .edge-path {
      transition: stroke 0.2s;
    }

    .edge-hit {
      cursor: pointer;
    }

    &:hover .edge-path {
      stroke: #f56c6c;
      stroke-width: 3;
    }
  }
}

.process-node {
  position: absolute;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  padding: 10px;
  border-radius: 8px;
  background: #fff;
  border: 2px solid #e4e7ed;
  cursor: move;
  transition: box-shadow 0.2s;
  min-width: 140px;
  user-select: none;

  &.node-start,
  &.node-end {
    min-width: 100px;
    border-radius: 50px;
  }

  &.node-gateway {
    min-width: 50px;
    transform: rotate(0deg);
  }

  &.selected {
    border-color: #409eff;
    box-shadow: 0 0 0 3px rgba(64, 158, 255, 0.2);
  }

  &:hover {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  }

  .node-icon {
    width: 36px;
    height: 36px;
    border-radius: 8px;
    display: flex;
    align-items: center;
    justify-content: center;
  }

  .node-name {
    font-size: 13px;
    font-weight: 500;
    color: #303133;
    white-space: nowrap;
  }

  .node-ports {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    pointer-events: none;

    .port {
      position: absolute;
      width: 12px;
      height: 12px;
      border-radius: 50%;
      background: #dcdfe6;
      border: 2px solid #fff;
      pointer-events: auto;
      transition: all 0.2s;

      &:hover {
        background: #409eff;
        transform: scale(1.3);
      }

      &.active {
        background: #67c23a;
        animation: pulse 1s infinite;
      }
    }

    .port-in {
      top: 50%;
      left: -6px;
      transform: translateY(-50%);
      &:hover { transform: translateY(-50%) scale(1.3); }
    }

    .port-out {
      top: 50%;
      right: -6px;
      transform: translateY(-50%);
      &:hover { transform: translateY(-50%) scale(1.3); }
    }
  }
}

@keyframes pulse {
  0%, 100% { box-shadow: 0 0 0 0 rgba(103, 194, 58, 0.4); }
  50% { box-shadow: 0 0 0 6px rgba(103, 194, 58, 0); }
}

.connecting-hint {
  position: absolute;
  bottom: 20px;
  left: 50%;
  transform: translateX(-50%);
  padding: 8px 20px;
  background: rgba(64, 158, 255, 0.9);
  color: #fff;
  border-radius: 20px;
  font-size: 13px;
  z-index: 10;
}

.process-props {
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

.edges-config {
  .edge-config-item {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 8px;

    .edge-label {
      font-size: 12px;
      color: #606266;
      white-space: nowrap;
    }

    .edge-delete {
      cursor: pointer;
      color: #f56c6c;
      &:hover { background: #fef0f0; border-radius: 4px; }
    }
  }
}
</style>
