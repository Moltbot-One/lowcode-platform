# 企业级低代码应用开发平台 - 系统架构设计文档

## 版本信息

| 项目 | 内容 |
|------|------|
| 文档版本 | v1.0.0 |
| 编写日期 | 2026-05-02 |
| 文档状态 | 正式发布 |
| 适用范围 | 企业级低代码平台（Enterprise Low-Code Platform, ELCP）|

---

## 目录

1. [概述](#1-概述)
2. [系统总体架构](#2-系统总体架构)
3. [技术架构设计](#3-技术架构设计)
4. [数据架构设计](#4-数据架构设计)
5. [安全架构设计](#5-安全架构设计)
6. [部署架构设计](#6-部署架构设计)
7. [总结](#7-总结)

---

## 1. 概述

### 1.1 项目背景

随着企业数字化转型进程加速，传统软件开发模式面临着交付周期长、成本高、技术门槛高等诸多挑战。低代码开发平台作为一种革新性的软件开发方式，通过可视化建模、拖拽式组件、预置模板等技术手段，大幅降低应用开发的技术门槛，显著提升交付效率。

本系统旨在构建一套面向大型企业级应用场景的低代码应用开发平台（Enterprise Low-Code Platform，简称ELCP），支持复杂业务场景的快速构建、企业级安全合规要求、高并发高性能的分布式部署能力。

### 1.2 设计目标

**功能性目标：**

- 支持可视化应用设计器，涵盖表单、流程、报表、数据模型等核心设计能力
- 提供丰富的预置组件库，包括基础UI组件、业务组件、图表组件等
- 支持多租户架构，实现数据隔离与资源配额管理
- 提供完整的应用生命周期管理（ALM），涵盖开发、测试、发布、运维

**非功能性目标：**

- **高性能**：支持万级并发用户，页面响应时间低于500ms
- **高可用**：系统可用性达到99.99%，RTO（恢复时间目标）小于5分钟
- **可扩展性**：支持水平扩展，计算/存储资源可弹性伸缩
- **安全性**：通过等保三级认证，支持国密算法加密

### 1.3 约束条件

**技术约束：**

- 支持国产化信创环境，兼容主流国产操作系统、数据库、中间件
- 前后端技术栈需符合主流技术标准，便于团队建设与生态集成
- 云服务优先采用公有云IaaS层能力，保持云厂商中立性

**业务约束：**

- 支持多组织、多角色、多权限的复杂授权模型
- 满足审计合规要求，提供完整的操作日志与数据血缘追溯能力
- 支持与企业现有IT资产（LDAP、AD、SSO、ERP、CRM等）无缝集成

---

## 2. 系统总体架构

### 2.1 架构设计原则

本系统采用**分层架构**与**微服务架构**相结合的设计模式，遵循以下核心设计原则：

**1. 单一职责原则（SRP）**
每个服务、模块、组件只负责一项明确的业务功能或技术能力，降低耦合度，提升可维护性。

**2. 开闭原则（OCP）**
系统架构应具有良好的扩展性，支持通过增加新模块或配置新组件来扩展功能，而非修改现有代码。

**3. 依赖倒置原则（DIP）**
高层模块不应依赖于低层模块的实现细节，而是通过抽象接口（API、SPI）进行交互，便于技术栈替换与升级。

**4. 关注点分离（SoC）**
将业务逻辑、数据持久化、界面呈现、横切关注点（安全、日志、监控）分离到不同的架构层次或服务中，提升代码清晰度。

### 2.2 架构层次划分

本系统总体架构划分为**六层**，从下至上依次为：

```
┌─────────────────────────────────────────────────────────────────┐
│                    第六层：访问接入层                              │
│   (Web Portal / Mobile App / Open API / Desktop IDE)           │
├─────────────────────────────────────────────────────────────────┤
│                    第五层：应用服务层                              │
│   (Design Service / Runtime Service / Process Service /       │
│    Data Service / Report Service / Integration Service)        │
├─────────────────────────────────────────────────────────────────┤
│                    第四层：核心引擎层                              │
│   (Form Engine / Process Engine / Rule Engine / Report       │
│    Engine / Script Engine / Query Engine)                      │
├─────────────────────────────────────────────────────────────────┤
│                    第三层：平台能力层                              │
│   (Metadata Management / Multi-tenancy / Security / Audit /    │
│    Message Queue / Scheduler / Cache / Search)                 │
├─────────────────────────────────────────────────────────────────┤
│                    第二层：基础设施层                              │
│   (Compute / Storage / Network / Container / Orchestration)    │
├─────────────────────────────────────────────────────────────────┤
│                    第一层：外部集成层                              │
│   (Enterprise Systems / Cloud Services / Third-party APIs)     │
└─────────────────────────────────────────────────────────────────┘
```

### 2.3 架构图（Mermaid格式）

```mermaid
graph TB
    subgraph "第六层：访问接入层"
        A1[Web Portal<br/>React/Vue]
        A2[Mobile App<br/>RN/Flutter]
        A3[Open API<br/>REST/GraphQL]
        A4[Desktop IDE<br/>Electron]
    end

    subgraph "第五层：应用服务层"
        B1[设计服务<br/>Design Service]
        B2[运行服务<br/>Runtime Service]
        B3[流程服务<br/>Process Service]
        B4[数据服务<br/>Data Service]
        B5[报表服务<br/>Report Service]
        B6[集成服务<br/>Integration Service]
    end

    subgraph "第四层：核心引擎层"
        C1[表单引擎<br/>Form Engine]
        C2[流程引擎<br/>Process Engine]
        C3[规则引擎<br/>Rule Engine]
        C4[报表引擎<br/>Report Engine]
        C5[脚本引擎<br/>Script Engine]
        C6[查询引擎<br/>Query Engine]
    end

    subgraph "第三层：平台能力层"
        D1[元数据管理<br/>Metadata]
        D2[多租户<br/>Multi-tenancy]
        D3[安全中心<br/>Security]
        D4[审计日志<br/>Audit Log]
        D5[消息队列<br/>MQ]
        D6[调度中心<br/>Scheduler]
        D7[缓存层<br/>Cache]
        D8[搜索引擎<br/>Search]
    end

    subgraph "第二层：基础设施层"
        E1[计算资源<br/>Compute]
        E2[存储资源<br/>Storage]
        E3[网络资源<br/>Network]
        E4[容器化<br/>Container]
        E5[编排调度<br/>Orchestration]
    end

    subgraph "第一层：外部集成层"
        F1[企业系统<br/>ERP/CRM/OA]
        F2[云服务<br/>AWS/Aliyun]
        F3[第三方API<br/>支付/短信/地图]
    end

    A1 --> B1
    A2 --> B2
    A3 --> B6
    A4 --> B1

    B1 --> C1
    B2 --> C1
    B3 --> C2
    B4 --> C6
    B5 --> C4
    B6 --> F1
    B6 --> F2
    B6 --> F3

    C1 --> D1
    C2 --> D5
    C3 --> D7
    C4 --> D8
    C5 --> D7
    C6 --> D7

    D1 --> E2
    D2 --> E1
    D3 --> E4
    D4 --> E2
    D5 --> E3
    D6 --> E1
    D7 --> E2
    D8 --> E2

    E1 --> F2
    E2 --> F2
    E3 --> F2
```

### 2.4 核心组件说明

**访问接入层（第六层）**

该层提供多样化的用户访问入口，满足不同场景下的平台使用需求：

- **Web Portal**：基于React/Vue3构建的现代化响应式管理界面，支持设计器、管理后台、应用门户三合一访问模式
- **Mobile App**：基于React Native/Flutter开发的跨平台移动客户端，支持iOS/Android双端，提供离线缓存与消息推送能力
- **Open API**：对外提供RESTful API与GraphQL接口，支持OAuth2.0认证，便于第三方系统集成
- **Desktop IDE**：基于Electron构建的桌面设计器，提供离线设计能力与高性能的复杂页面编辑体验

**应用服务层（第五层）**

该层以微服务架构组织业务能力，每个服务独立部署、独立扩展：

- **设计服务（Design Service）**：提供元数据设计、表单设计、流程设计、报表设计等核心设计能力
- **运行服务（Runtime Service）**：负责已发布应用的运行时渲染、数据交互、业务逻辑执行
- **流程服务（Process Service）**：提供BPMN2.0标准的工作流引擎，支持会签、转办、委托等复杂流程模式
- **数据服务（Data Service）**：提供数据建模、数据存储、数据查询、数据同步等全生命周期管理能力
- **报表服务（Report Service）**：提供多维度数据分析、可视化图表、中国式复杂报表设计能力
- **集成服务（Integration Service）**：提供与企业内外部系统的连接能力，支持API编排、数据映射、协议转换

**核心引擎层（第四层）**

该层封装底层技术实现，为上层提供统一的抽象接口：

- **表单引擎（Form Engine）**：实现动态表单渲染引擎，支持JSON Schema驱动的表单定义与运行时解析
- **流程引擎（Process Engine）**：基于Activiti/Flowable实现，支持BPMN2.0标准，提供高性能的流程执行能力
- **规则引擎（Rule Engine）**：集成Drools/Aviator等规则引擎，支持DRL规则定义与动态热加载
- **报表引擎（Report Engine）**：基于JasperReports/echarts实现，支持复杂报表设计与数据可视化
- **脚本引擎（Script Engine）**：提供Groovy/JavaScript脚本执行环境，支持自定义业务逻辑扩展
- **查询引擎（Query Engine）**：实现通用查询构建器，支持SQL/NoSQL统一查询抽象与性能优化

**平台能力层（第三层）**

该层提供横向支撑能力，为全平台提供通用服务：

- **元数据管理（Metadata Management）**：提供统一元数据模型定义、版本管理、依赖分析能力
- **多租户架构（Multi-tenancy）**：实现基于Schema隔离或行级隔离的多租户模型，支持资源配额管理
- **安全中心（Security Center）**：提供身份认证、权限控制、数据加密、安全审计等全栈安全能力
- **审计日志（Audit Log）**：记录全量操作日志，支持合规审计与操作追溯
- **消息队列（Message Queue）**：基于RocketMQ/Kafka实现异步消息处理，支持事件驱动架构
- **调度中心（Scheduler）**：提供分布式任务调度能力，支持定时任务、延时任务、任务编排
- **缓存层（Cache）**：基于Redis Cluster实现多级缓存，支持分布式锁与热点数据缓存
- **搜索引擎（Search）**：基于Elasticsearch实现全文检索，支持多维度聚合分析

**基础设施层（第二层）**

该层提供底层技术基础设施支持：

- **计算资源（Compute）**：提供虚拟机、容器、Serverless等多样化计算能力
- **存储资源（Storage）**：提供对象存储、块存储、文件存储、数据库存储等多类型存储服务
- **网络资源（Network）**：提供VPC、负载均衡、CDN、DNS等网络基础设施
- **容器化（Container）**：基于Docker实现应用容器化封装
- **编排调度（Orchestration）**：基于Kubernetes实现容器编排与资源调度

**外部集成层（第一层）**

该层负责与外部系统的连接与集成：

- **企业系统（Enterprise Systems）**：支持与ERP（SAP/Oracle）、CRM（Salesforce/Dynamics）、OA（泛微/致远）等系统集成
- **云服务（Cloud Services）**：支持与主流公有云（AWS/阿里云/腾讯云/华为云）服务集成
- **第三方API（Third-party APIs）**：支持支付（支付宝/微信支付）、短信（阿里云短信/腾讯云短信）、地图（高德/百度）、AI（讯飞/百度AI）等服务集成

---

## 3. 技术架构设计

### 3.1 前后端分离架构

本系统采用严格的前后端分离架构模式，实现关注点分离与独立演进能力。

#### 3.1.1 前端技术架构

**技术栈选型：**

| 层次 | 技术选型 | 版本 | 选型理由 |
|------|----------|------|----------|
| 基础框架 | Vue3 | 3.4+ | 组合式API、更好的TypeScript支持、性能优化 |
| 状态管理 | Pinia | 2.1+ | Vue官方推荐、TypeScript友好、模块化设计 |
| 路由管理 | Vue Router | 4.2+ | 动态路由、导航守卫、懒加载支持 |
| UI组件库 | Element Plus | 2.5+ | 企业级组件、主题定制、国际化支持 |
| 图表库 | ECharts | 5.4+ | 丰富的图表类型、大数据渲染、移动端适配 |
| 代码规范 | ESLint + Prettier | 最新 | 代码质量保障、团队协作规范 |
| 构建工具 | Vite | 5.0+ | 快速冷启动、模块热更新、优化构建 |

**前端架构分层：**

```
┌─────────────────────────────────────────────────────────────────┐
│                        展示层 (Presentation)                      │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐                │
│  │  设计器界面  │ │  管理后台   │ │  应用门户   │                │
│  │  (Designer) │ │  (Admin)    │ │  (Portal)   │                │
│  └─────────────┘ └─────────────┘ └─────────────┘                │
├─────────────────────────────────────────────────────────────────┤
│                        业务层 (Business)                          │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐            │
│  │ 表单业务  │ │ 流程业务  │ │ 报表业务  │ │ 数据业务  │            │
│  │ Form Biz │ │Flow Biz  │ │Report Biz│ │Data Biz  │            │
│  └──────────┘ └──────────┘ └──────────┘ └──────────┘            │
├─────────────────────────────────────────────────────────────────┤
│                        核心层 (Core)                              │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐            │
│  │ 渲染引擎  │ │ 事件系统  │ │ 状态管理  │ │ 插件系统  │            │
│  │ Renderer │ │  Events  │ │  State   │ │ Plugins  │            │
│  └──────────┘ └──────────┘ └──────────┘ └──────────┘            │
├─────────────────────────────────────────────────────────────────┤
│                        基础层 (Infrastructure)                    │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐            │
│  │ HTTP客户端│ │ 本地存储  │ │ 工具函数  │ │ 类型定义  │            │
│  │  HTTP    │ │ Storage  │ │  Utils   │ │  Types   │            │
│  └──────────┘ └──────────┘ └──────────┘ └──────────┘            │
└─────────────────────────────────────────────────────────────────┘
```

#### 3.1.2 后端技术架构

**技术栈选型：**

| 层次 | 技术选型 | 版本 | 选型理由 |
|------|----------|------|----------|
| 开发框架 | Spring Boot | 3.2+ | 简化配置、自动装配、生态完善 |
| 微服务框架 | Spring Cloud Alibaba | 2023.0+ | 国产生态、Nacos注册配置中心、Sentinel熔断限流 |
| ORM框架 | MyBatis-Plus | 3.5+ | 增强CRUD、代码生成、性能优化 |
| 安全框架 | Spring Security + JWT | 6.2+ | 标准安全框架、无状态认证、权限控制 |
| 缓存框架 | Redisson | 3.25+ | 分布式锁、高级数据结构、集群支持 |
| 消息队列 | RocketMQ | 5.1+ | 高吞吐、事务消息、顺序消息 |
| 搜索引擎 | Elasticsearch | 8.11+ | 全文检索、聚合分析、近实时 |
| 流程引擎 | Flowable | 6.8+ | BPMN2.0标准、高性能、多实例 |
| 规则引擎 | Drools | 9.44+ | 复杂规则、决策表、规则流 |
| 数据库连接池 | Druid | 1.2+ | 监控统计、SQL防注入、高性能 |
| 分布式事务 | Seata | 1.8+ | AT/TCC/Saga模式、高性能 |
| API网关 | Spring Cloud Gateway | 4.1+ | 高性能、过滤器链、动态路由 |

**后端架构分层：**

```
┌──────────────────────────────────────────────────────────────────────┐
│                         网关接入层 (Gateway)                            │
│  ┌───────────────────────────────────────────────────────────────┐  │
│  │     Spring Cloud Gateway + Sentinel（限流/熔断/认证）            │  │
│  └───────────────────────────────────────────────────────────────┘  │
├──────────────────────────────────────────────────────────────────────┤
│                         业务服务层 (Business Services)                  │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐   │
│  │ 设计服务  │ │ 运行服务  │ │ 流程服务  │ │ 数据服务  │ │ 报表服务  │   │
│  │ Design   │ │ Runtime  │ │ Process  │ │   Data   │ │  Report  │   │
│  └──────────┘ └──────────┘ └──────────┘ └──────────┘ └──────────┘   │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐                 │
│  │ 集成服务  │ │ 消息服务  │ │ 调度服务  │ │ 搜索服务  │                 │
│  │Integrate │ │  Message │ │ Schedule│ │  Search  │                 │
│  └──────────┘ └──────────┘ └──────────┘ └──────────┘                 │
├──────────────────────────────────────────────────────────────────────┤
│                         核心引擎层 (Core Engines)                       │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐   │
│  │ 表单引擎  │ │ 流程引擎  │ │ 规则引擎  │ │ 报表引擎  │ │ 脚本引擎  │   │
│  │Form Eng. │ │Flow Eng. │ │Rule Eng. │ │Rpt Eng.  │ │Script Eng│   │
│  └──────────┘ └──────────┘ └──────────┘ └──────────┘ └──────────┘   │
├──────────────────────────────────────────────────────────────────────┤
│                         平台能力层 (Platform Capabilities)              │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐   │
│  │ 元数据管理│ │ 多租户  │ │ 安全中心  │ │ 审计日志  │ │ 配置中心  │   │
│  │Metadata  │ │Multi-Tenant││ Security │ │  Audit   │ │   Config │   │
│  └──────────┘ └──────────┘ └──────────┘ └──────────┘ └──────────┘   │
├──────────────────────────────────────────────────────────────────────┤
│                         数据访问层 (Data Access)                        │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐   │
│  │ MyBatis  │ │Redissson │ │RocketMQ  │ │  Druid   │ │   ES     │   │
│  │  -Plus   │ │  Client  │ │  Client  │ │   Pool   │ │ Client   │   │
│  └──────────┘ └──────────┘ └──────────┘ └──────────┘ └──────────┘   │
└──────────────────────────────────────────────────────────────────────┘
```

### 2.5 微服务划分

基于领域驱动设计（DDD）方法论，系统拆分为以下核心微服务：

| 服务名称 | 英文标识 | 核心职责 | 技术特点 |
|----------|----------|----------|----------|
| 设计中心服务 | elcp-design-service | 应用设计、元数据管理、版本控制 | 支持可视化设计、实时协作、版本对比 |
| 应用运行时服务 | elcp-runtime-service | 应用渲染、业务逻辑执行、数据交互 | 高性能渲染引擎、DSL解析执行 |
| 流程引擎服务 | elcp-process-service | 流程定义、流程执行、任务管理 | BPMN2.0兼容、高性能异步执行 |
| 数据管理服务 | elcp-data-service | 数据建模、数据存储、数据查询 | 动态Schema、多数据源支持 |
| 报表分析服务 | elcp-report-service | 报表设计、数据分析、可视化 | 复杂报表、OLAP分析、图表渲染 |
| 集成连接服务 | elcp-integration-service | 连接器管理、API编排、协议转换 | 可视化编排、预置连接器库 |
| 消息通知服务 | elcp-message-service | 消息推送、通知管理、模板引擎 | 多渠道推送、消息追踪 |
| 调度任务服务 | elcp-scheduler-service | 定时任务、批量处理、任务编排 | 分布式调度、任务依赖管理 |
| 全文检索服务 | elcp-search-service | 索引管理、搜索查询、聚合分析 | 近实时索引、智能分词 |
| 系统管理服务 | elcp-system-service | 租户管理、用户管理、权限管理 | SaaS多租户、RBAC权限模型 |
| 监控运维服务 | elcp-monitor-service | 指标采集、日志聚合、链路追踪 | APM全链路监控、智能告警 |

---

## 3. 技术架构设计

### 3.1 前端技术架构

#### 3.1.1 技术栈深度解析

**核心框架 - Vue3 Composition API**

Vue3引入的Composition API提供了更灵活的代码组织方式，特别适合复杂业务场景：

```typescript
// 组合式函数示例 - 设计器状态管理
export function useDesignerState() {
  const state = reactive({
    components: [],
    selectedId: null,
    canvasScale: 1,
    history: [],
    historyIndex: -1
  });

  const addComponent = (component: Component) => {
    state.components.push(component);
    recordHistory();
  };

  const undo = () => {
    if (state.historyIndex > 0) {
      state.historyIndex--;
      restoreState(state.history[state.historyIndex]);
    }
  };

  return {
    state: readonly(state),
    addComponent,
    undo
  };
}
```

**状态管理 - Pinia**

Pinia作为Vue官方推荐的状态管理方案，提供了完整的TypeScript支持：

```typescript
// Store定义示例
export const useAppStore = defineStore('app', {
  state: () => ({
    tenant: null as Tenant | null,
    user: null as User | null,
    permissions: [] as string[],
    theme: 'light' as 'light' | 'dark',
    locale: 'zh-CN' as SupportedLocale
  }),

  getters: {
    isAuthenticated: (state) => !!state.user,
    hasPermission: (state) => (permission: string) => {
      return state.permissions.includes(permission) || 
             state.permissions.includes('*');
    }
  },

  actions: {
    async login(credentials: LoginCredentials) {
      const response = await authApi.login(credentials);
      this.user = response.user;
      this.permissions = response.permissions;
      this.tenant = response.tenant;
      localStorage.setItem('token', response.token);
    },

    async switchTenant(tenantId: string) {
      const response = await tenantApi.switch(tenantId);
      this.tenant = response.tenant;
      this.permissions = response.permissions;
      // 刷新当前页面以应用新租户上下文
      window.location.reload();
    }
  },

  persist: {
    key: 'elcp-app-store',
    paths: ['theme', 'locale']
  }
});
```

**UI组件库 - Element Plus 深度定制**

基于Element Plus进行企业级主题定制，打造统一的设计系统：

```scss
// 主题变量定制
:root {
  // 主色体系
  --el-color-primary: #409eff;
  --el-color-primary-light-1: #53a8ff;
  --el-color-primary-light-2: #66b1ff;
  --el-color-primary-dark-1: #3a8ee6;
  --el-color-primary-dark-2: #337ecc;

  // 功能色
  --el-color-success: #67c23a;
  --el-color-warning: #e6a23c;
  --el-color-danger: #f56c6c;
  --el-color-info: #909399;

  // 中性色
  --el-text-color-primary: #303133;
  --el-text-color-regular: #606266;
  --el-text-color-secondary: #909399;
  --el-text-color-placeholder: #c0c4cc;

  // 边框与背景
  --el-border-color-base: #dcdfe6;
  --el-border-color-light: #e4e7ed;
  --el-bg-color-base: #f5f7fa;

  // 组件特定变量
  --el-component-size: 32px;
  --el-border-radius-base: 4px;
}

// 暗黑模式适配
.dark {
  --el-color-primary: #409eff;
  --el-text-color-primary: #e0e0e0;
  --el-text-color-regular: #b0b0b0;
  --el-bg-color-base: #1a1a1a;
  --el-border-color-base: #404040;
}
```

#### 3.1.2 设计器架构详解

设计器是本系统的核心组件，采用插件化架构实现高度可扩展性：

```
┌─────────────────────────────────────────────────────────────────┐
│                      设计器架构 (Designer)                         │
├─────────────────────────────────────────────────────────────────┤
│  ┌─────────────────────────────────────────────────────────┐   │
│  │                   视图层 (View Layer)                     │   │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐  │   │
│  │  │ 物料面板  │  │ 画布区域  │  │ 属性面板  │  │ 工具栏   │  │   │
│  │  │ Materials│  │ Canvas   │  │ Properties│  │ Toolbar  │  │   │
│  │  └──────────┘  └──────────┘  └──────────┘  └──────────┘  │   │
│  └─────────────────────────────────────────────────────────┘   │
├─────────────────────────────────────────────────────────────────┤
│  ┌─────────────────────────────────────────────────────────┐   │
│  │                  核心引擎层 (Core Engine)                 │   │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐  │   │
│  │  │ 渲染引擎  │  │ 拖拽引擎  │  │ 历史引擎  │  │ 校验引擎  │  │   │
│  │  │Renderer  │  │  Drag    │  │ History  │  │Validator │  │   │
│  │  └──────────┘  └──────────┘  └──────────┘  └──────────┘  │   │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────┐               │   │
│  │  │ 事件引擎  │  │ 数据引擎  │  │ 布局引擎  │               │   │
│  │  │  Event   │  │  Data    │  │  Layout  │               │   │
│  │  └──────────┘  └──────────┘  └──────────┘               │   │
│  └─────────────────────────────────────────────────────────┘   │
├─────────────────────────────────────────────────────────────────┤
│  ┌─────────────────────────────────────────────────────────┐   │
│  │                   插件系统 (Plugin System)                │   │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐  │   │
│  │  │ 组件插件  │  │ 动作插件  │  │ 数据源插件│  │ 主题插件  │  │   │
│  │  │Component │  │  Action  │  │DataSource│  │  Theme   │  │   │
│  │  └──────────┘  └──────────┘  └──────────┘  └──────────┘  │   │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────┐               │   │
│  │  │ 函数插件  │  │ 模板插件  │  │ 扩展插件  │               │   │
│  │  │ Function │  │ Template │  │ Extension│               │   │
│  │  └──────────┘  └──────────┘  └──────────┘               │   │
│  └─────────────────────────────────────────────────────────┘   │
├─────────────────────────────────────────────────────────────────┤
│  ┌─────────────────────────────────────────────────────────┐   │
│  │                   协议层 (Protocol Layer)                 │   │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐  │   │
│  │  │ Schema协议│  │ 事件协议  │  │ 数据协议  │  │ 版本协议  │  │   │
│  │  │  Schema  │  │  Event   │  │  Data    │  │ Version  │  │   │
│  │  └──────────┘  └──────────┘  └──────────┘  └──────────┘  │   │
│  └─────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
```

### 3.2 微服务架构设计

#### 3.2.1 服务治理架构

```mermaid
graph TB
    subgraph "服务注册与发现"
        Nacos[Nacos Server<br/>注册中心/配置中心]
    end

    subgraph "API网关层"
        Gateway[Spring Cloud Gateway<br/>路由/限流/认证]
        Sentinel[Sentinel<br/>熔断/降级/流量控制]
    end

    subgraph "业务服务集群"
        S1[设计服务]
        S2[运行服务]
        S3[流程服务]
        S4[数据服务]
        S5[报表服务]
        S6[集成服务]
        S7[系统服务]
    end

    subgraph "基础设施服务"
        Redis[(Redis Cluster<br/>缓存/会话/锁)]
        MQ[(RocketMQ<br/>消息队列)]
        DB[(MySQL Cluster<br/>业务数据)]
        ES[(Elasticsearch<br/>全文检索)]
    end

    Nacos --> Gateway
    Gateway --> Sentinel
    Sentinel --> S1
    Sentinel --> S2
    Sentinel --> S3
    Sentinel --> S4
    Sentinel --> S5
    Sentinel --> S6
    Sentinel --> S7

    S1 --> Redis
    S1 --> DB
    S2 --> Redis
    S2 --> DB
    S3 --> MQ
    S3 --> DB
    S4 --> DB
    S4 --> ES
    S5 --> DB
    S5 --> ES
    S6 --> MQ
    S7 --> Redis
    S7 --> DB
```

#### 3.2.2 服务间通信模式

**同步通信 - RESTful API：**

```yaml
# OpenAPI 3.0 规范示例
openapi: 3.0.0
info:
  title: ELCP API
  version: 1.0.0
paths:
  /api/v1/apps:
    get:
      summary: 获取应用列表
      parameters:
        - name: page
          in: query
          schema:
            type: integer
            default: 1
        - name: size
          in: query
          schema:
            type: integer
            default: 20
      responses:
        '200':
          description: 成功
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/PageResult'
    post:
      summary: 创建应用
      requestBody:
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/AppCreateRequest'
      responses:
        '201':
          description: 创建成功

components:
  schemas:
    PageResult:
      type: object
      properties:
        data:
          type: array
        total:
          type: integer
        page:
          type: integer
        size:
          type: integer
```

**异步通信 - 事件驱动架构：**

```java
// 领域事件定义
public interface DomainEvent {
    String getEventId();
    String getEventType();
    LocalDateTime getOccurredOn();
    String getAggregateId();
    int getVersion();
}

// 应用创建事件
public class AppCreatedEvent implements DomainEvent {
    private final String eventId = UUID.randomUUID().toString();
    private final String eventType = "app.created";
    private final LocalDateTime occurredOn = LocalDateTime.now();
    private final String aggregateId;
    private final int version;
    
    private final String appName;
    private final String creatorId;
    private final String tenantId;
    
    // 构造函数、getter省略
}

// 事件发布
@Component
public class DomainEventPublisher {
    @Autowired
    private RocketMQTemplate rocketMQTemplate;
    
    public void publish(DomainEvent event) {
        Message<DomainEvent> message = MessageBuilder
            .withPayload(event)
            .setHeader("event-type", event.getEventType())
            .setHeader("aggregate-id", event.getAggregateId())
            .build();
            
        rocketMQTemplate.asyncSend("domain-event-topic", message, new SendCallback() {
            @Override
            public void onSuccess(SendResult sendResult) {
                log.info("Event published successfully: {}", event.getEventId());
            }
            
            @Override
            public void onException(Throwable e) {
                log.error("Failed to publish event: {}", event.getEventId(), e);
            }
        });
    }
}

// 事件监听
@Component
@RocketMQMessageListener(
    topic = "domain-event-topic",
    consumerGroup = "app-service-consumer"
)
public class AppEventListener implements RocketMQListener<DomainEvent> {
    @Autowired
    private AppIndexService indexService;
    
    @Override
    public void onMessage(DomainEvent event) {
        if (event instanceof AppCreatedEvent) {
            handleAppCreated((AppCreatedEvent) event);
        } else if (event instanceof AppUpdatedEvent) {
            handleAppUpdated((AppUpdatedEvent) event);
        } else if (event instanceof AppDeletedEvent) {
            handleAppDeleted((AppDeletedEvent) event);
        }
    }
    
    private void handleAppCreated(AppCreatedEvent event) {
        // 更新搜索索引
        indexService.addToIndex(event.getAggregateId(), event.getAppName());
        // 发送通知
        // 记录审计日志
    }
}
```

### 3.2.3 服务治理与监控

**服务注册与发现 - Nacos：**

```yaml
# Nacos服务注册配置
spring:
  application:
    name: elcp-design-service
  cloud:
    nacos:
      discovery:
        server-addr: ${NACOS_SERVER:localhost:8848}
        namespace: ${NACOS_NAMESPACE:prod}
        group: ELCP_SERVICES
        metadata:
          version: 1.0.0
          region: cn-north-1
          protocol: http
          management.context-path: /actuator
      config:
        server-addr: ${NACOS_SERVER:localhost:8848}
        namespace: ${NACOS_NAMESPACE:prod}
        group: ELCP_CONFIG
        file-extension: yaml
        refresh-enabled: true
        shared-configs:
          - data-id: elcp-common.yaml
            group: ELCP_CONFIG
            refresh: true
          - data-id: elcp-redis.yaml
            group: ELCP_CONFIG
            refresh: true
```

**流量控制与熔断 - Sentinel：**

```java
@Configuration
public class SentinelConfig {
    
    @PostConstruct
    public void init() {
        // 加载规则
        initFlowRules();
        initDegradeRules();
        initAuthorityRules();
        initSystemRules();
    }
    
    private void initFlowRules() {
        List<FlowRule> rules = new ArrayList<>();
        
        // API限流规则
        FlowRule apiRule = new FlowRule();
        apiRule.setResource("/api/v1/apps");
        apiRule.setGrade(RuleConstant.FLOW_GRADE_QPS);
        apiRule.setCount(1000); // QPS限制
        apiRule.setControlBehavior(RuleConstant.CONTROL_BEHAVIOR_WARM_UP);
        apiRule.setWarmUpPeriodSec(10);
        rules.add(apiRule);
        
        // 服务级别限流
        FlowRule serviceRule = new FlowRule();
        serviceRule.setResource("AppService.createApp");
        serviceRule.setGrade(RuleConstant.FLOW_GRADE_QPS);
        serviceRule.setCount(100);
        serviceRule.setStrategy(RuleConstant.STRATEGY_CHAIN);
        rules.add(serviceRule);
        
        FlowRuleManager.loadRules(rules);
    }
    
    private void initDegradeRules() {
        List<DegradeRule> rules = new ArrayList<>();
        
        // 慢调用熔断
        DegradeRule slowCallRule = new DegradeRule();
        slowCallRule.setResource("DataService.query");
        slowCallRule.setGrade(CircuitBreakerStrategy.SLOW_REQUEST_RATIO);
        slowCallRule.setCount(0.5); // 50%慢调用比例
        slowCallRule.setSlowRatioThreshold(0.5);
        slowCallRule.setTimeWindow(30); // 30秒熔断窗口
        rules.add(slowCallRule);
        
        // 异常比例熔断
        DegradeRule errorRule = new DegradeRule();
        errorRule.setResource("ExternalApi.call");
        errorRule.setGrade(CircuitBreakerStrategy.ERROR_RATIO);
        errorRule.setCount(0.5);
        errorRule.setTimeWindow(60);
        rules.add(errorRule);
        
        DegradeRuleManager.loadRules(rules);
    }
}

// 注解方式限流
@RestController
@RequestMapping("/api/v1/apps")
public class AppController {
    
    @Autowired
    private AppService appService;
    
    @GetMapping
    @SentinelResource(
        value = "app.list",
        blockHandler = "handleListBlock",
        fallback = "handleListFallback"
    )
    public Result<PageResult<AppDTO>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return Result.success(appService.list(page, size));
    }
    
    // 限流处理
    public Result<PageResult<AppDTO>> handleListBlock(
            int page, int size, BlockException ex) {
        return Result.error(429, "请求过于频繁，请稍后再试");
    }
    
    // 降级处理
    public Result<PageResult<AppDTO>> handleListFallback(
            int page, int size, Throwable ex) {
        // 返回缓存数据或空结果
        return Result.success(PageResult.empty());
    }
}
```

---

## 4. 数据架构设计

### 4.1 数据库选型与分库分表策略

#### 4.1.1 数据库选型矩阵

| 数据类型 | 数据库选型 | 版本 | 适用场景 | 部署模式 |
|----------|------------|------|----------|----------|
| 结构化业务数据 | MySQL | 8.0+ | 事务型业务数据、元数据、用户数据 | 主从复制+读写分离 |
| 文档型数据 | MongoDB | 6.0+ | 设计器Schema、表单数据、日志数据 | 副本集+分片集群 |
| 缓存数据 | Redis | 7.0+ | 会话缓存、热点数据、分布式锁 | Cluster集群模式 |
| 搜索数据 | Elasticsearch | 8.11+ | 全文检索、日志分析、指标聚合 | 多节点集群 |
| 时序数据 | InfluxDB/TDengine | 2.0+ | 监控指标、性能数据、审计日志 | 高可用集群 |
| 图数据 | Neo4j | 5.0+ | 数据血缘、权限关系、知识图谱 | 因果集群 |

#### 4.1.2 MySQL分库分表策略

**水平分库策略：**

基于租户ID（Tenant ID）进行分库，确保不同租户数据物理隔离：

```
数据库命名规则：elcp_biz_{tenant_id_hash}

Hash算法：tenant_id_hash = hash(tenant_id) % 64

示例：
- 租户ID: "tenant_abc123" → hash值: 42 → 数据库: elcp_biz_042
- 租户ID: "tenant_def456" → hash值: 15 → 数据库: elcp_biz_015
```

**水平分表策略：**

大表按时间或ID范围进行分表，避免单表过大影响性能：

```sql
-- 业务数据表分表示例：biz_data
-- 按创建时间按月分表

-- 表命名规则：{table_name}_{yyyy}{mm}

-- 例如2026年5月的数据存储在：biz_data_202605

-- 动态建表脚本
DELIMITER $$

CREATE PROCEDURE CreateMonthlyTable(IN table_prefix VARCHAR(50), IN year_month VARCHAR(6))
BEGIN
    SET @table_name = CONCAT(table_prefix, '_', year_month);
    SET @sql = CONCAT('
        CREATE TABLE IF NOT EXISTS ', @table_name, ' (
            id BIGINT PRIMARY KEY AUTO_INCREMENT,
            tenant_id VARCHAR(64) NOT NULL,
            app_id VARCHAR(64) NOT NULL,
            form_id VARCHAR(64) NOT NULL,
            data_id VARCHAR(64) NOT NULL,
            data_json JSON NOT NULL,
            version INT DEFAULT 1,
            created_by VARCHAR(64),
            created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
            updated_by VARCHAR(64),
            updated_time DATETIME ON UPDATE CURRENT_TIMESTAMP,
            deleted TINYINT DEFAULT 0,
            INDEX idx_tenant_app (tenant_id, app_id),
            INDEX idx_form_data (form_id, data_id),
            INDEX idx_created_time (created_time)
        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
        PARTITION BY RANGE (MONTH(created_time)) (
            PARTITION p1 VALUES LESS THAN (2),
            PARTITION p2 VALUES LESS THAN (3),
            PARTITION p3 VALUES LESS THAN (4),
            PARTITION p4 VALUES LESS THAN (5),
            PARTITION p5 VALUES LESS THAN (6),
            PARTITION p6 VALUES LESS THAN (7),
            PARTITION p7 VALUES LESS THAN (8),
            PARTITION p8 VALUES LESS THAN (9),
            PARTITION p9 VALUES LESS THAN (10),
            PARTITION p10 VALUES LESS THAN (11),
            PARTITION p11 VALUES LESS THAN (12),
            PARTITION p12 VALUES LESS THAN MAXVALUE
        )
    ');
    PREPARE stmt FROM @sql;
    EXECUTE stmt;
    DEALLOCATE PREPARE stmt;
END$$

DELIMITER ;
```

**ShardingSphere分片配置：**

```yaml
# ShardingSphere 5.x 配置示例
mode:
  type: Standalone
  repository:
    type: File
  
props:
  sql-show: true
  
dataSources:
  ds_0:
    dataSourceClassName: com.zaxxer.hikari.HikariDataSource
    driverClassName: com.mysql.cj.jdbc.Driver
    jdbcUrl: jdbc:mysql://localhost:3306/elcp_biz_0?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: ${DB_USER}
    password: ${DB_PASSWORD}
    maximumPoolSize: 20
  ds_1:
    dataSourceClassName: com.zaxxer.hikari.HikariDataSource
    driverClassName: com.mysql.cj.jdbc.Driver
    jdbcUrl: jdbc:mysql://localhost:3306/elcp_biz_1?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: ${DB_USER}
    password: ${DB_PASSWORD}
    maximumPoolSize: 20
  # ... 更多数据源

rules:
- !SHARDING
  tables:
    biz_data:
      actualDataNodes: ds_${0..63}.biz_data_${2024..2026}${01..12}
      tableStrategy:
        standard:
          shardingColumn: created_time
          shardingAlgorithmName: biz_data_inline
      keyGenerateStrategy:
        column: id
        keyGeneratorName: snowflake
  
  shardingAlgorithms:
    biz_data_inline:
      type: INLINE
      props:
        algorithm-expression: biz_data_${created_time.format('yyyyMM')}
    
  keyGenerators:
    snowflake:
      type: SNOWFLAKE
      props:
        worker-id: ${WORKER_ID}
        max-vibration-offset: 1

- !ENCRYPT
  tables:
    sys_user:
      columns:
        phone:
          cipherColumn: phone_cipher
          encryptorName: aes
        id_card:
          cipherColumn: id_card_cipher
          encryptorName: aes
  
  encryptors:
    aes:
      type: AES
      props:
        aes-key-value: ${ENCRYPT_KEY}
```

### 4.2 数据流架构设计

#### 4.2.1 数据流向全景图

```mermaid
flowchart TB
    subgraph "数据源层 (Data Sources)"
        DS1[用户操作]
        DS2[定时任务]
        DS3[API调用]
        DS4[系统事件]
        DS5[外部集成]
    end

    subgraph "数据接入层 (Data Ingestion)"
        API[API Gateway]
        MQ_IN[MQ Consumer]
        FILE[File Importer]
        CDC[CDC Connector]
    end

    subgraph "数据处理层 (Data Processing)"
        VALIDATE[数据校验]
        TRANSFORM[数据转换]
        ENRICH[数据增强]
        ROUTE[数据路由]
    end

    subgraph "数据存储层 (Data Storage)"
        MYSQL[(MySQL<br/>业务数据)]
        MONGO[(MongoDB<br/>文档数据)]
        REDIS[(Redis<br/>缓存数据)]
        ES[(ES<br/>搜索数据)]
        INFLUX[(InfluxDB<br/>时序数据)]
    end

    subgraph "数据服务层 (Data Services)"
        QUERY[统一查询服务]
        SEARCH[全文检索服务]
        ANALYTICS[数据分析服务]
        EXPORT[数据导出服务]
    end

    subgraph "数据消费层 (Data Consumption)"
        UI[前端界面]
        REPORT[报表系统]
        ALERT[告警系统]
        THIRD[第三方系统]
    end

    DS1 --> API
    DS2 --> MQ_IN
    DS3 --> API
    DS4 --> CDC
    DS5 --> FILE

    API --> VALIDATE
    MQ_IN --> TRANSFORM
    FILE --> VALIDATE
    CDC --> ENRICH

    VALIDATE --> ROUTE
    TRANSFORM --> ROUTE
    ENRICH --> ROUTE

    ROUTE --> MYSQL
    ROUTE --> MONGO
    ROUTE --> REDIS
    ROUTE --> ES
    ROUTE --> INFLUX

    MYSQL --> QUERY
    MONGO --> QUERY
    REDIS --> QUERY
    ES --> SEARCH
    INFLUX --> ANALYTICS
    MYSQL --> EXPORT

    QUERY --> UI
    SEARCH --> UI
    ANALYTICS --> REPORT
    ANALYTICS --> ALERT
    EXPORT --> THIRD
```

#### 4.2.2 数据同步策略

**实时同步（毫秒级）：**

```java
/**
 * CDC (Change Data Capture) 实时数据同步
 * 基于Debezium实现MySQL Binlog监听
 */
@Component
public class MysqlCDCListener {
    
    @Autowired
    private KafkaTemplate<String, ChangeEvent> kafkaTemplate;
    
    @Autowired
    private CacheInvalidationService cacheService;
    
    /**
     * 监听数据库变更事件
     */
    @KafkaListener(
        topics = "mysql-cdc-events",
        groupId = "elcp-cdc-consumer",
        containerFactory = "cdcKafkaListenerContainerFactory"
    )
    public void onDatabaseChange(ConsumerRecord<String, ChangeEvent> record) {
        ChangeEvent event = record.value();
        
        try {
            switch (event.getOperation()) {
                case INSERT:
                    handleInsert(event);
                    break;
                case UPDATE:
                    handleUpdate(event);
                    break;
                case DELETE:
                    handleDelete(event);
                    break;
                default:
                    log.warn("Unknown operation type: {}", event.getOperation());
            }
        } catch (Exception e) {
            log.error("Failed to process CDC event: {}", event.getEventId(), e);
            // 发送告警通知
            sendAlert(event, e);
        }
    }
    
    private void handleInsert(ChangeEvent event) {
        // 更新Elasticsearch索引
        indexToES(event.getTable(), event.getAfter());
        
        // 发布领域事件
        publishDomainEvent(event);
        
        log.info("Processed INSERT event for table: {}", event.getTable());
    }
    
    private void handleUpdate(ChangeEvent event) {
        String table = event.getTable();
        Map<String, Object> before = event.getBefore();
        Map<String, Object> after = event.getAfter();
        
        // 检查关键字段变更，决定是否清理缓存
        if (isCacheKeyChanged(table, before, after)) {
            cacheService.invalidate(table, before);
        }
        
        // 更新Elasticsearch
        updateES(table, after);
        
        // 发送变更通知（WebSocket推送）
        notifyChange(table, after);
        
        log.info("Processed UPDATE event for table: {}", table);
    }
    
    private void handleDelete(ChangeEvent event) {
        String table = event.getTable();
        Map<String, Object> before = event.getBefore();
        
        // 清理缓存
        cacheService.invalidate(table, before);
        
        // 删除ES索引
        deleteFromES(table, before);
        
        log.info("Processed DELETE event for table: {}", table);
    }
    
    private boolean isCacheKeyChanged(String table, Map<String, Object> before, 
                                       Map<String, Object> after) {
        // 根据表结构定义判断缓存键是否变更
        Set<String> cacheKeyFields = getCacheKeyFields(table);
        for (String field : cacheKeyFields) {
            Object beforeVal = before.get(field);
            Object afterVal = after.get(field);
            if (!Objects.equals(beforeVal, afterVal)) {
                return true;
            }
        }
        return false;
    }
}
```

### 4.3 缓存策略设计

#### 4.3.1 多级缓存架构

```mermaid
flowchart LR
    subgraph "L1: 本地缓存 (Caffeine)"
        C1[本地缓存<br/>10MB/节点<br/>TTL: 60s]
    end

    subgraph "L2: 分布式缓存 (Redis)"
        R1[Redis Master]
        R2[Redis Replica]
        R3[Redis Replica]
    end

    subgraph "L3: 持久化存储"
        DB[(MySQL/MongoDB)]
    end

    Client -->|1. 查询| C1
    C1 -->|命中| Client
    C1 -->|未命中| R1
    R1 -->|命中| C1
    R1 -->|未命中| DB
    DB --> R1
    R1 -.->|复制| R2
    R1 -.->|复制| R3
```

#### 4.3.2 缓存设计模式

**Cache-Aside（旁路缓存）模式：**

```java
@Service
public class AppCacheService {
    
    @Autowired
    private AppRepository appRepository;
    
    @Autowired
    private RedissonClient redissonClient;
    
    @Autowired
    private Cache<String, App> localCache;
    
    private static final String CACHE_PREFIX = "app:";
    private static final long CACHE_TTL = 30; // 分钟
    
    /**
     * 读取数据 - Cache Aside模式
     */
    public App getApp(String appId) {
        // 1. 先查本地缓存
        String localKey = CACHE_PREFIX + appId;
        App app = localCache.getIfPresent(localKey);
        if (app != null) {
            log.debug("Local cache hit for app: {}", appId);
            return app;
        }
        
        // 2. 再查Redis
        RBucket<App> bucket = redissonClient.getBucket(localKey);
        app = bucket.get();
        if (app != null) {
            log.debug("Redis cache hit for app: {}", appId);
            // 回填本地缓存
            localCache.put(localKey, app);
            return app;
        }
        
        // 3. 查询数据库
        log.debug("Cache miss, loading from DB for app: {}", appId);
        app = appRepository.findById(appId)
            .orElseThrow(() -> new AppNotFoundException(appId));
        
        // 4. 回填缓存
        localCache.put(localKey, app);
        bucket.set(app, CACHE_TTL, TimeUnit.MINUTES);
        
        return app;
    }
    
    /**
     * 更新数据 - 先更新数据库，再删除缓存
     */
    @Transactional
    public void updateApp(String appId, AppUpdateRequest request) {
        // 1. 更新数据库
        App app = appRepository.findById(appId)
            .orElseThrow(() -> new AppNotFoundException(appId));
        
        BeanUtils.copyProperties(request, app);
        app.setUpdatedTime(LocalDateTime.now());
        appRepository.save(app);
        
        // 2. 删除缓存（而非更新缓存，避免并发问题）
        String cacheKey = CACHE_PREFIX + appId;
        localCache.invalidate(cacheKey);
        redissonClient.getBucket(cacheKey).delete();
        
        // 3. 发布变更事件
        publishEvent(new AppUpdatedEvent(appId, request));
    }
    
    /**
     * 删除数据 - 先删除缓存，再删除数据库
     */
    @Transactional
    public void deleteApp(String appId) {
        // 1. 删除缓存
        String cacheKey = CACHE_PREFIX + appId;
        localCache.invalidate(cacheKey);
        redissonClient.getBucket(cacheKey).delete();
        
        // 2. 删除数据库
        appRepository.deleteById(appId);
        
        // 3. 发布删除事件
        publishEvent(new AppDeletedEvent(appId));
    }
    
    /**
     * 缓存预热
     */
    @Scheduled(fixedDelay = 300000) // 每5分钟
    public void warmupCache() {
        // 预热热点数据
        List<String> hotAppIds = appRepository.findHotAppIds(100);
        for (String appId : hotAppIds) {
            try {
                getApp(appId); // 触发缓存加载
            } catch (Exception e) {
                log.warn("Failed to warmup cache for app: {}", appId, e);
            }
        }
    }
    
    private void publishEvent(DomainEvent event) {
        // 发布领域事件到消息队列
    }
}
```

---

## 5. 安全架构设计

### 5.1 认证与授权体系

#### 5.1.1 多因素身份认证

```mermaid
sequenceDiagram
    participant User as 用户
    participant Client as 客户端
    participant Gateway as API网关
    participant Auth as 认证服务
    participant MFA as 多因素认证
    participant Token as Token服务
    participant Resource as 资源服务

    User->>Client: 输入用户名密码
    Client->>Gateway: POST /auth/login
    Gateway->>Auth: 验证凭据
    Auth->>Auth: 校验用户名密码
    
    alt 首次登录或需要MFA
        Auth->>MFA: 触发多因素认证
        MFA->>User: 发送验证码（短信/邮件/APP）
        User->>Client: 输入验证码
        Client->>MFA: 验证验证码
        MFA->>Auth: 认证结果
    end
    
    Auth->>Token: 生成Token
    Token->>Token: 生成Access Token + Refresh Token
    Token->>Redis: 存储Token元数据
    Token-->>Auth: Token信息
    Auth-->>Gateway: 认证成功 + Tokens
    Gateway-->>Client: 返回Tokens
    Client->>Client: 安全存储Tokens
    
    Note over Client,Resource: 后续请求携带Access Token
    
    Client->>Gateway: GET /api/resource (Bearer Token)
    Gateway->>Token: 验证Token
    Token->>Redis: 检查Token状态
    Redis-->>Token: Token有效
    Token-->>Gateway: Token有效 + 用户信息
    Gateway->>Gateway: 解析权限
    Gateway->>Resource: 转发请求 + 用户上下文
    Resource->>Resource: 执行业务逻辑
    Resource-->>Gateway: 响应结果
    Gateway-->>Client: 返回数据
```

#### 5.1.2 RBAC权限模型

```java
/**
 * RBAC权限模型实现
 */
@Component
public class RBACPermissionService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private RoleRepository roleRepository;
    
    @Autowired
    private PermissionRepository permissionRepository;
    
    @Autowired
    private ResourceRepository resourceRepository;
    
    @Autowired
    private RedissonClient redissonClient;
    
    /**
     * 核心权限检查方法
     */
    public boolean hasPermission(String userId, String resourceCode, String action) {
        // 1. 构建缓存Key
        String cacheKey = String.format("perm:%s:%s:%s", userId, resourceCode, action);
        
        // 2. 尝试从缓存获取
        RBucket<Boolean> bucket = redissonClient.getBucket(cacheKey);
        Boolean cached = bucket.get();
        if (cached != null) {
            return cached;
        }
        
        // 3. 数据库权限校验
        boolean hasPermission = checkPermissionFromDB(userId, resourceCode, action);
        
        // 4. 写入缓存（短期有效，便于权限变更快速生效）
        bucket.set(hasPermission, 5, TimeUnit.MINUTES);
        
        return hasPermission;
    }
    
    /**
     * 数据库权限校验
     */
    private boolean checkPermissionFromDB(String userId, String resourceCode, String action) {
        // 查询用户直接关联的权限
        List<String> directPermissions = permissionRepository
            .findDirectPermissionsByUserId(userId);
        
        // 查询用户角色关联的权限
        List<String> rolePermissions = permissionRepository
            .findRolePermissionsByUserId(userId);
        
        // 合并权限
        Set<String> allPermissions = new HashSet<>();
        allPermissions.addAll(directPermissions);
        allPermissions.addAll(rolePermissions);
        
        // 构建目标权限标识
        String targetPermission = String.format("%s:%s", resourceCode, action);
        
        // 检查是否拥有目标权限或通配符权限
        return allPermissions.contains(targetPermission) ||
               allPermissions.contains("*:*") ||
               allPermissions.contains(resourceCode + ":*");
    }
    
    /**
     * 数据范围权限检查
     */
    public DataScope getDataScope(String userId, String resourceCode) {
        // 查询用户的数据范围设置
        return roleRepository.findDataScopeByUserIdAndResource(userId, resourceCode);
    }
    
    /**
     * 权限变更时刷新缓存
     */
    @EventListener
    public void onPermissionChanged(PermissionChangedEvent event) {
        // 清除相关用户的权限缓存
        String pattern = String.format("perm:%s:*", event.getUserId());
        RKeys keys = redissonClient.getKeys();
        Iterable<String> keysToDelete = keys.getKeysByPattern(pattern);
        for (String key : keysToDelete) {
            redissonClient.getBucket(key).delete();
        }
        
        log.info("Cleared permission cache for user: {}", event.getUserId());
    }
    
    /**
     * 获取用户权限列表（用于前端权限控制）
     */
    public List<String> getUserPermissions(String userId) {
        List<String> permissions = new ArrayList<>();
        
        // 直接权限
        permissions.addAll(permissionRepository.findDirectPermissionsByUserId(userId));
        
        // 角色权限
        permissions.addAll(permissionRepository.findRolePermissionsByUserId(userId));
        
        // 去重并返回
        return permissions.stream().distinct().collect(Collectors.toList());
    }
}
```

### 5.2 数据加密与隐私保护

#### 5.2.1 敏感数据加密策略

```java
/**
 * 敏感数据加密服务
 */
@Service
public class SensitiveDataEncryptionService {
    
    @Autowired
    private KeyManagementService kms;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    // AES加密算法
    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final int GCM_IV_LENGTH = 12;
    private static final int GCM_TAG_LENGTH = 128;
    
    /**
     * 加密敏感字段
     */
    public <T> T encryptSensitiveFields(T entity) {
        if (entity == null) return null;
        
        Class<?> clazz = entity.getClass();
        for (Field field : clazz.getDeclaredFields()) {
            if (field.isAnnotationPresent(SensitiveField.class)) {
                try {
                    field.setAccessible(true);
                    Object value = field.get(entity);
                    if (value != null && value instanceof String) {
                        String encrypted = encrypt((String) value);
                        field.set(entity, encrypted);
                    }
                } catch (Exception e) {
                    log.error("Failed to encrypt field: {}", field.getName(), e);
                }
            }
        }
        return entity;
    }
    
    /**
     * 解密敏感字段
     */
    public <T> T decryptSensitiveFields(T entity) {
        if (entity == null) return null;
        
        Class<?> clazz = entity.getClass();
        for (Field field : clazz.getDeclaredFields()) {
            if (field.isAnnotationPresent(SensitiveField.class)) {
                try {
                    field.setAccessible(true);
                    Object value = field.get(entity);
                    if (value != null && value instanceof String) {
                        String decrypted = decrypt((String) value);
                        field.set(entity, decrypted);
                    }
                } catch (Exception e) {
                    log.error("Failed to decrypt field: {}", field.getName(), e);
                }
            }
        }
        return entity;
    }
    
    /**
     * AES-GCM加密
     */
    public String encrypt(String plaintext) {
        try {
            // 获取数据加密密钥（DEK）
            SecretKey dek = kms.getDataEncryptionKey();
            
            // 生成随机IV
            byte[] iv = new byte[GCM_IV_LENGTH];
            SecureRandom random = new SecureRandom();
            random.nextBytes(iv);
            
            // 初始化Cipher
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            GCMParameterSpec gcmSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
            cipher.init(Cipher.ENCRYPT_MODE, dek, gcmSpec);
            
            // 加密
            byte[] ciphertext = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));
            
            // 组合IV + 密文
            ByteBuffer buffer = ByteBuffer.allocate(iv.length + ciphertext.length);
            buffer.put(iv);
            buffer.put(ciphertext);
            
            // Base64编码
            return Base64.getEncoder().encodeToString(buffer.array());
            
        } catch (Exception e) {
            throw new EncryptionException("Failed to encrypt data", e);
        }
    }
    
    /**
     * AES-GCM解密
     */
    public String decrypt(String ciphertext) {
        try {
            // 获取数据加密密钥（DEK）
            SecretKey dek = kms.getDataEncryptionKey();
            
            // Base64解码
            byte[] decoded = Base64.getDecoder().decode(ciphertext);
            
            // 提取IV和密文
            ByteBuffer buffer = ByteBuffer.wrap(decoded);
            byte[] iv = new byte[GCM_IV_LENGTH];
            buffer.get(iv);
            byte[] encrypted = new byte[buffer.remaining()];
            buffer.get(encrypted);
            
            // 初始化Cipher
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            GCMParameterSpec gcmSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
            cipher.init(Cipher.DECRYPT_MODE, dek, gcmSpec);
            
            // 解密
            byte[] plaintext = cipher.doFinal(encrypted);
            
            return new String(plaintext, StandardCharsets.UTF_8);
            
        } catch (Exception e) {
            throw new DecryptionException("Failed to decrypt data", e);
        }
    }
}

/**
 * 敏感字段注解
 */
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface SensitiveField {
    /**
     * 敏感类型
     */
    SensitiveType type() default SensitiveType.DEFAULT;
    
    /**
     * 是否存储密文
     */
    boolean storeEncrypted() default true;
}

/**
 * 使用示例
 */
@Data
@TableName("sys_user")
public class User {
    private String id;
    private String username;
    
    @SensitiveField(type = SensitiveType.PHONE)
    private String phone;
    
    @SensitiveField(type = SensitiveType.ID_CARD)
    private String idCard;
    
    @SensitiveField(type = SensitiveType.BANK_CARD)
    private String bankCard;
    
    @SensitiveField(type = SensitiveType.EMAIL)
    private String email;
}
```

### 5.3 审计日志体系

#### 5.3.1 审计日志架构

```java
/**
 * 审计日志服务
 */
@Service
public class AuditLogService {
    
    @Autowired
    private AuditLogRepository auditLogRepository;
    
    @Autowired
    private KafkaTemplate<String, AuditLogEvent> kafkaTemplate;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    /**
     * 记录操作审计日志
     */
    @Async("auditExecutor")
    public void logOperation(OperationContext context) {
        try {
            AuditLogEntry entry = buildAuditEntry(context);
            
            // 发送到Kafka进行异步处理
            AuditLogEvent event = new AuditLogEvent(entry);
            kafkaTemplate.send("audit-log-topic", entry.getTraceId(), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to send audit log to Kafka", ex);
                        // 降级：直接写入数据库
                        saveToDatabase(entry);
                    }
                });
                
        } catch (Exception e) {
            log.error("Failed to record audit log", e);
        }
    }
    
    /**
     * 构建审计日志条目
     */
    private AuditLogEntry buildAuditEntry(OperationContext context) {
        AuditLogEntry entry = new AuditLogEntry();
        
        // 基础信息
        entry.setLogId(UUID.randomUUID().toString());
        entry.setTraceId(context.getTraceId());
        entry.setSpanId(context.getSpanId());
        entry.setTimestamp(LocalDateTime.now());
        
        // 操作信息
        entry.setOperationType(context.getOperationType());
        entry.setOperationCode(context.getOperationCode());
        entry.setOperationName(context.getOperationName());
        entry.setOperationDesc(context.getDescription());
        
        // 用户信息
        entry.setUserId(context.getUserId());
        entry.setUsername(context.getUsername());
        entry.setTenantId(context.getTenantId());
        entry.setDeptId(context.getDeptId());
        entry.setRoles(context.getRoles());
        
        // 请求信息
        entry.setRequestMethod(context.getRequestMethod());
        entry.setRequestUrl(context.getRequestUrl());
        entry.setRequestParams(maskSensitiveData(context.getRequestParams()));
        entry.setRequestHeaders(maskSensitiveHeaders(context.getRequestHeaders()));
        entry.setRequestIp(context.getClientIp());
        entry.setRequestLocation(context.getClientLocation());
        entry.setUserAgent(context.getUserAgent());
        
        // 响应信息
        entry.setResponseStatus(context.getResponseStatus());
        entry.setResponseData(maskSensitiveData(context.getResponseData()));
        entry.setExecuteTime(context.getExecuteTime());
        entry.setExecuteResult(context.getExecuteResult());
        
        // 资源信息
        entry.setResourceType(context.getResourceType());
        entry.setResourceId(context.getResourceId());
        entry.setResourceName(context.getResourceName());
        
        // 风险信息
        entry.setRiskLevel(assessRiskLevel(context));
        entry.setRiskReason(assessRiskReason(context));
        
        return entry;
    }
    
    /**
     * 敏感数据脱敏
     */
    private String maskSensitiveData(Object data) {
        if (data == null) return null;
        
        try {
            String json = objectMapper.writeValueAsString(data);
            
            // 手机号脱敏
            json = json.replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2");
            // 身份证号脱敏
            json = json.replaceAll("(\\d{6})\\d{8}(\\d{4})", "$1********$2");
            // 银行卡号脱敏
            json = json.replaceAll("(\\d{4})\\d+(\\d{4})", "$1 **** **** $2");
            // 密码字段脱敏
            json = json.replaceAll("\"password\"\\s*:\\s*\"[^\"]*\"", "\"password\":\"***\"");
            
            return json;
        } catch (Exception e) {
            log.warn("Failed to mask sensitive data", e);
            return "[MASKED]";
        }
    }
    
    /**
     * 敏感Header脱敏
     */
    private Map<String, String> maskSensitiveHeaders(Map<String, String> headers) {
        if (headers == null) return null;
        
        Map<String, String> masked = new HashMap<>(headers);
        Set<String> sensitiveHeaders = Set.of(
            "authorization", "cookie", "x-api-key", "x-auth-token"
        );
        
        for (String header : sensitiveHeaders) {
            if (masked.containsKey(header)) {
                masked.put(header, "***");
            }
        }
        
        return masked;
    }
    
    /**
     * 风险评估
     */
    private RiskLevel assessRiskLevel(OperationContext context) {
        int score = 0;
        
        // 异常时间操作（凌晨0-6点）
        int hour = LocalDateTime.now().getHour();
        if (hour >= 0 && hour <= 6) {
            score += 20;
        }
        
        // 敏感操作
        if (context.getOperationType() == OperationType.DELETE ||
            context.getOperationType() == OperationType.EXPORT) {
            score += 30;
        }
        
        // 批量操作
        if (context.getBatchSize() != null && context.getBatchSize() > 100) {
            score += 20;
        }
        
        // 异地登录
        if (context.isAbnormalLocation()) {
            score += 30;
        }
        
        // 根据分数返回风险等级
        if (score >= 80) return RiskLevel.CRITICAL;
        if (score >= 60) return RiskLevel.HIGH;
        if (score >= 40) return RiskLevel.MEDIUM;
        return RiskLevel.LOW;
    }
}

/**
 * 审计日志注解
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface AuditLog {
    /**
     * 操作类型
     */
    OperationType operationType();
    
    /**
     * 操作代码
     */
    String operationCode();
    
    /**
     * 操作名称
     */
    String operationName();
    
    /**
     * 操作描述SpEL表达式
     */
    String description() default "";
    
    /**
     * 是否记录请求参数
     */
    boolean recordParams() default true;
    
    /**
     * 是否记录响应结果
     */
    boolean recordResponse() default true;
    
    /**
     * 敏感字段（需脱敏）
     */
    String[] sensitiveFields() default {};
}

/**
 * 审计日志切面
 */
@Aspect
@Component
public class AuditLogAspect {
    
    @Autowired
    private AuditLogService auditLogService;
    
    @Autowired
    private ExpressionParser parser;
    
    @Around("@annotation(auditLog)")
    public Object around(ProceedingJoinPoint point, AuditLog auditLog) throws Throwable {
        // 构建操作上下文
        OperationContext context = buildContext(point, auditLog);
        
        // 记录开始时间
        long startTime = System.currentTimeMillis();
        
        try {
            // 执行目标方法
            Object result = point.proceed();
            
            // 记录成功结果
            context.setExecuteResult(ExecuteResult.SUCCESS);
            context.setResponseData(result);
            
            return result;
            
        } catch (Exception e) {
            // 记录失败结果
            context.setExecuteResult(ExecuteResult.FAILURE);
            context.setExecuteError(e.getMessage());
            throw e;
            
        } finally {
            // 计算执行时间
            long executeTime = System.currentTimeMillis() - startTime;
            context.setExecuteTime(executeTime);
            
            // 异步记录审计日志
            auditLogService.logOperation(context);
        }
    }
    
    private OperationContext buildContext(ProceedingJoinPoint point, AuditLog auditLog) {
        OperationContext context = new OperationContext();
        
        // 获取当前用户信息
        SecurityContext securityContext = SecurityContextHolder.getContext();
        Authentication auth = securityContext.getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UserDetails) {
            UserDetails user = (UserDetails) auth.getPrincipal();
            context.setUserId(user.getUsername());
            // ... 设置其他用户信息
        }
        
        // 设置操作信息
        context.setOperationType(auditLog.operationType());
        context.setOperationCode(auditLog.operationCode());
        context.setOperationName(auditLog.operationName());
        
        // 解析SpEL表达式描述
        if (StringUtils.hasText(auditLog.description())) {
            StandardEvaluationContext evalContext = new StandardEvaluationContext();
            evalContext.setVariable("args", point.getArgs());
            evalContext.setVariable("user", context.getUserId());
            Expression expression = parser.parseExpression(auditLog.description());
            String description = expression.getValue(evalContext, String.class);
            context.setDescription(description);
        }
        
        // 记录请求参数
        if (auditLog.recordParams()) {
            context.setRequestParams(point.getArgs());
        }
        
        // 设置敏感字段
        context.setSensitiveFields(Arrays.asList(auditLog.sensitiveFields()));
        
        // 设置请求信息
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            HttpServletRequest request = attrs.getRequest();
            context.setRequestMethod(request.getMethod());
            context.setRequestUrl(request.getRequestURI());
            context.setClientIp(getClientIp(request));
            context.setUserAgent(request.getHeader("User-Agent"));
        }
        
        return context;
    }
    
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 多个代理情况，取第一个IP
        if (ip != null && ip.indexOf(",") > 0) {
            ip = ip.substring(0, ip.indexOf(","));
        }
        return ip;
    }
}
```

---

## 6. 部署架构设计

### 6.1 容器化架构

#### 6.1.1 Docker镜像构建策略

```dockerfile
# 多阶段构建 - 前端构建
FROM node:20-alpine AS frontend-builder

WORKDIR /app

# 复制依赖文件
COPY package*.json ./
COPY pnpm-lock.yaml ./

# 安装pnpm
RUN npm install -g pnpm

# 安装依赖
RUN pnpm install --frozen-lockfile

# 复制源代码
COPY . .

# 构建生产环境
RUN pnpm run build:prod

# 多阶段构建 - 后端构建
FROM eclipse-temurin:21-jdk-alpine AS backend-builder

WORKDIR /app

# 安装Maven
RUN apk add --no-cache maven

# 复制POM文件
COPY pom.xml ./
COPY .mvn ./.mvn
COPY mvnw ./

# 下载依赖（利用Docker缓存）
RUN mvn dependency:go-offline -B

# 复制源代码
COPY src ./src

# 构建JAR
RUN mvn clean package -DskipTests -B

# 生产镜像
FROM eclipse-temurin:21-jre-alpine AS production

# 安装必要的工具
RUN apk add --no-cache \
    curl \
    jq \
    tzdata \
    && cp /usr/share/zoneinfo/Asia/Shanghai /etc/localtime \
    && echo "Asia/Shanghai" > /etc/timezone

# 创建应用用户
RUN addgroup -g 1001 -S elcp && \
    adduser -u 1001 -S elcp -G elcp

WORKDIR /app

# 从构建阶段复制文件
COPY --from=backend-builder /app/target/*.jar app.jar
COPY --from=frontend-builder /app/dist ./static

# 复制启动脚本
COPY docker-entrypoint.sh /usr/local/bin/
RUN chmod +x /usr/local/bin/docker-entrypoint.sh

# 设置文件权限
RUN chown -R elcp:elcp /app

USER elcp

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["docker-entrypoint.sh"]
CMD ["java", "-jar", "app.jar"]
```

#### 6.1.2 Kubernetes部署架构

```yaml
# Namespace配置
apiVersion: v1
kind: Namespace
metadata:
  name: elcp-prod
  labels:
    environment: production
    app.kubernetes.io/name: elcp

---
# ConfigMap配置
apiVersion: v1
kind: ConfigMap
metadata:
  name: elcp-config
  namespace: elcp-prod
data:
  application-prod.yml: |
    server:
      port: 8080
      tomcat:
        max-threads: 200
        min-spare-threads: 20
    
    spring:
      application:
        name: elcp-platform
      profiles:
        active: prod
      datasource:
        type: com.zaxxer.hikari.HikariDataSource
        hikari:
          maximum-pool-size: 50
          minimum-idle: 10
          connection-timeout: 30000
          idle-timeout: 600000
          max-lifetime: 1800000
      redis:
        lettuce:
          pool:
            max-active: 50
            max-idle: 20
            min-idle: 5
      cloud:
        nacos:
          discovery:
            server-addr: nacos.elcp-prod.svc.cluster.local:8848
            namespace: prod
            group: ELCP_SERVICES
          config:
            server-addr: nacos.elcp-prod.svc.cluster.local:8848
            namespace: prod
            group: ELCP_CONFIG
            file-extension: yaml
        gateway:
          discovery:
            locator:
              enabled: true
              lower-case-service-id: true
          routes:
            - id: elcp-design-service
              uri: lb://elcp-design-service
              predicates:
                - Path=/api/design/**
              filters:
                - name: CircuitBreaker
                  args:
                    name: designServiceCircuitBreaker
                    fallbackUri: forward:/fallback/design
                - name: RequestRateLimiter
                  args:
                    rate-limiter: redisRateLimiter
                    key-resolver: "#{@userKeyResolver}"
                    redis-rate-limiter.replenishRate: 100
                    redis-rate-limiter.burstCapacity: 200
    
    management:
      endpoints:
        web:
          exposure:
            include: health,info,metrics,prometheus
      endpoint:
        health:
          show-details: when-authorized
      metrics:
        export:
          prometheus:
            enabled: true

---
# Secret配置
apiVersion: v1
kind: Secret
metadata:
  name: elcp-secrets
  namespace: elcp-prod
type: Opaque
stringData:
  DB_PASSWORD: "${DB_PASSWORD}"
  REDIS_PASSWORD: "${REDIS_PASSWORD}"
  JWT_SECRET: "${JWT_SECRET}"
  ENCRYPT_KEY: "${ENCRYPT_KEY}"
  NACOS_PASSWORD: "${NACOS_PASSWORD}"

---
# Deployment配置 - 应用网关
apiVersion: apps/v1
kind: Deployment
metadata:
  name: elcp-gateway
  namespace: elcp-prod
  labels:
    app: elcp-gateway
    version: v1
spec:
  replicas: 3
  strategy:
    type: RollingUpdate
    rollingUpdate:
      maxSurge: 25%
      maxUnavailable: 0
  selector:
    matchLabels:
      app: elcp-gateway
  template:
    metadata:
      labels:
        app: elcp-gateway
        version: v1
      annotations:
        prometheus.io/scrape: "true"
        prometheus.io/port: "8080"
        prometheus.io/path: "/actuator/prometheus"
    spec:
      serviceAccountName: elcp-service-account
      affinity:
        podAntiAffinity:
          preferredDuringSchedulingIgnoredDuringExecution:
            - weight: 100
              podAffinityTerm:
                labelSelector:
                  matchExpressions:
                    - key: app
                      operator: In
                      values:
                        - elcp-gateway
                topologyKey: kubernetes.io/hostname
      containers:
        - name: gateway
          image: elcp-registry/elcp-gateway:v1.0.0
          imagePullPolicy: Always
          ports:
            - name: http
              containerPort: 8080
              protocol: TCP
          env:
            - name: SPRING_PROFILES_ACTIVE
              value: "prod"
            - name: JAVA_OPTS
              value: "-Xms512m -Xmx1g -XX:+UseG1GC -XX:MaxGCPauseMillis=200"
            - name: DB_PASSWORD
              valueFrom:
                secretKeyRef:
                  name: elcp-secrets
                  key: DB_PASSWORD
          envFrom:
            - configMapRef:
                name: elcp-config
          resources:
            requests:
              memory: "512Mi"
              cpu: "250m"
            limits:
              memory: "1Gi"
              cpu: "1000m"
          livenessProbe:
            httpGet:
              path: /actuator/health/liveness
              port: 8080
            initialDelaySeconds: 60
            periodSeconds: 10
            timeoutSeconds: 5
            failureThreshold: 3
          readinessProbe:
            httpGet:
              path: /actuator/health/readiness
              port: 8080
            initialDelaySeconds: 30
            periodSeconds: 5
            timeoutSeconds: 3
            failureThreshold: 3
          volumeMounts:
            - name: tmp
              mountPath: /tmp
      volumes:
        - name: tmp
          emptyDir: {}

---
# Service配置
apiVersion: v1
kind: Service
metadata:
  name: elcp-gateway
  namespace: elcp-prod
  labels:
    app: elcp-gateway
spec:
  type: ClusterIP
  ports:
    - name: http
      port: 80
      targetPort: 8080
      protocol: TCP
  selector:
    app: elcp-gateway

---
# HPA配置
apiVersion: autoscaling/v2
kind: HorizontalPodAutoscaler
metadata:
  name: elcp-gateway-hpa
  namespace: elcp-prod
spec:
  scaleTargetRef:
    apiVersion: apps/v1
    kind: Deployment
    name: elcp-gateway
  minReplicas: 3
  maxReplicas: 20
  metrics:
    - type: Resource
      resource:
        name: cpu
        target:
          type: Utilization
          averageUtilization: 70
    - type: Resource
      resource:
        name: memory
        target:
          type: Utilization
          averageUtilization: 80
    - type: Pods
      pods:
        metric:
          name: http_requests_per_second
        target:
          type: AverageValue
          averageValue: "1000"
  behavior:
    scaleUp:
      stabilizationWindowSeconds: 60
      policies:
        - type: Percent
          value: 100
          periodSeconds: 15
    scaleDown:
      stabilizationWindowSeconds: 300
      policies:
        - type: Percent
          value: 10
          periodSeconds: 60

---
# PDB配置
apiVersion: policy/v1
kind: PodDisruptionBudget
metadata:
  name: elcp-gateway-pdb
  namespace: elcp-prod
spec:
  minAvailable: 2
  selector:
    matchLabels:
      app: elcp-gateway
```

### 6.2 高可用与负载均衡

#### 6.2.1 负载均衡架构

```mermaid
flowchart TB
    subgraph "DNS层 (GSLB)"
        DNS[智能DNS解析<br/>健康检查/就近接入]
    end

    subgraph "边缘层 (CDN/WAF)"
        CDN[CDN节点<br/>静态加速]
        WAF[WAF防火墙<br/>DDoS防护]
    end

    subgraph "接入层 (Load Balancer)"
        LB1[L4负载均衡<br/>HAProxy/LVS]
        LB2[L7负载均衡<br/>Nginx/Traefik]
    end

    subgraph "服务层 (Kubernetes)"
        IG[Ingress Controller]
        GW[Gateway Pods]
        SVC[Service Pods]
    end

    DNS --> CDN
    CDN --> WAF
    WAF --> LB1
    LB1 --> LB2
    LB2 --> IG
    IG --> GW
    GW --> SVC
```

---

## 7. 总结

### 7.1 架构设计亮点

本企业级低代码应用开发平台的系统架构设计具有以下核心亮点：

**1. 分层清晰的架构设计**
系统采用六层架构设计（访问接入层、应用服务层、核心引擎层、平台能力层、基础设施层、外部集成层），每一层职责明确，层间通过标准接口交互，实现了关注点分离与高内聚低耦合的设计目标。

**2. 微服务化的业务拆分**
基于领域驱动设计（DDD）方法论，将系统拆分为14个核心微服务，每个服务独立部署、独立扩展。服务间采用RESTful API进行同步通信，使用RocketMQ进行异步事件驱动通信，实现了服务解耦与弹性伸缩。

**3. 高性能的多级缓存策略**
设计了本地缓存（Caffeine）+ 分布式缓存（Redis Cluster）+ 持久化存储（MySQL/MongoDB）的三级缓存架构。采用Cache-Aside模式实现数据一致性，支持缓存预热、热点数据探测与自动失效，显著提升系统吞吐量。

**4. 企业级的安全保障**
构建了完整的安全架构，涵盖身份认证（JWT+OAuth2.0）、权限控制（RBAC+数据范围）、数据加密（AES-GCM+国密算法）、审计追踪（全链路日志）四大维度。通过WAF、DDoS防护、敏感数据脱敏等手段，确保系统符合等保三级要求。

**5. 云原生的部署架构**
基于Kubernetes构建容器化部署平台，实现了服务的自动化部署、弹性伸缩与故障自愈。通过Helm Chart管理应用配置，利用Prometheus+Grafana实现全链路监控，借助ELK Stack实现日志聚合分析，打造了完整的DevOps闭环。

### 7.2 演进路线图

**第一阶段（基础能力建设，3个月）**
- 完成核心微服务框架搭建与基础CRUD能力
- 实现基础表单引擎与简单流程引擎
- 部署单区域Kubernetes集群，支持基础高可用
- 完成基础安全认证与权限控制

**第二阶段（核心能力完善，6个月）**
- 完善设计器能力，支持复杂表单、业务流程、报表设计
- 实现数据服务、集成服务、消息服务等核心服务
- 构建多租户SaaS架构，支持企业级数据隔离
- 完成等保三级认证所需的安全能力

**第三阶段（生态与智能化，12个月）**
- 构建连接器市场，支持主流企业系统集成
- 引入AI能力，实现智能表单生成、流程优化建议
- 完善数据分析能力，支持实时大屏与智能决策
- 构建开发者生态，支持自定义组件与插件扩展

### 7.3 关键技术决策记录

| 决策项 | 候选方案 | 最终选择 | 决策理由 |
|--------|----------|----------|----------|
| 前端框架 | Vue3 / React 18 | Vue3 | 学习曲线平缓，国内生态完善，Composition API更灵活 |
| 后端框架 | Spring Boot / Quarkus | Spring Boot | 生态成熟，团队熟悉度高，企业级支持完善 |
| 微服务框架 | Spring Cloud Alibaba / Istio | Spring Cloud Alibaba | 国产化支持好，集成度高，学习成本适中 |
| 服务注册 | Nacos / Consul / Eureka | Nacos | 配置中心与服务发现一体化，阿里云原生支持 |
| API网关 | Spring Cloud Gateway / Kong | Spring Cloud Gateway | 与Spring生态无缝集成，性能优异 |
| 熔断限流 | Sentinel / Hystrix | Sentinel | 阿里开源，控制台完善，规则动态配置 |
| 缓存方案 | Redis / Memcached | Redis Cluster | 数据类型丰富，持久化支持，集群模式成熟 |
| 消息队列 | RocketMQ / Kafka / RabbitMQ | RocketMQ | 阿里开源，事务消息支持，顺序消息，适合金融场景 |
| 搜索引擎 | Elasticsearch / Solr | Elasticsearch | 近实时搜索，聚合分析能力强，生态完善 |
| 流程引擎 | Flowable / Camunda | Flowable | 开源协议友好，BPMN2.0完整支持，性能优异 |
| 容器编排 | Kubernetes / Docker Swarm | Kubernetes | 事实标准，生态丰富，自动化运维能力强 |
| 监控体系 | Prometheus+Grafana / Zabbix | Prometheus+Grafana | 云原生设计，时序数据库，强大的查询语言 |
| 日志收集 | ELK / Loki | ELK Stack | 功能全面，Kibana可视化强大，社区活跃 |
| 数据库 | MySQL / PostgreSQL | MySQL 8.0 | 国内生态完善，运维经验丰富，性能优化手段多 |
| 分库分表 | ShardingSphere / MyCat | ShardingSphere | Apache顶级项目，功能全面，社区活跃 |

---

**文档结束**

*本文档为企业级低代码应用开发平台（ELCP）的系统架构设计文档，涵盖了系统总体架构、技术架构、数据架构、安全架构和部署架构五大核心领域。文档采用专业术语编写，符合商业级文档标准，可作为系统开发、部署和运维的指导性文档。*
