export interface UserInfo {
  id: string
  username: string
  nickname: string
  avatar: string
  email: string
  phone: string
  status: number
  tenantId: string
  roles: string[]
  permissions: string[]
  menus?: unknown[]
}

export interface LoginRequest {
  username: string
  password: string
  rememberMe?: boolean
}

export interface LoginResponse {
  accessToken: string
  refreshToken: string
  expiresIn: number
  tokenType: string
  userId: number
  username: string
  nickname: string
  tenantId: number
  roles: string[]
}

export interface Application {
  id: string
  name: string
  code: string
  description: string
  icon: string
  status: 'draft' | 'published' | 'stopped'
  version: string
  tenantId: string
  createdBy: string
  createdAt: string
  updatedAt: string
}

export interface Page {
  id: string
  applicationId: string
  name: string
  code: string
  type: 'list' | 'form' | 'dashboard' | 'custom'
  schema: Record<string, unknown>
  parentId: string
  sort: number
  status: number
  createdAt: string
  updatedAt: string
}

export interface DataModel {
  id: string
  name: string
  code: string
  tableName: string
  description: string
  applicationId: string
  fields: DataField[]
  status: 'draft' | 'published'
  version: number
  createdAt: string
  updatedAt: string
}

export interface DataField {
  id: string
  modelId: string
  name: string
  code: string
  type: 'varchar' | 'int' | 'bigint' | 'decimal' | 'datetime' | 'text' | 'json' | 'boolean'
  length: number
  precision: number
  isPk: boolean
  isRequired: boolean
  isUnique: boolean
  isIndex: boolean
  defaultValue: string
  description: string
  sort: number
}

export interface FormSchema {
  id: string
  name: string
  code: string
  applicationId: string
  modelId: string
  schema: FormSchemaDefinition
  version: number
  status: 'draft' | 'published'
  createdAt: string
  updatedAt: string
}

export interface FormSchemaDefinition {
  fields: FormField[]
  layout: string
  labelWidth: number
  labelPosition: 'left' | 'right' | 'top'
}

export interface FormField {
  id: string
  type: string
  label: string
  code: string
  required: boolean
  placeholder: string
  defaultValue: unknown
  readonly: boolean
  disabled: boolean
  hidden: boolean
  rules: FormFieldRule[]
  props: Record<string, unknown>
  children?: FormField[]
}

export interface FormFieldRule {
  type: string
  message: string
  trigger: string
  value?: unknown
  pattern?: string
  min?: number
  max?: number
}

export interface ProcessDefinition {
  id: string
  name: string
  code: string
  applicationId: string
  nodes: ProcessNode[]
  edges: ProcessEdge[]
  status: 'draft' | 'published'
  version: number
  createdAt: string
  updatedAt: string
}

export interface ProcessNode {
  id: string
  type: 'start' | 'end' | 'userTask' | 'serviceTask' | 'gateway'
  name: string
  x: number
  y: number
  properties: Record<string, unknown>
}

export interface ProcessEdge {
  id: string
  sourceId: string
  targetId: string
  condition: string
}

export interface ProcessInstance {
  id: string
  definitionId: string
  businessKey: string
  status: 'running' | 'completed' | 'suspended' | 'terminated'
  currentNode: string
  startedAt: string
  completedAt: string
}

export interface ProcessTask {
  id: string
  instanceId: string
  nodeId: string
  nodeName: string
  assignee: string
  status: 'pending' | 'completed' | 'cancelled'
  createdAt: string
  completedAt: string
}

export interface Dashboard {
  id: string
  name: string
  code: string
  applicationId: string
  charts: Chart[]
  layout: Record<string, unknown>
  createdAt: string
  updatedAt: string
}

export interface Chart {
  id: string
  name: string
  type: 'bar' | 'line' | 'pie' | 'radar' | 'scatter' | 'gauge' | 'funnel'
  dataSource: string
  config: Record<string, unknown>
  position: { x: number; y: number; w: number; h: number }
}

export interface Result<T = unknown> {
  code: number
  message: string
  data: T
}

export interface PageResult<T = unknown> {
  list: T[]
  total: number
  page: number
  pageSize: number
}

export interface Menu {
  id: string
  parentId: string
  name: string
  code: string
  type: 'directory' | 'menu' | 'button'
  path: string
  component: string
  icon: string
  sort: number
  visible: boolean
  status: number
  children?: Menu[]
  createdAt?: string
  updatedAt?: string
}

export interface Role {
  id: string
  name: string
  code: string
  description: string
  menuIds: string[]
  status: number
  createdAt: string
  updatedAt: string
}

export interface Tenant {
  id: string
  name: string
  code: string
  contactName: string
  contactPhone: string
  contactEmail: string
  status: number
  expireAt: string
  quota: TenantQuota
  createdAt: string
  updatedAt: string
}

export interface TenantQuota {
  maxUsers: number
  maxApplications: number
  maxDataModels: number
  storageLimit: number
}
