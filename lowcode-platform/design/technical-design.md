# 企业级低代码应用开发平台技术设计方案

## 文档信息

| 项目 | 内容 |
|------|------|
| 文档版本 | v1.0.0 |
| 编写日期 | 2026-05-02 |
| 文档状态 | 初稿 |
| 目标读者 | 技术架构师、开发工程师、项目经理 |

---

## 目录

1. [项目概述](#1-项目概述)
2. [技术栈选型](#2-技术栈选型)
3. [前端架构设计](#3-前端架构设计)
4. [后端架构设计](#4-后端架构设计)
5. [数据库设计](#5-数据库设计)
6. [中间件选型](#6-中间件选型)
7. [开发规范](#7-开发规范)
8. [总结](#8-总结)

---

## 1. 项目概述

### 1.1 项目背景

随着数字化转型的深入推进，企业对于业务应用的交付速度和质量要求越来越高。传统软件开发模式面临着开发周期长、成本高、维护困难等挑战。低代码开发平台通过可视化的开发方式，大幅降低应用开发的门槛，提升开发效率，成为企业数字化转型的重要支撑工具。

### 1.2 项目目标

本平台旨在构建一个企业级的低代码应用开发平台，主要目标包括：

1. **可视化开发**：提供拖拽式界面设计器，支持表单、列表、仪表盘等多种组件
2. **数据建模**：支持可视化数据模型设计，自动生成数据库表结构
3. **流程编排**：内置工作流引擎，支持业务流程的可视化编排
4. **插件扩展**：提供完善的插件机制，支持自定义组件和扩展
5. **企业级特性**：支持多租户、权限管理、审计日志等企业级功能
6. **多端适配**：支持PC端、移动端、小程序等多端应用构建

### 1.3 核心功能模块

平台核心功能模块包括：

| 模块名称 | 功能描述 |
|---------|---------|
| 应用设计器 | 可视化应用界面设计，支持页面布局、组件配置 |
| 数据建模 | 数据表设计、字段定义、关系配置 |
| 流程引擎 | 工作流设计、审批流程、业务规则 |
| 权限中心 | 用户管理、角色权限、数据权限 |
| 插件市场 | 组件市场、模板市场、扩展管理 |
| 运维监控 | 系统监控、日志分析、性能分析 |

---

## 2. 技术栈选型

### 2.1 前端技术栈选型

#### 2.1.1 框架选型对比

| 框架 | 优点 | 缺点 | 适用场景 |
|------|------|------|---------|
| **Vue 3** | 学习曲线平缓、生态系统完善、性能优秀、TypeScript支持好 | 超大型项目生态略逊于React | 中大型项目、快速开发 |
| React 18 | 生态最丰富、灵活性高、大厂支持多 | 学习曲线陡峭、配置复杂 | 超大型项目、需要高度定制 |
| Angular 16 | 功能完整、企业级支持好 | 学习曲线最陡峭、灵活性差 | 大型企业级应用 |
| Svelte | 编译优化、运行时小、性能极高 | 生态较小、企业采纳度低 | 小型项目、实验性项目 |

**选型结论：Vue 3 + TypeScript**

选择理由：
1. **开发效率**：Vue 3的组合式API提供了优秀的逻辑复用能力，适合低代码平台复杂的组件交互
2. **生态系统**：Vue 3拥有完善的生态，包括Vue Router、Pinia、Element Plus等，能快速构建企业级应用
3. **性能表现**：Vue 3的响应式系统经过重写，性能优异，满足低代码设计器的实时渲染需求
4. **团队友好**：相对较低的学习曲线，有利于团队快速上手和后期维护
5. **TypeScript支持**：Vue 3对TypeScript有原生支持，有利于大型项目的类型安全

#### 2.1.2 前端技术栈组成

| 技术类别 | 技术选型 | 版本 | 用途 |
|---------|---------|------|------|
| 核心框架 | Vue | 3.4.x | 前端框架 |
| 开发语言 | TypeScript | 5.3.x | 类型安全 |
| 构建工具 | Vite | 5.x | 项目构建、热更新 |
| 状态管理 | Pinia | 2.1.x | 全局状态管理 |
| 路由管理 | Vue Router | 4.2.x | 前端路由 |
| UI组件库 | Element Plus | 2.5.x | 基础UI组件 |
| 可视化 | ECharts | 5.4.x | 图表组件 |
| 拖拽库 | Vue Draggable | 4.x | 拖拽排序 |
| CSS预处理 | SCSS | - | 样式预处理 |
| 代码规范 | ESLint + Prettier | - | 代码质量控制 |
| 测试框架 | Vitest | 1.x | 单元测试 |

### 2.2 后端技术栈选型

#### 2.2.1 框架选型对比

| 框架 | 优点 | 缺点 | 适用场景 |
|------|------|------|---------|
| **Spring Boot 3** | 生态最丰富、企业级支持最好、微服务完善 | 资源占用较高、启动较慢 | 大型企业级应用、微服务架构 |
| Node.js + NestJS | 前后端同构、开发效率高、适合I/O密集型 | 不适合CPU密集型、单线程限制 | 实时应用、API服务、中小型项目 |
| Go + Gin/Echo | 性能极高、编译型、资源占用低 | 生态相对较小、开发效率略低 | 高性能服务、云原生应用 |
| Python + FastAPI | 开发效率极高、类型提示支持好 | 性能一般、GIL限制 | 快速原型、数据服务、AI集成 |
| .NET 8 | 性能优秀、跨平台、企业级支持好 | 生态相对封闭、部署较重 | Windows生态、企业级应用 |

**选型结论：Spring Boot 3 + Java 17**

选择理由：
1. **企业级成熟度**：Spring生态系统经过20年发展，拥有最完善的企业级特性支持，包括事务管理、安全、监控等
2. **微服务支持**：Spring Cloud Alibaba提供完整的微服务解决方案，包括服务注册发现、配置中心、熔断限流等
3. **低代码平台适配**：低代码平台需要强大的元数据管理、动态脚本执行、流程引擎等能力，Spring生态有丰富的组件支持
4. **团队招聘**：Java开发者人才储备丰富，有利于团队建设和长期维护
5. **性能与稳定性**：JVM经过多年优化，配合G1/ZGC垃圾收集器，能提供优秀的性能和稳定性
6. **云原生支持**：Spring Boot 3对GraalVM原生镜像、Kubernetes等有良好支持

#### 2.2.2 后端技术栈组成

| 技术类别 | 技术选型 | 版本 | 用途 |
|---------|---------|------|------|
| 核心框架 | Spring Boot | 3.2.x | 应用框架 |
| 开发语言 | Java | 17 LTS | 编程语言 |
| 微服务框架 | Spring Cloud Alibaba | 2023.x | 微服务治理 |
| ORM框架 | MyBatis Plus | 3.5.x | 数据访问 |
| 数据库连接 | HikariCP | 5.x | 连接池 |
| 缓存框架 | Redisson | 3.25.x | Redis客户端 |
| 消息队列 | RabbitMQ / Kafka | 3.x / 3.x | 异步消息 |
| 搜索引擎 | Elasticsearch | 8.x | 全文检索 |
| 任务调度 | XXL-JOB | 2.4.x | 分布式定时任务 |
| 流程引擎 | Flowable | 7.x | 工作流引擎 |
| 规则引擎 | Drools | 9.x | 业务规则 |
| 文档处理 | POI / EasyExcel | 5.x / 3.x | Excel/Word处理 |
| 安全框架 | Spring Security | 6.2.x | 认证授权 |
| JWT令牌 | Java JWT | 4.4.x | Token生成验证 |
| API文档 | SpringDoc OpenAPI | 2.x | API文档生成 |
| 监控告警 | Micrometer + Prometheus | 1.x | 指标监控 |
| 链路追踪 | Micrometer Tracing + Brave | 1.x | 分布式追踪 |
| 日志框架 | Logback + SLF4J | 1.4.x | 日志记录 |
| 单元测试 | JUnit 5 + Mockito | 5.x / 5.x | 测试框架 |
| 性能测试 | JMH | 1.x | 基准测试 |
| 构建工具 | Maven | 3.9.x | 项目构建 |

### 2.3 数据库选型

#### 2.3.1 关系型数据库选型

| 数据库 | 优点 | 缺点 | 适用场景 |
|--------|------|------|---------|
| **MySQL 8** | 生态最丰富、社区活跃、云服务支持好 | 单表大数据性能下降 | 通用业务数据存储 |
| PostgreSQL 16 | 功能最丰富、扩展性强、SQL标准支持好 | 学习曲线较陡、国内生态略逊 | 复杂查询、地理数据 |
| SQL Server 2022 | 企业级支持好、与.NET集成好 | 授权费用高、跨平台晚 | Windows生态、传统企业 |
| Oracle 21c | 功能最全面、企业级支持最好 | 成本极高、授权复杂 | 金融、电信核心系统 |

**选型结论：MySQL 8.0**

选择理由：
1. **成熟稳定**：MySQL 8.0经过广泛生产验证，稳定性有保障
2. **生态丰富**：拥有最丰富的工具链、中间件、云服务支持
3. **低代码平台适配**：MySQL的性能特性适合低代码平台的动态查询场景
4. **团队熟悉度高**：国内MySQL人才储备最丰富
5. **云原生支持**：各大云厂商对MySQL支持最好，便于上云部署
6. **性能优化**：MySQL 8.0在JSON支持、窗口函数、CTE等方面有显著提升

#### 2.3.2 NoSQL数据库选型

| 数据库 | 类型 | 用途 |
|--------|------|------|
| Redis 7.x | 键值存储 | 缓存、会话、分布式锁、计数器 |
| MongoDB 7.x | 文档数据库 | 非结构化数据、日志、配置 |
| Elasticsearch 8.x | 搜索引擎 | 全文检索、日志分析、指标聚合 |

#### 2.3.3 数据库高可用方案

采用MySQL主从复制+读写分离架构：

1. **主库（Master）**：负责所有写操作和部分读操作
2. **从库（Slave）**：负责读操作，可配置多个从库实现负载均衡
3. **中间件**：使用ShardingSphere实现读写分离和分库分表
4. **高可用**：采用MySQL Group Replication或MHA实现自动故障转移

### 2.4 中间件选型

#### 2.4.1 消息队列选型

| 消息队列 | 优点 | 缺点 | 适用场景 |
|---------|------|------|---------|
| **RabbitMQ** | 功能丰富、可靠性高、管理界面好、协议支持多 | 吞吐量一般、集群复杂 | 企业级应用、复杂路由 |
| Kafka | 吞吐量最高、可扩展性最好、生态丰富 | 功能较单一、延迟较高 | 日志采集、大数据处理 |
| RocketMQ | 吞吐量高、延迟低、功能丰富 | 生态相对较小 | 金融级应用、电商 |
| Pulsar | 存储计算分离、多租户、地理复制 | 较新、生态小 | 云原生、多区域部署 |

**选型结论：RabbitMQ + Kafka 组合**

选择理由：
- **RabbitMQ**：用于核心业务消息，如订单处理、通知推送、任务调度等，利用其可靠性和丰富特性
- **Kafka**：用于日志采集、大数据处理、实时分析等高吞吐量场景

#### 2.4.2 缓存选型

| 缓存方案 | 优点 | 缺点 | 适用场景 |
|---------|------|------|---------|
| **Redis** | 功能最丰富、性能优秀、生态完善 | 内存成本高、单线程瓶颈 | 通用缓存、分布式锁、会话 |
| Memcached | 简单高性能、多线程 | 功能单一、无持久化 | 纯缓存场景 |
| Caffeine | 本地缓存性能最好 | 仅本地、无分布式 | 本地热点数据 |
| Tair | 阿里开源、支持丰富数据结构 | 生态较小 | 阿里云环境 |

**选型结论：Redis Cluster + Caffeine 多级缓存**

架构设计：
- **L1 - Caffeine（本地缓存）**：应用进程内缓存，存储热点数据，QPS可达百万级
- **L2 - Redis（分布式缓存）**：集群部署，存储会话、配置、计数器等，支持高并发
- **缓存策略**：采用Cache-Aside模式，配合分布式锁解决缓存穿透、击穿、雪崩问题

#### 2.4.3 搜索引擎选型

| 搜索引擎 | 优点 | 缺点 | 适用场景 |
|---------|------|------|---------|
| **Elasticsearch** | 功能最全面、生态最丰富、聚合能力强 | 资源占用高、学习曲线陡 | 全文检索、日志分析、指标聚合 |
| OpenSearch | AWS开源、与ES兼容 | 生态较小、新特性跟进慢 | AWS云环境 |
| Solr | 稳定性好、与Lucene紧密 | 功能较单一、实时性一般 | 传统搜索应用 |
| Meilisearch | 开箱即用、响应快 | 功能较简单、中文支持弱 | 轻量级搜索 |

**选型结论：Elasticsearch 8.x**

应用场景：
- **全文检索**：应用内数据、文档库、知识库的全文搜索
- **日志分析**：应用日志、访问日志的实时分析
- **指标聚合**：业务数据的多维度聚合分析

#### 2.4.4 对象存储选型

| 存储方案 | 优点 | 缺点 | 适用场景 |
|---------|------|------|---------|
| **MinIO** | 开源、S3兼容、性能好、可私有部署 | 超大规模下生态弱于商业产品 | 私有云、混合云 |
| 阿里云OSS | 功能全面、稳定、生态好 | 绑定阿里云、成本较高 | 阿里云环境 |
| AWS S3 | 对象存储鼻祖、生态最完善 | 国内访问慢、合规问题 | 出海业务 |
| 腾讯云COS | 性价比高、与微信生态整合好 | 生态略逊于阿里云 | 腾讯云环境 |

**选型结论：MinIO + 多云适配**

设计策略：
- **私有化部署**：采用MinIO实现S3兼容的对象存储，支持完全私有化
- **多云适配层**：抽象存储接口，支持无缝切换阿里云OSS、腾讯云COS等公有云存储
- **数据安全**：服务端加密、访问控制、版本管理、跨区域复制

---

## 3. 前端架构设计

### 3.1 整体架构设计

#### 3.1.1 架构层次

前端采用分层架构设计，从下到上分为基础设施层、核心能力层、业务组件层和应用层：

```
┌─────────────────────────────────────────────────────────────────┐
│                           应用层                                │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐            │
│  │应用设计器│ │数据建模 │ │流程设计器│ │权限中心 │            │
│  └──────────┘ └──────────┘ └──────────┘ └──────────┘            │
├─────────────────────────────────────────────────────────────────┤
│                         业务组件层                              │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐            │
│  │表单组件│ │列表组件│ │图表组件│ │布局组件│            │
│  └──────────┘ └──────────┘ └──────────┘ └──────────┘            │
├─────────────────────────────────────────────────────────────────┤
│                         核心能力层                              │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐            │
│  │渲染引擎│ │状态管理│ │事件系统│ │插件系统│            │
│  └──────────┘ └──────────┘ └──────────┘ └──────────┘            │
├─────────────────────────────────────────────────────────────────┤
│                         基础设施层                              │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐            │
│  │HTTP客户端│ │存储封装│ │工具函数│ │类型定义│            │
│  └──────────┘ └──────────┘ └──────────┘ └──────────┘            │
└─────────────────────────────────────────────────────────────────┘
```

#### 3.1.2 模块划分

```
src/
├── core/                          # 核心能力层
│   ├── engine/                    # 渲染引擎
│   │   ├── renderer.ts          # 组件渲染器
│   │   ├── parser.ts            # 配置解析器
│   │   └── validator.ts         # 数据校验器
│   ├── state/                     # 状态管理
│   │   ├── store.ts             # 全局状态存储
│   │   ├── actions.ts           # 状态操作
│   │   └── getters.ts           # 状态计算
│   ├── event/                     # 事件系统
│   │   ├── bus.ts               # 事件总线
│   │   ├── handler.ts           # 事件处理器
│   │   └── trigger.ts           # 事件触发器
│   └── plugin/                    # 插件系统
│       ├── manager.ts             # 插件管理器
│       ├── loader.ts              # 插件加载器
│       └── registry.ts            # 插件注册表
│
├── components/                    # 业务组件层
│   ├── form/                      # 表单组件
│   │   ├── Input/                 # 输入框
│   │   ├── Select/                # 下拉选择
│   │   ├── DatePicker/            # 日期选择
│   │   ├── Checkbox/              # 复选框
│   │   ├── Radio/                 # 单选框
│   │   └── Upload/                # 文件上传
│   ├── display/                   # 展示组件
│   │   ├── Table/                 # 数据表格
│   │   ├── List/                  # 列表
│   │   ├── Card/                  # 卡片
│   │   ├── Collapse/              # 折叠面板
│   │   └── Tabs/                  # 标签页
│   ├── chart/                     # 图表组件
│   │   ├── LineChart/             # 折线图
│   │   ├── BarChart/              # 柱状图
│   │   ├── PieChart/              # 饼图
│   │   ├── RadarChart/            # 雷达图
│   │   └── Dashboard/             # 仪表盘
│   └── layout/                    # 布局组件
│       ├── Container/               # 容器
│       ├── Grid/                    # 栅格
│       ├── Split/                   # 分割面板
│       └── Space/                   # 间距
│
├── designer/                      # 设计器模块
│   ├── canvas/                    # 画布区域
│   │   ├── index.vue              # 画布组件
│   │   ├── dragHandler.ts         # 拖拽处理器
│   │   └── selection.ts           # 选区管理
│   ├── components/                # 组件面板
│   │   ├── ComponentList.vue      # 组件列表
│   │   ├── ComponentItem.vue      # 组件项
│   │   └── CategoryTree.vue       # 分类树
│   ├── props/                     # 属性面板
│   │   ├── PropPanel.vue          # 属性面板组件
│   │   ├── PropForm.vue           # 属性表单
│   │   └── EventConfig.vue        # 事件配置
│   └── toolbar/                   # 工具栏
│       ├── Toolbar.vue            # 工具栏组件
│       ├── ActionButtons.vue      # 操作按钮
│       └── ViewSwitch.vue         # 视图切换
│
├── apps/                          # 应用模块
│   ├── modeler/                   # 数据建模
│   ├── workflow/                  # 流程设计
│   ├── permission/                # 权限管理
│   └── settings/                  # 系统设置
│
├── shared/                        # 共享资源
│   ├── api/                       # API接口
│   ├── utils/                     # 工具函数
│   ├── hooks/                     # 组合式函数
│   ├── types/                     # 类型定义
│   └── constants/                 # 常量定义
│
└── assets/                        # 静态资源
    ├── styles/                    # 样式文件
    ├── icons/                     # 图标资源
    └── images/                    # 图片资源

---

## 4. 后端架构设计

### 4.1 整体架构

#### 4.1.1 微服务架构

采用Spring Cloud Alibaba微服务架构，按业务领域划分服务：

```
┌─────────────────────────────────────────────────────────────────┐
│                         接入层                                  │
│    ┌──────────────┐    ┌──────────────┐    ┌──────────────┐    │
│    │   Nginx      │    │   Gateway    │    │  LoadBalancer│    │
│    │  (反向代理)   │    │  (API网关)   │    │  (负载均衡)   │    │
│    └──────────────┘    └──────────────┘    └──────────────┘    │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                       业务服务层                                │
│  ┌────────────┐ ┌────────────┐ ┌────────────┐ ┌────────────┐  │
│  │  应用服务   │ │  数据服务   │ │  流程服务   │ │  权限服务   │  │
│  │ (app-svc)  │ │ (data-svc) │ │(process-svc)│ │(auth-svc)  │  │
│  └────────────┘ └────────────┘ └────────────┘ └────────────┘  │
│  ┌────────────┐ ┌────────────┐ ┌────────────┐ ┌────────────┐  │
│  │  文件服务   │ │  消息服务   │ │  搜索服务   │ │  定时任务   │  │
│  │ (file-svc) │ │ (msg-svc)  │ │(search-svc) │ │ (job-svc)  │  │
│  └────────────┘ └────────────┘ └────────────┘ └────────────┘  │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                       基础设施层                                │
│  ┌────────────┐ ┌────────────┐ ┌────────────┐ ┌────────────┐  │
│  │  MySQL     │ │   Redis    │ │ RabbitMQ   │ │Elasticsearch│  │
│  │ (主数据库)  │ │  (缓存)    │ │ (消息队列)  │ │  (搜索引擎) │  │
│  └────────────┘ └────────────┘ └────────────┘ └────────────┘  │
│  ┌────────────┐ ┌────────────┐ ┌────────────┐ ┌────────────┐  │
│  │   MinIO    │ │  MongoDB   │ │  InfluxDB  │ │   Nacos    │  │
│  │ (对象存储)  │ │ (文档数据库)│ │ (时序数据库)│ │ (配置中心)  │  │
│  └────────────┘ └────────────┘ └────────────┘ └────────────┘  │
└─────────────────────────────────────────────────────────────────┘
```

#### 4.1.2 服务划分

| 服务名称 | 服务标识 | 主要职责 | 依赖服务 |
|---------|---------|---------|---------|
| 网关服务 | gateway | 统一入口、路由转发、限流熔断 | - |
| 认证服务 | auth-service | 用户认证、令牌管理、单点登录 | - |
| 权限服务 | permission-service | 角色权限、数据权限、访问控制 | auth-service |
| 应用服务 | app-service | 应用管理、页面设计、版本控制 | permission-service |
| 数据服务 | data-service | 数据建模、数据查询、数据字典 | app-service |
| 流程服务 | process-service | 流程设计、流程引擎、任务管理 | app-service, data-service |
| 文件服务 | file-service | 文件上传、存储管理、图片处理 | - |
| 消息服务 | message-service | 消息推送、通知中心、模板管理 | - |
| 搜索服务 | search-service | 全文检索、搜索建议、索引管理 | - |
| 任务服务 | job-service | 定时任务、作业调度、执行管理 | - |
| 日志服务 | log-service | 日志收集、日志分析、审计管理 | - |
| 监控服务 | monitor-service | 指标采集、告警管理、仪表盘 | - |

### 4.2 API设计

#### 4.2.1 RESTful API规范

遵循RESTful设计原则，统一API规范：

**1. URL设计规范**

```
/{service}/{version}/{resource}/{action}

示例：
GET    /api/v1/users              # 获取用户列表
GET    /api/v1/users/{id}         # 获取指定用户
POST   /api/v1/users              # 创建用户
PUT    /api/v1/users/{id}         # 更新用户
PATCH  /api/v1/users/{id}         # 部分更新用户
DELETE /api/v1/users/{id}         # 删除用户
```

**2. HTTP方法规范**

| HTTP方法 | 操作类型 | 幂等性 | 使用场景 |
|---------|---------|-------|---------|
| GET | 查询 | 是 | 获取资源列表或详情 |
| POST | 创建 | 否 | 创建新资源 |
| PUT | 更新 | 是 | 完整更新资源 |
| PATCH | 部分更新 | 否 | 部分更新资源 |
| DELETE | 删除 | 是 | 删除资源 |
| HEAD | 检查 | 是 | 获取资源元信息 |
| OPTIONS | 查询支持 | 是 | 查询支持的方法 |

**3. 响应格式规范**

统一响应结构：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {},
  "timestamp": 1699123456789,
  "traceId": "abc123def456"
}
```

响应状态码：

| 状态码 | 含义 | 说明 |
|-------|------|------|
| 200 | 成功 | 请求处理成功 |
| 201 | 创建成功 | 资源创建成功 |
| 204 | 无内容 | 删除成功等 |
| 400 | 请求参数错误 | 参数校验失败 |
| 401 | 未认证 | 用户未登录 |
| 403 | 无权限 | 用户无操作权限 |
| 404 | 资源不存在 | URL或资源不存在 |
| 409 | 资源冲突 | 重复创建等 |
| 422 | 语义错误 | 业务逻辑错误 |
| 429 | 请求过于频繁 | 限流触发 |
| 500 | 服务器内部错误 | 服务端异常 |
| 502 | 网关错误 | 网关层面错误 |
| 503 | 服务不可用 | 服务熔断等 |
| 504 | 网关超时 | 请求超时 |

**4. 分页查询规范**

列表查询统一分页参数：

```
GET /api/v1/users?page=1&size=20&sort=createTime,desc&keyword=xxx

响应：
{
  "code": 200,
  "data": {
    "list": [...],
    "total": 100,
    "page": 1,
    "size": 20,
    "pages": 5
  }
}
```

分页参数：

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|-----|------|------|-------|------|
| page | int | 否 | 1 | 当前页码 |
| size | int | 否 | 20 | 每页大小，最大100 |
| sort | string | 否 | - | 排序字段，格式：field,asc/desc |
| keyword | string | 否 | - | 关键词搜索 |
| filters | object | 否 | - | 高级筛选条件 |

#### 4.2.2 API版本管理

采用URL路径版本控制策略：

```
/api/v1/users        # 版本1
/api/v2/users        # 版本2
```

版本策略：
- 主版本号变更：不兼容的API修改
- 次版本号变更：向后兼容的功能新增
- 修订号变更：向后兼容的问题修复

#### 4.2.3 接口安全

**1. 认证机制**

采用JWT（JSON Web Token）认证：

```
Authorization: Bearer <access_token>
```

Token结构：
```json
{
  "header": {
    "alg": "RS256",
    "typ": "JWT"
  },
  "payload": {
    "sub": "user123",
    "name": "张三",
    "roles": ["admin", "developer"],
    "permissions": ["app:create", "app:edit"],
    "iat": 1699123456,
    "exp": 1699127056,
    "jti": "unique-token-id"
  }
}
```

**2. 接口签名**

敏感接口增加请求签名验证：

```
Headers:
  X-Timestamp: 1699123456789
  X-Nonce: random_string
  X-Signature: SHA256(signature_string)

签名算法：
signature = HMAC-SHA256(
  timestamp + nonce + method + path + body,
  secret_key
)
```

**3. 限流保护**

基于Redis的分布式限流：

```yaml
# 限流规则
rate-limit:
  default:  # 默认规则
    limit: 1000        # 每秒请求数
    burst: 100         # 突发流量
    window: 1s         # 时间窗口
  
  user-api:  # 用户接口
    limit: 100
    burst: 20
  
  upload-api:  # 上传接口
    limit: 10
    burst: 5
```

**4. 防重放攻击**

通过nonce和timestamp防止请求重放：

```java
@Component
public class ReplayAttackFilter extends OncePerRequestFilter {
    
    @Autowired
    private StringRedisTemplate redisTemplate;
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                     HttpServletResponse response,
                                     FilterChain chain) {
        String nonce = request.getHeader("X-Nonce");
        String timestamp = request.getHeader("X-Timestamp");
        
        // 检查时间戳（5分钟有效期）
        long ts = Long.parseLong(timestamp);
        if (Math.abs(System.currentTimeMillis() - ts) > 5 * 60 * 1000) {
            throw new RequestExpiredException();
        }
        
        // 检查nonce是否已使用
        String key = "nonce:" + nonce;
        if (Boolean.TRUE.equals(redisTemplate.hasKey(key))) {
            throw new ReplayAttackException();
        }
        
        // 记录nonce（10分钟过期）
        redisTemplate.opsForValue().set(key, "1", 10, TimeUnit.MINUTES);
        
        chain.doFilter(request, response);
    }
}
```

---

## 5. 数据库设计

### 5.1 数据库架构

采用MySQL主从架构，读写分离：

```
┌─────────────────────────────────────────────────────────────┐
│                      写入流量                                │
└───────────────────────┬───────────────────────────────────┘
                        │
                        ▼
┌─────────────────────────────────────────────────────────────┐
│                    MySQL Master                            │
│              (主库 - 负责写操作)                            │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐      │
│  │  binlog      │  │  数据文件     │  │  redo log    │      │
│  └──────────────┘  └──────────────┘  └──────────────┘      │
└───────────────────────┬───────────────────────────────────┘
                        │ 主从复制
        ┌───────────────┼───────────────┐
        │               │               │
        ▼               ▼               ▼
┌──────────────┐ ┌──────────────┐ ┌──────────────┐
│ Slave 1      │ │ Slave 2      │ │ Slave 3      │
│ (读库-报表)   │ │ (读库-业务)   │ │ (读库-搜索)   │
└──────────────┘ └──────────────┘ └──────────────┘
```

### 5.2 核心表结构设计

#### 5.2.1 用户与权限模块

```sql
-- ==================== 用户表 ====================
CREATE TABLE sys_user (
    id              BIGINT UNSIGNED     NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    username        VARCHAR(64)         NOT NULL COMMENT '用户名',
    password        VARCHAR(128)        NOT NULL COMMENT '密码（加密）',
    nickname        VARCHAR(64)         NULL COMMENT '昵称',
    real_name       VARCHAR(64)         NULL COMMENT '真实姓名',
    email           VARCHAR(128)        NULL COMMENT '邮箱',
    phone           VARCHAR(20)         NULL COMMENT '手机号',
    avatar          VARCHAR(255)        NULL COMMENT '头像URL',
    gender          TINYINT             DEFAULT 0 COMMENT '性别：0未知，1男，2女',
    status          TINYINT             DEFAULT 1 COMMENT '状态：0禁用，1启用',
    user_type       TINYINT             DEFAULT 1 COMMENT '用户类型：1普通用户，2管理员',
    dept_id         BIGINT UNSIGNED     NULL COMMENT '部门ID',
    tenant_id       BIGINT UNSIGNED     NULL COMMENT '租户ID',
    last_login_time DATETIME            NULL COMMENT '最后登录时间',
    last_login_ip   VARCHAR(64)         NULL COMMENT '最后登录IP',
    create_by       BIGINT UNSIGNED     NULL COMMENT '创建人',
    create_time     DATETIME            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by       BIGINT UNSIGNED     NULL COMMENT '更新人',
    update_time     DATETIME            NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT             NOT NULL DEFAULT 0 COMMENT '删除标志：0未删除，1已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username),
    UNIQUE KEY uk_email (email),
    UNIQUE KEY uk_phone (phone),
    KEY idx_dept_id (dept_id),
    KEY idx_tenant_id (tenant_id),
    KEY idx_status (status),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ==================== 角色表 ====================
CREATE TABLE sys_role (
    id          BIGINT UNSIGNED     NOT NULL AUTO_INCREMENT COMMENT '角色ID',
    role_code   VARCHAR(64)         NOT NULL COMMENT '角色编码',
    role_name   VARCHAR(128)        NOT NULL COMMENT '角色名称',
    role_desc   VARCHAR(512)        NULL COMMENT '角色描述',
    role_type   TINYINT             DEFAULT 1 COMMENT '角色类型：1系统角色，2自定义角色',
    data_scope  TINYINT             DEFAULT 1 COMMENT '数据范围：1全部，2本部门，3本部门及下级，4本人',
    status      TINYINT             DEFAULT 1 COMMENT '状态：0禁用，1启用',
    sort_order  INT                 DEFAULT 0 COMMENT '排序',
    tenant_id   BIGINT UNSIGNED     NULL COMMENT '租户ID',
    create_by   BIGINT UNSIGNED     NULL COMMENT '创建人',
    create_time DATETIME            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by   BIGINT UNSIGNED     NULL COMMENT '更新人',
    update_time DATETIME            NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT             NOT NULL DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_code (role_code),
    KEY idx_tenant_id (tenant_id),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- ==================== 用户角色关联表 ====================
CREATE TABLE sys_user_role (
    id          BIGINT UNSIGNED     NOT NULL AUTO_INCREMENT,
    user_id     BIGINT UNSIGNED     NOT NULL COMMENT '用户ID',
    role_id     BIGINT UNSIGNED     NOT NULL COMMENT '角色ID',
    tenant_id   BIGINT UNSIGNED     NULL COMMENT '租户ID',
    create_time DATETIME            NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_role (user_id, role_id),
    KEY idx_role_id (role_id),
    KEY idx_tenant_id (tenant_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- ==================== 菜单表 ====================
CREATE TABLE sys_menu (
    id          BIGINT UNSIGNED     NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
    parent_id   BIGINT UNSIGNED     DEFAULT 0 COMMENT '父菜单ID，0为顶级',
    menu_type   TINYINT             NOT NULL COMMENT '菜单类型：1目录，2菜单，3按钮',
    menu_name   VARCHAR(128)        NOT NULL COMMENT '菜单名称',
    menu_code   VARCHAR(64)         NULL COMMENT '菜单编码',
    icon        VARCHAR(128)        NULL COMMENT '图标',
    path        VARCHAR(255)        NULL COMMENT '路由路径',
    component   VARCHAR(255)        NULL COMMENT '组件路径',
    permission  VARCHAR(255)        NULL COMMENT '权限标识',
    is_external TINYINT             DEFAULT 0 COMMENT '是否外链：0否，1是',
    is_cache    TINYINT             DEFAULT 0 COMMENT '是否缓存：0否，1是',
    is_hidden   TINYINT             DEFAULT 0 COMMENT '是否隐藏：0否，1是',
    status      TINYINT             DEFAULT 1 COMMENT '状态：0禁用，1启用',
    sort_order  INT                 DEFAULT 0 COMMENT '排序',
    tenant_id   BIGINT UNSIGNED     NULL COMMENT '租户ID',
    create_by   BIGINT UNSIGNED     NULL COMMENT '创建人',
    create_time DATETIME            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by   BIGINT UNSIGNED     NULL COMMENT '更新人',
    update_time DATETIME            NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT             NOT NULL DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (id),
    KEY idx_parent_id (parent_id),
    KEY idx_menu_type (menu_type),
    KEY idx_tenant_id (tenant_id),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

-- ==================== 角色菜单关联表 ====================
CREATE TABLE sys_role_menu (
    id          BIGINT UNSIGNED     NOT NULL AUTO_INCREMENT,
    role_id     BIGINT UNSIGNED     NOT NULL COMMENT '角色ID',
    menu_id     BIGINT UNSIGNED     NOT NULL COMMENT '菜单ID',
    tenant_id   BIGINT UNSIGNED     NULL COMMENT '租户ID',
    create_time DATETIME            NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_menu (role_id, menu_id),
    KEY idx_menu_id (menu_id),
    KEY idx_tenant_id (tenant_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

---

## 5. 数据库设计

### 5.1 ER图描述

低代码平台的核心实体关系如下：

```
┌─────────────────────────────────────────────────────────────────────┐
│                          ER图概览                                   │
└─────────────────────────────────────────────────────────────────────┘

用户权限模块：
┌─────────┐     ┌─────────┐     ┌─────────┐
│  sys_   │◄────┤  sys_   │◄────┤  sys_   │
│  user   │     │user_role│     │  role   │
└────┬────┘     └─────────┘     └────┬────┘
     │                                │
     │     ┌─────────┐     ┌─────────┐
     └────►│  sys_   │◄────┤  sys_   │
           │role_menu│     │  menu   │
           └─────────┘     └─────────┘

低代码核心模块：
┌─────────┐     ┌─────────┐     ┌─────────┐
│  app_   │◄────┤  app_   │◄────┤  app_   │
│ tenant  │     │  app    │     │  page   │
└─────────┘     └────┬────┘     └────┬────┘
                     │               │
                     ▼               ▼
                ┌─────────┐    ┌─────────┐
                │  data_  │    │  app_   │
                │ model   │    │component│
                └────┬────┘    └─────────┘
                     │
                     ▼
                ┌─────────┐
                │  data_  │
                │  field  │
                └─────────┘
```

### 5.2 表结构详细设计

#### 5.2.1 应用设计模块

```sql
-- ==================== 租户表 ====================
CREATE TABLE app_tenant (
    id              BIGINT UNSIGNED     NOT NULL AUTO_INCREMENT COMMENT '租户ID',
    tenant_code     VARCHAR(64)         NOT NULL COMMENT '租户编码',
    tenant_name     VARCHAR(128)        NOT NULL COMMENT '租户名称',
    tenant_type     TINYINT             DEFAULT 1 COMMENT '租户类型：1个人，2企业',
    status          TINYINT             DEFAULT 1 COMMENT '状态：0禁用，1启用',
    expire_time     DATETIME            NULL COMMENT '过期时间',
    max_apps        INT                 DEFAULT 10 COMMENT '最大应用数',
    max_users       INT                 DEFAULT 100 COMMENT '最大用户数',
    max_storage     BIGINT              DEFAULT 10737418240 COMMENT '最大存储空间（字节）',
    contact_name    VARCHAR(64)         NULL COMMENT '联系人',
    contact_phone   VARCHAR(20)         NULL COMMENT '联系电话',
    contact_email   VARCHAR(128)        NULL COMMENT '联系邮箱',
    address         VARCHAR(255)        NULL COMMENT '地址',
    logo            VARCHAR(255)        NULL COMMENT 'LOGO',
    description     TEXT                NULL COMMENT '描述',
    create_by       BIGINT UNSIGNED     NULL COMMENT '创建人',
    create_time     DATETIME            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by       BIGINT UNSIGNED     NULL COMMENT '更新人',
    update_time     DATETIME            NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT             NOT NULL DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (id),
    UNIQUE KEY uk_tenant_code (tenant_code),
    KEY idx_status (status),
    KEY idx_expire_time (expire_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='租户表';

-- ==================== 应用表 ====================
CREATE TABLE app_application (
    id              BIGINT UNSIGNED     NOT NULL AUTO_INCREMENT COMMENT '应用ID',
    app_code        VARCHAR(64)         NOT NULL COMMENT '应用编码',
    app_name        VARCHAR(128)        NOT NULL COMMENT '应用名称',
    app_type        TINYINT             DEFAULT 1 COMMENT '应用类型：1普通应用，2模板应用',
    app_icon        VARCHAR(255)        NULL COMMENT '应用图标',
    app_desc        TEXT                NULL COMMENT '应用描述',
    tenant_id       BIGINT UNSIGNED     NOT NULL COMMENT '租户ID',
    status          TINYINT             DEFAULT 0 COMMENT '状态：0草稿，1已发布，2已停用',
    version         VARCHAR(32)         DEFAULT '1.0.0' COMMENT '版本号',
    current_version_id BIGINT UNSIGNED  NULL COMMENT '当前版本ID',
    home_page_id    BIGINT UNSIGNED     NULL COMMENT '首页ID',
    theme_config    JSON                NULL COMMENT '主题配置',
    menu_config     JSON                NULL COMMENT '菜单配置',
    publish_time    DATETIME            NULL COMMENT '发布时间',
    create_by       BIGINT UNSIGNED     NULL COMMENT '创建人',
    create_time     DATETIME            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by       BIGINT UNSIGNED     NULL COMMENT '更新人',
    update_time     DATETIME            NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT             NOT NULL DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (id),
    UNIQUE KEY uk_app_code (app_code, tenant_id),
    KEY idx_tenant_id (tenant_id),
    KEY idx_status (status),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='应用表';

-- ==================== 应用版本表 ====================
CREATE TABLE app_version (
    id              BIGINT UNSIGNED     NOT NULL AUTO_INCREMENT COMMENT '版本ID',
    app_id          BIGINT UNSIGNED     NOT NULL COMMENT '应用ID',
    version         VARCHAR(32)         NOT NULL COMMENT '版本号',
    version_desc    TEXT                NULL COMMENT '版本说明',
    page_config     JSON                NOT NULL COMMENT '页面配置',
    data_config     JSON                NULL COMMENT '数据配置',
    flow_config     JSON                NULL COMMENT '流程配置',
    status          TINYINT             DEFAULT 1 COMMENT '状态：0草稿，1已发布',
    publish_time    DATETIME            NULL COMMENT '发布时间',
    create_by       BIGINT UNSIGNED     NULL COMMENT '创建人',
    create_time     DATETIME            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by       BIGINT UNSIGNED     NULL COMMENT '更新人',
    update_time     DATETIME            NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT             NOT NULL DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (id),
    UNIQUE KEY uk_app_version (app_id, version),
    KEY idx_app_id (app_id),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='应用版本表';

-- ==================== 页面表 ====================
CREATE TABLE app_page (
    id              BIGINT UNSIGNED     NOT NULL AUTO_INCREMENT COMMENT '页面ID',
    page_code       VARCHAR(64)         NOT NULL COMMENT '页面编码',
    page_name       VARCHAR(128)        NOT NULL COMMENT '页面名称',
    page_type       TINYINT             DEFAULT 1 COMMENT '页面类型：1普通页面，2弹窗，3抽屉',
    app_id          BIGINT UNSIGNED     NOT NULL COMMENT '应用ID',
    parent_id       BIGINT UNSIGNED     DEFAULT 0 COMMENT '父页面ID',
    component_config JSON               NOT NULL COMMENT '组件配置',
    data_config     JSON                NULL COMMENT '数据配置',
    event_config    JSON                NULL COMMENT '事件配置',
    style_config    JSON                NULL COMMENT '样式配置',
    sort_order      INT                 DEFAULT 0 COMMENT '排序',
    is_home         TINYINT             DEFAULT 0 COMMENT '是否首页：0否，1是',
    status          TINYINT             DEFAULT 1 COMMENT '状态：0禁用，1启用',
    create_by       BIGINT UNSIGNED     NULL COMMENT '创建人',
    create_time     DATETIME            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by       BIGINT UNSIGNED     NULL COMMENT '更新人',
    update_time     DATETIME            NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT             NOT NULL DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (id),
    UNIQUE KEY uk_page_code (app_id, page_code),
    KEY idx_app_id (app_id),
    KEY idx_parent_id (parent_id),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='页面表';

-- ==================== 数据源表 ====================
CREATE TABLE data_source (
    id              BIGINT UNSIGNED     NOT NULL AUTO_INCREMENT COMMENT '数据源ID',
    source_code     VARCHAR(64)         NOT NULL COMMENT '数据源编码',
    source_name     VARCHAR(128)        NOT NULL COMMENT '数据源名称',
    source_type     TINYINT             NOT NULL COMMENT '数据源类型：1MySQL，2PostgreSQL，3Oracle，4SQLServer，5MongoDB，6Redis，7Elasticsearch',
    driver_class    VARCHAR(255)        NULL COMMENT '驱动类名',
    jdbc_url        VARCHAR(512)        NULL COMMENT 'JDBC连接URL',
    host            VARCHAR(255)        NULL COMMENT '主机地址',
    port            INT                 NULL COMMENT '端口',
    database_name   VARCHAR(128)        NULL COMMENT '数据库名',
    username        VARCHAR(128)        NULL COMMENT '用户名',
    password        VARCHAR(255)        NULL COMMENT '密码（加密）',
    connect_timeout INT                 DEFAULT 30 COMMENT '连接超时（秒）',
    pool_config     JSON                NULL COMMENT '连接池配置',
    ext_config      JSON                NULL COMMENT '扩展配置',
    status          TINYINT             DEFAULT 1 COMMENT '状态：0禁用，1启用，2连接失败',
    test_time       DATETIME            NULL COMMENT '最后测试时间',
    remark          VARCHAR(512)        NULL COMMENT '备注',
    tenant_id       BIGINT UNSIGNED     NULL COMMENT '租户ID',
    create_by       BIGINT UNSIGNED     NULL COMMENT '创建人',
    create_time     DATETIME            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by       BIGINT UNSIGNED     NULL COMMENT '更新人',
    update_time     DATETIME            NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT             NOT NULL DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (id),
    UNIQUE KEY uk_source_code (source_code, tenant_id),
    KEY idx_tenant_id (tenant_id),
    KEY idx_source_type (source_type),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据源表';

-- ==================== 数据模型表 ====================
CREATE TABLE data_model (
    id              BIGINT UNSIGNED     NOT NULL AUTO_INCREMENT COMMENT '模型ID',
    model_code      VARCHAR(64)         NOT NULL COMMENT '模型编码',
    model_name      VARCHAR(128)        NOT NULL COMMENT '模型名称',
    model_type      TINYINT             DEFAULT 1 COMMENT '模型类型：1主表，2从表，3树表',
    table_name      VARCHAR(128)        NOT NULL COMMENT '数据库表名',
    source_id       BIGINT UNSIGNED     NULL COMMENT '数据源ID，NULL表示默认数据源',
    app_id          BIGINT UNSIGNED     NULL COMMENT '所属应用ID',
    is_tree         TINYINT             DEFAULT 0 COMMENT '是否树表：0否，1是',
    tree_key        VARCHAR(64)         NULL COMMENT '树主键字段',
    tree_parent_key VARCHAR(64)         NULL COMMENT '树父字段',
    tree_name       VARCHAR(64)         NULL COMMENT '树名称字段',
    status          TINYINT             DEFAULT 0 COMMENT '状态：0草稿，1已发布',
    publish_time    DATETIME            NULL COMMENT '发布时间',
    remark          VARCHAR(512)        NULL COMMENT '备注',
    tenant_id       BIGINT UNSIGNED     NULL COMMENT '租户ID',
    create_by       BIGINT UNSIGNED     NULL COMMENT '创建人',
    create_time     DATETIME            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by       BIGINT UNSIGNED     NULL COMMENT '更新人',
    update_time     DATETIME            NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT             NOT NULL DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (id),
    UNIQUE KEY uk_model_code (model_code, tenant_id),
    UNIQUE KEY uk_table_name (table_name, tenant_id),
    KEY idx_app_id (app_id),
    KEY idx_tenant_id (tenant_id),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据模型表';

-- ==================== 模型字段表 ====================
CREATE TABLE data_field (
    id              BIGINT UNSIGNED     NOT NULL AUTO_INCREMENT COMMENT '字段ID',
    model_id        BIGINT UNSIGNED     NOT NULL COMMENT '模型ID',
    field_code      VARCHAR(64)         NOT NULL COMMENT '字段编码',
    field_name      VARCHAR(128)        NOT NULL COMMENT '字段名称',
    column_name     VARCHAR(128)        NOT NULL COMMENT '数据库列名',
    data_type       VARCHAR(32)         NOT NULL COMMENT '数据类型：varchar、int、bigint、decimal、datetime、text、json等',
    length          INT                 NULL COMMENT '长度',
    precision_num   INT                 NULL COMMENT '精度',
    scale           INT                 NULL COMMENT '小数位数',
    is_pk           TINYINT             DEFAULT 0 COMMENT '是否主键：0否，1是',
    is_required     TINYINT             DEFAULT 0 COMMENT '是否必填：0否，1是',
    is_unique       TINYINT             DEFAULT 0 COMMENT '是否唯一：0否，1是',
    is_index        TINYINT             DEFAULT 0 COMMENT '是否索引：0否，1是',
    default_value   VARCHAR(255)        NULL COMMENT '默认值',
    field_type      VARCHAR(32)         DEFAULT 'input' COMMENT '组件类型：input、select、date、number等',
    field_props     JSON                NULL COMMENT '组件属性',
    field_rules     JSON                NULL COMMENT '校验规则',
    sort_order      INT                 DEFAULT 0 COMMENT '排序',
    remark          VARCHAR(512)        NULL COMMENT '备注',
    create_by       BIGINT UNSIGNED     NULL COMMENT '创建人',
    create_time     DATETIME            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by       BIGINT UNSIGNED     NULL COMMENT '更新人',
    update_time     DATETIME            NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT             NOT NULL DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (id),
    UNIQUE KEY uk_model_field (model_id, field_code),
    UNIQUE KEY uk_model_column (model_id, column_name),
    KEY idx_model_id (model_id),
    KEY idx_field_type (field_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='模型字段表';

-- ==================== 流程定义表 ====================
CREATE TABLE bpm_process_definition (
    id                  BIGINT UNSIGNED     NOT NULL AUTO_INCREMENT COMMENT '流程定义ID',
    process_key         VARCHAR(64)         NOT NULL COMMENT '流程标识',
    process_name        VARCHAR(128)        NOT NULL COMMENT '流程名称',
    process_type        TINYINT             DEFAULT 1 COMMENT '流程类型：1审批流，2工作流',
    category_id         BIGINT UNSIGNED     NULL COMMENT '分类ID',
    app_id              BIGINT UNSIGNED     NULL COMMENT '所属应用ID',
    model_id            BIGINT UNSIGNED     NULL COMMENT '关联数据模型ID',
    form_id             BIGINT UNSIGNED     NULL COMMENT '关联表单ID',
    version             INT                 DEFAULT 1 COMMENT '版本号',
    is_latest           TINYINT             DEFAULT 1 COMMENT '是否最新版本：0否，1是',
    bpmn_xml            LONGTEXT            NULL COMMENT 'BPMN XML',
    process_json        JSON                NULL COMMENT '流程JSON配置',
    status              TINYINT             DEFAULT 0 COMMENT '状态：0草稿，1已启用，2已停用',
    deploy_time         DATETIME            NULL COMMENT '部署时间',
    remark              VARCHAR(512)        NULL COMMENT '备注',
    tenant_id           BIGINT UNSIGNED     NULL COMMENT '租户ID',
    create_by           BIGINT UNSIGNED     NULL COMMENT '创建人',
    create_time         DATETIME            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by           BIGINT UNSIGNED     NULL COMMENT '更新人',
    update_time         DATETIME            NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted             TINYINT             NOT NULL DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (id),
    UNIQUE KEY uk_process_key_ver (process_key, version, tenant_id),
    KEY idx_app_id (app_id),
    KEY idx_tenant_id (tenant_id),
    KEY idx_status (status),
    KEY idx_is_latest (is_latest)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='流程定义表';

-- ==================== 系统日志表 ====================
CREATE TABLE sys_operation_log (
    id              BIGINT UNSIGNED     NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    log_type        TINYINT             NOT NULL COMMENT '日志类型：1操作，2登录，3异常',
    log_level       VARCHAR(16)         DEFAULT 'INFO' COMMENT '日志级别：DEBUG、INFO、WARN、ERROR',
    title           VARCHAR(255)        NULL COMMENT '日志标题',
    content         TEXT                NULL COMMENT '日志内容',
    request_method  VARCHAR(16)         NULL COMMENT '请求方式',
    request_url     VARCHAR(512)        NULL COMMENT '请求URL',
    request_params  TEXT                NULL COMMENT '请求参数',
    response_data   TEXT                NULL COMMENT '响应数据',
    execute_time    BIGINT              NULL COMMENT '执行时长（毫秒）',
    ip_address      VARCHAR(64)         NULL COMMENT 'IP地址',
    ip_location     VARCHAR(255)        NULL COMMENT 'IP归属地',
    user_agent      VARCHAR(512)        NULL COMMENT '用户代理',
    browser         VARCHAR(64)         NULL COMMENT '浏览器',
    os              VARCHAR(64)         NULL COMMENT '操作系统',
    device          VARCHAR(64)         NULL COMMENT '设备',
    error_msg       TEXT                NULL COMMENT '错误信息',
    error_stack     TEXT                NULL COMMENT '错误堆栈',
    user_id         BIGINT UNSIGNED     NULL COMMENT '操作用户ID',
    user_name       VARCHAR(64)         NULL COMMENT '操作用户名',
    tenant_id       BIGINT UNSIGNED     NULL COMMENT '租户ID',
    create_time     DATETIME            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_log_type (log_type),
    KEY idx_log_level (log_level),
    KEY idx_user_id (user_id),
    KEY idx_tenant_id (tenant_id),
    KEY idx_create_time (create_time),
    KEY idx_ip_address (ip_address)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统操作日志表';

---

## 6. 中间件选型

### 6.1 消息队列

**选型：RabbitMQ + Kafka**

RabbitMQ用于核心业务消息传递，Kafka用于日志采集和大数据处理。

**RabbitMQ配置建议：**
- 镜像队列：3副本
- 消息持久化：开启
- 生产者确认：开启
- 消费者ACK：手动确认

**Kafka配置建议：**
- 副本因子：3
- 最小ISR：2
- 分区数：根据吞吐量规划
- 数据保留：7天

### 6.2 缓存中间件

**选型：Redis Cluster**

**架构设计：**
```
┌─────────────────────────────────────────────────────────┐
│                    Redis Cluster                        │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐             │
│  │ Master 1 │  │ Master 2 │  │ Master 3 │             │
│  │:6379     │  │:6380     │  │:6381     │             │
│  └────┬─────┘  └────┬─────┘  └────┬─────┘             │
│       │             │             │                    │
│  ┌────┴─────┐  ┌────┴─────┐  ┌────┴─────┐             │
│  │ Slave 1  │  │ Slave 2  │  │ Slave 3  │             │
│  │:6389     │  │:6390     │  │:6391     │             │
│  └──────────┘  └──────────┘  └──────────┘             │
└─────────────────────────────────────────────────────────┘
```

**关键配置：**
- 节点数：6个（3主3从）
- 内存：每个节点8GB
- 持久化：RDB+AOF
- 最大内存策略：allkeys-lru

### 6.3 搜索引擎

**选型：Elasticsearch**

**集群规划：**
```
┌─────────────────────────────────────────────────────────┐
│                 Elasticsearch Cluster                   │
│                                                         │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐    │
│  │   Master     │  │   Master     │  │   Master     │    │
│  │    Node 1    │  │    Node 2    │  │    Node 3    │    │
│  │  (仅主节点)   │  │  (仅主节点)   │  │  (仅主节点)   │    │
│  └──────────────┘  └──────────────┘  └──────────────┘    │
│                                                         │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐    │
│  │   Data       │  │   Data       │  │   Data       │    │
│  │    Node 1    │  │    Node 2    │  │    Node 3    │    │
│  │  (数据节点)   │  │  (数据节点)   │  │  (数据节点)   │    │
│  └──────────────┘  └──────────────┘  └──────────────┘    │
│                                                         │
│  ┌──────────────────────────────────────────────────┐    │
│  │              Ingest Node（可选）                  │    │
│  │           数据预处理节点                           │    │
│  └──────────────────────────────────────────────────┘    │
│                                                         │
│  ┌──────────────────────────────────────────────────┐    │
│  │              Coordinating Node（可选）            │    │
│  │           协调节点（负载均衡）                     │    │
│  └──────────────────────────────────────────────────┘    │
│                                                         │
└─────────────────────────────────────────────────────────┘
```

**关键配置：**
- 主节点：3个（最低配置）
- 数据节点：3个起步
- 分片数：根据数据量，默认5个主分片
- 副本数：1个（生产环境推荐）
- 堆内存：不超过32GB，建议26GB

---

## 7. 开发规范

### 7.1 代码规范

#### 7.1.1 命名规范

| 类型 | 规范 | 示例 |
|-----|------|------|
| 类名 | 大驼峰 | UserService, DataModelController |
| 接口名 | 大驼峰，以I开头或形容词 | IUserService, DataAccessible |
| 方法名 | 小驼峰 | getUserById, createDataModel |
| 变量名 | 小驼峰 | userName, dataModelId |
| 常量名 | 全大写下划线 | MAX_PAGE_SIZE, DEFAULT_TIMEOUT |
| 包名 | 全小写 | com.lowcode.platform.service |
| 数据库表 | 小写下划线 | sys_user, data_model |
| 数据库字段 | 小写下划线 | user_name, create_time |

#### 7.1.2 代码格式

**Java代码规范：**

```java
/**
 * 用户服务实现类
 * 
 * @author author
 * @since 1.0.0
 */
@Service
@Validated
@Slf4j
public class UserServiceImpl implements UserService {
    
    /**
     * 用户Mapper
     */
    @Autowired
    private UserMapper userMapper;
    
    /**
     * 根据ID获取用户
     * 
     * @param id 用户ID
     * @return 用户信息
     * @throws NotFoundException 用户不存在时抛出
     */
    @Override
    @Transactional(readOnly = true)
    public UserVO getUserById(@NotNull Long id) {
        User user = userMapper.selectById(id);
        if (user == null || user.getDeleted()) {
            throw new NotFoundException("用户不存在：" + id);
        }
        return convertToVO(user);
    }
    
    /**
     * 创建用户
     * 
     * @param dto 创建参数
     * @return 创建后的用户信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserVO createUser(@Valid @NotNull UserCreateDTO dto) {
        // 检查用户名是否存在
        if (userMapper.exists(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername()))) {
            throw new BusinessException("用户名已存在：" + dto.getUsername());
        }
        
        // 构建用户实体
        User user = new User();
        BeanUtils.copyProperties(dto, user);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setStatus(1);
        user.setCreateBy(SecurityUtils.getCurrentUserId());
        user.setCreateTime(LocalDateTime.now());
        
        // 保存用户
        userMapper.insert(user);
        
        log.info("创建用户成功：userId={}, username={}", user.getId(), user.getUsername());
        
        return convertToVO(user);
    }
    
    /**
     * 转换为用户VO
     * 
     * @param user 用户实体
     * @return 用户VO
     */
    private UserVO convertToVO(User user) {
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        // 敏感字段脱敏
        vo.setPhone(DesensitizeUtils.maskPhone(user.getPhone()));
        vo.setEmail(DesensitizeUtils.maskEmail(user.getEmail()));
        return vo;
    }
}
```

**Vue代码规范：**

```vue
<template>
  <!-- 组件模板 -->
  <div class="user-list">
    <!-- 搜索区域 -->
    <el-form :model="searchForm" inline>
      <el-form-item label="用户名">
        <el-input v-model="searchForm.username" placeholder="请输入用户名" clearable />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>
    
    <!-- 操作按钮 -->
    <div class="table-operations">
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>新增用户
      </el-button>
      <el-button type="danger" :disabled="!selectedRows.length" @click="handleBatchDelete">
        <el-icon><Delete /></el-icon>批量删除
      </el-button>
    </div>
    
    <!-- 数据表格 -->
    <el-table
      v-loading="loading"
      :data="tableData"
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="55" />
      <el-table-column prop="username" label="用户名" min-width="120" />
      <el-table-column prop="nickname" label="昵称" min-width="120" />
      <el-table-column prop="email" label="邮箱" min-width="180" />
      <el-table-column prop="phone" label="手机号" min-width="140" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" min-width="180" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-button type="primary" link @click="handleView(row)">详情</el-button>
          <el-dropdown @command="(command) => handleCommand(command, row)">
            <el-button type="primary" link>更多<el-icon class="el-icon--right"><arrow-down /></el-icon></el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="resetPassword">重置密码</el-dropdown-item>
                <el-dropdown-item command="assignRole">分配角色</el-dropdown-item>
                <el-dropdown-item divided command="delete" class="danger">删除</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
      </el-table-column>
    </el-table>
    
    <!-- 分页 -->
    <el-pagination
      v-model:current-page="pagination.page"
      v-model:page-size="pagination.size"
      :total="pagination.total"
      :page-sizes="[10, 20, 50, 100]"
      layout="total, sizes, prev, pager, next, jumper"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Delete, ArrowDown } from '@element-plus/icons-vue'
import type { UserInfo, UserQuery, PageResult } from '@/types'
import { getUserList, deleteUser, batchDeleteUsers } from '@/api/user'

// 搜索表单
const searchForm = reactive<UserQuery>({
  username: '',
  nickname: '',
  status: undefined,
  createTimeStart: '',
  createTimeEnd: ''
})

// 表格数据
const loading = ref(false)
const tableData = ref<UserInfo[]>([])
const selectedRows = ref<UserInfo[]>([])

// 分页
const pagination = reactive({
  page: 1,
  size: 20,
  total: 0
})

// 获取列表数据
const fetchData = async () => {
  loading.value = true
  try {
    const params = {
      ...searchForm,
      page: pagination.page,
      size: pagination.size
    }
    const res: PageResult<UserInfo> = await getUserList(params)
    tableData.value = res.list
    pagination.total = res.total
  } catch (error) {
    console.error('获取用户列表失败:', error)
    ElMessage.error('获取数据失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.page = 1
  fetchData()
}

// 重置
const handleReset = () => {
  Object.assign(searchForm, {
    username: '',
    nickname: '',
    status: undefined,
    createTimeStart: '',
    createTimeEnd: ''
  })
  handleSearch()
}

// 表格选择
const handleSelectionChange = (rows: UserInfo[]) => {
  selectedRows.value = rows
}

// 分页大小变化
const handleSizeChange = (size: number) => {
  pagination.size = size
  fetchData()
}

// 页码变化
const handleCurrentChange = (page: number) => {
  pagination.page = page
  fetchData()
}

// 新增
const handleAdd = () => {
  // TODO: 打开新增弹窗
  console.log('新增用户')
}

// 编辑
const handleEdit = (row: UserInfo) => {
  // TODO: 打开编辑弹窗
  console.log('编辑用户:', row)
}

// 详情
const handleView = (row: UserInfo) => {
  // TODO: 打开详情弹窗
  console.log('查看详情:', row)
}

// 批量删除
const handleBatchDelete = async () => {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请选择要删除的数据')
    return
  }
  
  try {
    await ElMessageBox.confirm(
      `确定要删除选中的 ${selectedRows.value.length} 条数据吗？`,
      '确认删除',
      { type: 'warning' }
    )
    
    const ids = selectedRows.value.map(row => row.id)
    await batchDeleteUsers(ids)
    ElMessage.success('删除成功')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量删除失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

// 更多操作
const handleCommand = (command: string, row: UserInfo) => {
  switch (command) {
    case 'resetPassword':
      // TODO: 重置密码
      console.log('重置密码:', row)
      break
    case 'assignRole':
      // TODO: 分配角色
      console.log('分配角色:', row)
      break
    case 'delete':
      // TODO: 删除
      console.log('删除:', row)
      break
  }
}

// 生命周期
onMounted(() => {
  fetchData()
})
</script>

<style scoped lang="scss">
.user-list {
  padding: 20px;
  
  .table-operations {
    margin: 16px 0;
  }
  
  .el-pagination {
    margin-top: 16px;
    justify-content: flex-end;
  }
  
  :deep(.danger) {
    color: #f56c6c;
  }
}
</style>
```

### 4.2 接口规范

#### 4.2.1 RESTful API规范

- URL设计：/api/{version}/{resource}/{action}
- HTTP方法：GET查询、POST创建、PUT更新、DELETE删除
- 响应格式统一：{ code, message, data, timestamp, traceId }
- 状态码规范：200成功、400参数错误、401未认证、403无权限、404不存在、500服务器错误

#### 4.2.2 接口安全

- JWT Token认证机制
- 接口签名验证（敏感接口）
- HTTPS传输加密
- 接口防重放攻击（nonce + timestamp）
- 分布式限流保护

### 4.3 服务间通信

#### 4.3.1 同步通信

- OpenFeign + Ribbon实现服务间HTTP调用
- 熔断降级：Sentinel
- 重试机制：指数退避策略

#### 4.3.2 异步通信

- RabbitMQ：核心业务消息（订单、通知）
- Kafka：日志采集、大数据处理
- 死信队列：处理失败消息
- 消息幂等性：保证消息不重复消费

---

## 8. 总结

### 8.1 技术架构总览

本低代码平台采用前后端分离的微服务架构：

**前端技术栈：**
- Vue 3 + TypeScript + Vite
- Pinia状态管理 + Vue Router路由
- Element Plus组件库 + ECharts图表
- 模块化设计 + 组件化开发

**后端技术栈：**
- Spring Boot 3 + Java 17
- Spring Cloud Alibaba微服务
- MyBatis Plus + MySQL 8.0
- Redis + RabbitMQ + Elasticsearch

**基础设施：**
- Docker容器化部署
- Kubernetes集群编排
- Nginx负载均衡
- Prometheus + Grafana监控

### 8.2 核心亮点

1. **可视化设计**：拖拽式界面设计，降低开发门槛
2. **数据驱动**：动态数据建模，支持复杂业务场景
3. **流程引擎**：内置工作流，支持业务流程编排
4. **插件扩展**：完善的插件机制，支持功能扩展
5. **企业级特性**：多租户、权限管理、审计日志

### 8.3 后续规划

1. **AI集成**：引入AI辅助开发、智能推荐
2. **低代码+无代码**：降低使用门槛
3. **多端适配**：PC、移动、小程序统一开发
4. **生态建设**：组件市场、模板市场
5. **云原生**：Serverless、云原生架构

---

**文档版本：** v1.0.0  
**编写日期：** 2026-05-02  
**编写人：** 技术架构团队

