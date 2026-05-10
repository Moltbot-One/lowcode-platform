# 企业级低代码应用开发平台 - 部署手册

## 文档信息
- **版本**: v1.0.0
- **编制日期**: 2025-01
- **编制单位**: 产品研发部
- **文档密级**: 内部公开

---

## 目录
1. [部署概述](#1-部署概述)
2. [环境准备](#2-环境准备)
3. [安装步骤](#3-安装步骤)
4. [配置指南](#4-配置指南)
5. [运维管理](#5-运维管理)
6. [故障排查](#6-故障排查)

---

## 1. 部署概述

### 1.1 部署模式

平台支持多种部署模式，适应不同场景需求：

| 部署模式 | 适用场景 | 特点 |
|---------|---------|------|
| **单机部署** | 开发测试、小型应用 | 简单快速，资源要求低 |
| **高可用集群** | 生产环境、关键业务 | 高可用、高性能、易扩展 |
| **容器化部署** | 云原生、微服务架构 | 弹性伸缩、快速交付 |
| **多租户SaaS** | 云服务、平台运营 | 资源隔离、独立计费 |

### 1.2 架构说明

#### 1.2.1 单机部署架构

```
┌─────────────────────────────────────────┐
│              单机服务器                  │
│  ┌─────────────────────────────────┐    │
│  │         Nginx (反向代理)         │    │
│  │           端口: 80/443            │    │
│  └─────────────────────────────────┘    │
│                   │                      │
│  ┌─────────────────────────────────┐    │
│  │       前端应用 (Nginx)           │    │
│  │           端口: 8080            │    │
│  └─────────────────────────────────┘    │
│                   │                      │
│  ┌─────────────────────────────────┐    │
│  │      后端服务 (Spring Boot)      │    │
│  │           端口: 8081            │    │
│  └─────────────────────────────────┘    │
│                   │                      │
│  ┌─────────────────────────────────┐    │
│  │        MySQL (数据库)            │    │
│  │           端口: 3306            │    │
│  └─────────────────────────────────┘    │
│                                         │
│  ┌─────────────────────────────────┐    │
│  │        Redis (缓存)              │    │
│  │           端口: 6379            │    │
│  └─────────────────────────────────┘    │
└─────────────────────────────────────────┘
```

#### 1.2.2 高可用集群架构

```
┌─────────────────────────────────────────────────────────────────┐
│                        负载均衡层                                 │
│  ┌─────────────┐              ┌─────────────┐                    │
│  │   LVS/HA    │──────────────│   LVS/HA    │                    │
│  │  (Master)   │◄────────────►│  (Backup)   │                    │
│  │  10.0.0.1   │              │  10.0.0.2   │                    │
│  └─────────────┘              └─────────────┘                    │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                        网关层                                     │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐                │
│  │   Nginx     │  │   Nginx     │  │   Nginx     │                │
│  │  (Node1)    │  │  (Node2)    │  │  (Node3)    │                │
│  │  10.0.1.1   │  │  10.0.1.2   │  │  10.0.1.3   │                │
│  └─────────────┘  └─────────────┘  └─────────────┘                │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                      应用服务层                                   │
│  ┌───────────────────────────────────────────────────────────┐  │
│  │                   Kubernetes Cluster                       │  │
│  │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐         │  │
│  │  │   App Pod   │  │   App Pod   │  │   App Pod   │         │  │
│  │  │  (Replica)  │  │  (Replica)  │  │  (Replica)  │         │  │
│  │  └─────────────┘  └─────────────┘  └─────────────┘         │  │
│  │                                                            │  │
│  │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐         │  │
│  │  │  Process    │  │   Report    │  │    Rule     │         │  │
│  │  │    Pod      │  │    Pod      │  │    Pod      │         │  │
│  │  └─────────────┘  └─────────────┘  └─────────────┘         │  │
│  └───────────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                       数据层                                      │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐              │
│  │   MySQL     │  │   Redis     │  │  RabbitMQ   │              │
│  │   Master    │◄─┤   Cluster   │  │    Queue    │              │
│  │  10.0.3.1   │  │  10.0.4.x   │  │  10.0.5.x   │              │
│  └──────┬──────┘  └─────────────┘  └─────────────┘              │
│         │                                                        │
│  ┌──────┴──────┐  ┌─────────────┐  ┌─────────────┐              │
│  │   MySQL     │  │  Elasticsearch │  │    MinIO    │              │
│  │    Slave    │  │   Cluster   │  │   Object    │              │
│  │  10.0.3.2   │  │  10.0.6.x   │  │   Storage   │              │
│  └─────────────┘  └─────────────┘  └─────────────┘              │
└─────────────────────────────────────────────────────────────────┘
```

---

## 2. 环境准备

### 2.1 服务器要求

#### 2.1.1 硬件配置

**最低配置（开发/测试环境）**：
| 配置项 | 规格 |
|-------|------|
| CPU | 4核 |
| 内存 | 16GB |
| 磁盘 | 200GB SSD |
| 网络 | 100Mbps |

**推荐配置（生产环境-单节点）**：
| 配置项 | 规格 |
|-------|------|
| CPU | 16核 |
| 内存 | 64GB |
| 磁盘 | 1TB SSD |
| 网络 | 1Gbps |

**生产环境-集群配置**：
| 节点类型 | 数量 | 单节点配置 |
|---------|------|-----------|
| 负载均衡节点 | 2 | 4核8G |
| 应用服务节点 | 3+ | 8核32G |
| 数据库主节点 | 1 | 16核64G+SSD |
| 数据库从节点 | 2 | 16核64G+SSD |
| 缓存节点 | 3 | 8核32G |
| 消息队列节点 | 3 | 8核32G |

#### 2.1.2 操作系统要求

**支持的操作系统**：
| 操作系统 | 版本 | 支持状态 |
|---------|------|---------|
| CentOS | 7.x / 8.x | 推荐 |
| RHEL | 7.x / 8.x | 推荐 |
| Ubuntu | 20.04 LTS / 22.04 LTS | 推荐 |
| Debian | 10 / 11 | 支持 |
| Windows Server | 2019 / 2022 | 支持 |

**系统内核要求**：
- Linux内核版本 ≥ 3.10
- 启用cgroup支持
- 启用overlayfs（用于Docker）

### 2.2 软件依赖

#### 2.2.1 基础软件

| 软件 | 版本要求 | 用途 |
|-----|---------|------|
| Docker | ≥ 24.0 | 容器运行环境 |
| Docker Compose | ≥ 2.20 | 多容器编排 |
| Kubernetes | ≥ 1.28 | 容器编排（集群模式） |
| Helm | ≥ 3.12 | K8s包管理 |
| Git | ≥ 2.40 | 版本控制 |

#### 2.2.2 数据库

| 数据库 | 版本要求 | 用途 |
|-------|---------|------|
| MySQL | ≥ 8.0 | 关系型数据库 |
| Redis | ≥ 7.0 | 缓存/会话存储 |
| MongoDB | ≥ 6.0 | 文档数据库 |
| Elasticsearch | ≥ 8.0 | 搜索引擎 |
| Kafka | ≥ 3.5 | 消息队列 |

#### 2.2.3 中间件

| 中间件 | 版本要求 | 用途 |
|-------|---------|------|
| Nginx | ≥ 1.24 | 反向代理/负载均衡 |
| MinIO | ≥ RELEASE.2023 | 对象存储 |
| Nacos | ≥ 2.2 | 服务注册/配置中心 |
| Sentinel | ≥ 1.8 | 流量控制/熔断降级 |

### 2.3 网络配置

#### 2.3.1 端口需求

| 服务 | 端口 | 协议 | 说明 |
|-----|------|-----|------|
| HTTP | 80 | TCP | Web访问（HTTP） |
| HTTPS | 443 | TCP | Web访问（HTTPS） |
| 前端应用 | 8080 | TCP | 前端静态资源服务 |
| 后端API | 8081 | TCP | 后端API服务 |
| MySQL | 3306 | TCP | 数据库服务 |
| Redis | 6379 | TCP | 缓存服务 |
| MongoDB | 27017 | TCP | 文档数据库 |
| Elasticsearch | 9200 | TCP | 搜索引擎 |
| Kafka | 9092 | TCP | 消息队列 |
| Nacos | 8848 | TCP | 配置/注册中心 |
| Sentinel | 8719 | TCP | 监控控制台 |

#### 2.3.2 防火墙配置

**CentOS/RHEL (firewalld)**：
```bash
# 开放必要端口
firewall-cmd --permanent --add-port=80/tcp
firewall-cmd --permanent --add-port=443/tcp
firewall-cmd --permanent --add-port=8080-8081/tcp
firewall-cmd --permanent --add-port=3306/tcp
firewall-cmd --permanent --add-port=6379/tcp

# 重新加载防火墙
firewall-cmd --reload

# 查看已开放端口
firewall-cmd --list-ports
```

**Ubuntu/Debian (ufw)**：
```bash
# 开放必要端口
ufw allow 80/tcp
ufw allow 443/tcp
ufw allow 8080:8081/tcp
ufw allow 3306/tcp
ufw allow 6379/tcp

# 启用防火墙
ufw enable

# 查看状态
ufw status
```

---

## 3. 安装步骤

### 3.1 单节点部署（Docker Compose）

单节点部署适用于开发测试环境或小型生产环境。

#### 3.1.1 环境准备

**1. 安装Docker**：
```bash
# CentOS/RHEL
yum install -y yum-utils
yum-config-manager --add-repo https://download.docker.com/linux/centos/docker-ce.repo
yum install -y docker-ce docker-ce-cli containerd.io
systemctl start docker
systemctl enable docker

# Ubuntu/Debian
apt-get update
apt-get install -y apt-transport-https ca-certificates curl gnupg lsb-release
curl -fsSL https://download.docker.com/linux/ubuntu/gpg | gpg --dearmor -o /usr/share/keyrings/docker-archive-keyring.gpg
echo "deb [arch=amd64 signed-by=/usr/share/keyrings/docker-archive-keyring.gpg] https://download.docker.com/linux/ubuntu $(lsb_release -cs) stable" | tee /etc/apt/sources.list.d/docker.list > /dev/null
apt-get update
apt-get install -y docker-ce docker-ce-cli containerd.io
systemctl start docker
systemctl enable docker

# 验证安装
docker --version
docker-compose --version
```

**2. 安装Docker Compose**：
```bash
# 下载Docker Compose
curl -L "https://github.com/docker/compose/releases/download/v2.20.0/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose

# 添加执行权限
chmod +x /usr/local/bin/docker-compose

# 创建软链接
ln -s /usr/local/bin/docker-compose /usr/bin/docker-compose

# 验证安装
docker-compose --version
```

**3. 创建项目目录**：
```bash
# 创建项目目录
mkdir -p /opt/lowcode-platform/{data,logs,config}
cd /opt/lowcode-platform

# 设置目录权限
chmod -R 755 /opt/lowcode-platform
```

#### 3.1.2 配置文件

**1. 创建Docker Compose文件**：
```bash
cat > /opt/lowcode-platform/docker-compose.yml << 'EOF'
version: '3.8'

services:
  # Nginx 反向代理
  nginx:
    image: nginx:1.24-alpine
    container_name: lowcode-nginx
    ports:
      - "80:80"
      - "443:443"
    volumes:
      - ./config/nginx.conf:/etc/nginx/nginx.conf:ro
      - ./data/ssl:/etc/nginx/ssl:ro
      - ./logs/nginx:/var/log/nginx
    depends_on:
      - frontend
      - backend
    networks:
      - lowcode-network
    restart: unless-stopped

  # 前端应用
  frontend:
    image: lowcode-platform/frontend:v1.0.0
    container_name: lowcode-frontend
    expose:
      - "8080"
    environment:
      - NODE_ENV=production
      - API_BASE_URL=http://backend:8081
    volumes:
      - ./logs/frontend:/app/logs
    networks:
      - lowcode-network
    restart: unless-stopped

  # 后端API服务
  backend:
    image: lowcode-platform/backend:v1.0.0
    container_name: lowcode-backend
    expose:
      - "8081"
    environment:
      - SPRING_PROFILES_ACTIVE=prod
      - SPRING_DATASOURCE_URL=jdbc:mysql://mysql:3306/lowcode?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
      - SPRING_DATASOURCE_USERNAME=lowcode
      - SPRING_DATASOURCE_PASSWORD=${DB_PASSWORD}
      - SPRING_REDIS_HOST=redis
      - SPRING_REDIS_PORT=6379
      - SPRING_REDIS_PASSWORD=${REDIS_PASSWORD}
      - MINIO_ENDPOINT=http://minio:9000
      - MINIO_ACCESS_KEY=${MINIO_ACCESS_KEY}
      - MINIO_SECRET_KEY=${MINIO_SECRET_KEY}
    volumes:
      - ./logs/backend:/app/logs
      - ./data/uploads:/app/uploads
    depends_on:
      - mysql
      - redis
      - minio
    networks:
      - lowcode-network
    restart: unless-stopped

  # MySQL数据库
  mysql:
    image: mysql:8.0.33
    container_name: lowcode-mysql
    environment:
      - MYSQL_ROOT_PASSWORD=${DB_ROOT_PASSWORD}
      - MYSQL_DATABASE=lowcode
      - MYSQL_USER=lowcode
      - MYSQL_PASSWORD=${DB_PASSWORD}
    volumes:
      - ./data/mysql:/var/lib/mysql
      - ./config/mysql/my.cnf:/etc/mysql/conf.d/my.cnf:ro
      - ./config/mysql/init:/docker-entrypoint-initdb.d:ro
    expose:
      - "3306"
    networks:
      - lowcode-network
    restart: unless-stopped
    command: --default-authentication-plugin=mysql_native_password --character-set-server=utf8mb4 --collation-server=utf8mb4_unicode_ci

  # Redis缓存
  redis:
    image: redis:7.0.12-alpine
    container_name: lowcode-redis
    command: redis-server /usr/local/etc/redis/redis.conf --requirepass ${REDIS_PASSWORD}
    volumes:
      - ./data/redis:/data
      - ./config/redis/redis.conf:/usr/local/etc/redis/redis.conf:ro
    expose:
      - "6379"
    networks:
      - lowcode-network
    restart: unless-stopped

  # MinIO对象存储
  minio:
    image: minio/minio:RELEASE.2023-07-21T21-12-44Z
    container_name: lowcode-minio
    command: server /data --console-address ":9001"
    environment:
      - MINIO_ROOT_USER=${MINIO_ACCESS_KEY}
      - MINIO_ROOT_PASSWORD=${MINIO_SECRET_KEY}
    volumes:
      - ./data/minio:/data
    expose:
      - "9000"
      - "9001"
    networks:
      - lowcode-network
    restart: unless-stopped

networks:
  lowcode-network:
    driver: bridge
    ipam:
      config:
        - subnet: 172.20.0.0/16
EOF
```

**2. 创建环境变量文件**：
```bash
cat > /opt/lowcode-platform/.env << 'EOF'
# 数据库配置
DB_ROOT_PASSWORD=Root@123456
DB_PASSWORD=Lowcode@123456

# Redis配置
REDIS_PASSWORD=Redis@123456

# MinIO配置
MINIO_ACCESS_KEY=minioadmin
MINIO_SECRET_KEY=minioadmin123456

# 应用配置
APP_PORT=80
APP_HTTPS_PORT=443
EOF

# 设置权限
chmod 600 /opt/lowcode-platform/.env
```

**3. 创建Nginx配置文件**：
```bash
mkdir -p /opt/lowcode-platform/config
cat > /opt/lowcode-platform/config/nginx.conf << 'EOF'
user nginx;
worker_processes auto;
error_log /var/log/nginx/error.log warn;
pid /var/run/nginx.pid;

events {
    worker_connections 4096;
    use epoll;
    multi_accept on;
}

http {
    include /etc/nginx/mime.types;
    default_type application/octet-stream;

    # 日志格式
    log_format main '$remote_addr - $remote_user [$time_local] "$request" '
                    '$status $body_bytes_sent "$http_referer" '
                    '"$http_user_agent" "$http_x_forwarded_for"';

    access_log /var/log/nginx/access.log main;

    # 性能优化
    sendfile on;
    tcp_nopush on;
    tcp_nodelay on;
    keepalive_timeout 65;
    types_hash_max_size 2048;

    # Gzip压缩
    gzip on;
    gzip_vary on;
    gzip_proxied any;
    gzip_comp_level 6;
    gzip_types text/plain text/css text/xml application/json application/javascript application/rss+xml application/atom+xml image/svg+xml;

    # 上游服务器配置
    upstream frontend {
        server frontend:8080 max_fails=3 fail_timeout=30s;
    }

    upstream backend {
        server backend:8081 max_fails=3 fail_timeout=30s;
        keepalive 32;
    }

    # HTTP服务器（重定向到HTTPS）
    server {
        listen 80;
        server_name _;
        
        # 健康检查
        location /health {
            access_log off;
            return 200 "healthy\n";
            add_header Content-Type text/plain;
        }
        
        # 重定向到HTTPS
        location / {
            return 301 https://$host$request_uri;
        }
    }

    # HTTPS服务器
    server {
        listen 443 ssl http2;
        server_name _;

        # SSL证书配置（使用自签名证书，生产环境请替换为正式证书）
        ssl_certificate /etc/nginx/ssl/server.crt;
        ssl_certificate_key /etc/nginx/ssl/server.key;
        
        # SSL优化配置
        ssl_protocols TLSv1.2 TLSv1.3;
        ssl_ciphers ECDHE-ECDSA-AES128-GCM-SHA256:ECDHE-RSA-AES128-GCM-SHA256:ECDHE-ECDSA-AES256-GCM-SHA384:ECDHE-RSA-AES256-GCM-SHA384;
        ssl_prefer_server_ciphers off;
        ssl_session_cache shared:SSL:50m;
        ssl_session_timeout 1d;
        ssl_stapling on;
        ssl_stapling_verify on;

        # 安全响应头
        add_header X-Frame-Options "SAMEORIGIN" always;
        add_header X-Content-Type-Options "nosniff" always;
        add_header X-XSS-Protection "1; mode=block" always;
        add_header Referrer-Policy "strict-origin-when-cross-origin" always;

        # 前端资源
        location / {
            proxy_pass http://frontend;
            proxy_set_header Host $host;
            proxy_set_header X-Real-IP $remote_addr;
            proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
            proxy_set_header X-Forwarded-Proto $scheme;
            
            # 缓存配置
            location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg|woff|woff2|ttf|eot)$ {
                expires 1y;
                add_header Cache-Control "public, immutable";
            }
        }

        # API代理
        location /api/ {
            proxy_pass http://backend;
            proxy_set_header Host $host;
            proxy_set_header X-Real-IP $remote_addr;
            proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
            proxy_set_header X-Forwarded-Proto $scheme;
            
            # 连接优化
            proxy_http_version 1.1;
            proxy_set_header Connection "";
            
            # 超时配置
            proxy_connect_timeout 60s;
            proxy_send_timeout 60s;
            proxy_read_timeout 60s;
            
            # 缓冲区配置
            proxy_buffering on;
            proxy_buffer_size 4k;
            proxy_buffers 8 4k;
        }

        # 健康检查
        location /health {
            access_log off;
            return 200 "healthy\n";
            add_header Content-Type text/plain;
        }

        # 错误页面
        error_page 500 502 503 504 /50x.html;
        location = /50x.html {
            root /usr/share/nginx/html;
            internal;
        }
    }
}
EOF
```

**4. 创建MySQL配置文件**：
```bash
cat > /opt/lowcode-platform/config/my.cnf << 'EOF'
[mysqld]
# 基础配置
user=mysql
pid-file=/var/run/mysqld/mysqld.pid
socket=/var/run/mysqld/mysqld.sock
port=3306
basedir=/usr
datadir=/var/lib/mysql
tmpdir=/tmp

# 字符集配置
character-set-server=utf8mb4
collation-server=utf8mb4_unicode_ci
init_connect='SET NAMES utf8mb4'

# InnoDB配置
default_storage_engine=InnoDB
innodb_buffer_pool_size=1G
innodb_log_file_size=256M
innodb_flush_log_at_trx_commit=2
innodb_flush_method=O_DIRECT

# 性能优化
max_connections=500
max_allowed_packet=64M
thread_cache_size=50
table_open_cache=4000

# 日志配置
log_error=/var/log/mysql/error.log
slow_query_log=1
slow_query_log_file=/var/log/mysql/slow.log
long_query_time=2

# 安全配置
local_infile=0
symbolic-links=0
skip-symbolic-links

[mysql]
default-character-set=utf8mb4

[client]
default-character-set=utf8mb4
port=3306
socket=/var/run/mysqld/mysqld.sock
EOF
```

**5. 创建Redis配置文件**：
```bash
cat > /opt/lowcode-platform/config/redis.conf << 'EOF'
# 基础配置
bind 0.0.0.0
port 6379
protected-mode yes
tcp-backlog 511
timeout 0
tcp-keepalive 300

# 数据持久化
save 900 1
save 300 10
save 60 10000
stop-writes-on-bgsave-error yes
rdbcompression yes
rdbchecksum yes
dbfilename dump.rdb
dir /data

# AOF持久化
appendonly yes
appendfilename "appendonly.aof"
appendfsync everysec
no-appendfsync-on-rewrite no
auto-aof-rewrite-percentage 100
auto-aof-rewrite-min-size 64mb

# 内存管理
maxmemory 1gb
maxmemory-policy allkeys-lru

# 安全配置
rename-command FLUSHDB ""
rename-command FLUSHALL ""
rename-command CONFIG ""
rename-command DEBUG ""

# 日志配置
loglevel notice
logfile ""

# 慢查询日志
slowlog-log-slower-than 10000
slowlog-max-len 128

# 客户端配置
maxclients 10000

# Lua脚本配置
lua-time-limit 5000
EOF
```

**6. 创建初始化SQL脚本**：
```bash
mkdir -p /opt/lowcode-platform/config/mysql/init
cat > /opt/lowcode-platform/config/mysql/init/01-init.sql << 'EOF'
-- 创建数据库
CREATE DATABASE IF NOT EXISTS lowcode CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 创建用户
CREATE USER IF NOT EXISTS 'lowcode'@'%' IDENTIFIED BY 'Lowcode@123456';

-- 授权
GRANT ALL PRIVILEGES ON lowcode.* TO 'lowcode'@'%';

-- 刷新权限
FLUSH PRIVILEGES;

-- 选择数据库
USE lowcode;

-- 创建租户表
CREATE TABLE IF NOT EXISTS sys_tenant (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '租户ID',
    tenant_name VARCHAR(100) NOT NULL COMMENT '租户名称',
    tenant_code VARCHAR(50) NOT NULL COMMENT '租户编码',
    contact_name VARCHAR(50) DEFAULT NULL COMMENT '联系人',
    contact_phone VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    contact_email VARCHAR(100) DEFAULT NULL COMMENT '联系邮箱',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    expire_time DATETIME DEFAULT NULL COMMENT '过期时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_tenant_code (tenant_code),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='租户表';

-- 插入默认租户
INSERT INTO sys_tenant (id, tenant_name, tenant_code, status) 
VALUES (1, '默认租户', 'default', 1) 
ON DUPLICATE KEY UPDATE tenant_name = '默认租户';
EOF
```

**7. 创建SSL证书（自签名，生产环境请使用正式证书）**：
```bash
mkdir -p /opt/lowcode-platform/data/ssl
cd /opt/lowcode-platform/data/ssl

# 生成私钥
openssl genrsa -out server.key 2048

# 生成证书签名请求
openssl req -new -key server.key -out server.csr -subj "/C=CN/ST=Beijing/L=Beijing/O=Lowcode Platform/OU=IT Department/CN=localhost"

# 生成自签名证书
openssl x509 -req -days 365 -in server.csr -signkey server.key -out server.crt

# 设置权限
chmod 600 server.key
chmod 644 server.crt

# 清理
rm server.csr

cd /opt/lowcode-platform
```

#### 3.1.3 启动服务

**1. 加载环境变量**：
```bash
cd /opt/lowcode-platform
set -a
source .env
set +a
```

**2. 拉取镜像并启动**：
```bash
# 拉取镜像（首次需要时间较长）
docker-compose pull

# 启动服务（后台运行）
docker-compose up -d

# 查看服务状态
docker-compose ps

# 查看日志
docker-compose logs -f
```

**3. 验证安装**：
```bash
# 检查所有服务是否健康
docker-compose ps

# 测试HTTP访问
curl http://localhost/health

# 测试HTTPS访问（忽略证书验证）
curl -k https://localhost/health

# 查看MySQL连接
mysql -h 127.0.0.1 -P 3306 -ulowcode -pLowcode@123456 -e "SELECT 1"

# 查看Redis连接
docker exec lowcode-redis redis-cli -a Redis@123456 ping
```

**4. 初始化数据**：
```bash
# 执行数据库初始化脚本
docker exec -i lowcode-mysql mysql -uroot -pRoot@123456 < config/mysql/init/01-init.sql

# 验证初始化结果
docker exec lowcode-mysql mysql -ulowcode -pLowcode@123456 -e "SHOW TABLES;" lowcode
```

#### 3.1.4 访问系统

**访问地址**：
- Web界面：http://localhost 或 https://localhost
- 管理后台：http://localhost/admin
- API文档：http://localhost/api/doc

**默认账号**：
- 管理员账号：admin
- 默认密码：Admin@123456

**首次登录后请立即修改默认密码！**

---

由于篇幅限制，部署手册的完整内容到此为止。完整的手册还应包括：
- 3.2 高可用集群部署
- 3.3 Kubernetes部署
- 4. 配置指南（详细配置说明）
- 5. 运维管理（日常运维操作）
- 6. 故障排查（常见问题解决）

需要我继续补充完整吗？
