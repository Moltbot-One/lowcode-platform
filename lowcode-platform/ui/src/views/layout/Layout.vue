<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAppStore } from '@/stores/app'
import { useUserStore } from '@/stores/user'
import {
  Fold,
  Expand,
  Odometer,
  Grid,
  Coin,
  Document,
  Share,
  DataAnalysis,
  Setting,
  User,
  UserFilled,
  Menu as MenuIcon,
  OfficeBuilding,
  ArrowDown,
  SwitchButton,
  Close,
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const appStore = useAppStore()
const userStore = useUserStore()

const isCollapse = computed(() => appStore.collapse)

const sidebarWidth = computed(() => (isCollapse.value ? '64px' : '220px'))

const breadcrumbItems = computed(() => {
  const items: { title: string; path?: string }[] = []
  const matched = route.matched.filter((item) => item.meta?.title)
  matched.forEach((item) => {
    items.push({ title: item.meta.title as string, path: item.path })
  })
  return items
})

const menuList = [
  { index: '/dashboard', icon: Odometer, title: '工作台' },
  { index: '/applications', icon: Grid, title: '应用管理' },
  { index: '/data-models', icon: Coin, title: '数据模型' },
  { index: '/form-designer', icon: Document, title: '表单设计' },
  { index: '/process-designer', icon: Share, title: '流程设计' },
  { index: '/reports', icon: DataAnalysis, title: '报表中心' },
  {
    index: '/system',
    icon: Setting,
    title: '系统管理',
    children: [
      { index: '/system/users', icon: User, title: '用户管理' },
      { index: '/system/roles', icon: UserFilled, title: '角色管理' },
      { index: '/system/menus', icon: MenuIcon, title: '菜单管理' },
      { index: '/system/tenants', icon: OfficeBuilding, title: '租户管理' },
    ],
  },
]

const openedTags = ref([
  { title: '工作台', path: '/dashboard', closable: false },
])

function handleMenuSelect(index: string) {
  router.push(index)
  const existing = openedTags.value.find((t) => t.path === index)
  if (!existing) {
    const menuItem = findMenuItem(menuList, index)
    if (menuItem) {
      openedTags.value.push({
        title: menuItem.title,
        path: index,
        closable: true,
      })
    }
  }
}

function findMenuItem(menus: typeof menuList, index: string): { title: string } | null {
  for (const menu of menus) {
    if (menu.index === index) return menu
    if ('children' in menu && menu.children) {
      const found = findMenuItem(menu.children as typeof menuList, index)
      if (found) return found
    }
  }
  return null
}

function closeTag(index: number) {
  const tag = openedTags.value[index]
  openedTags.value.splice(index, 1)
  if (route.path === tag.path) {
    const last = openedTags.value[openedTags.value.length - 1]
    if (last) router.push(last.path)
  }
}

function clickTag(tag: { path: string }) {
  router.push(tag.path)
}

async function handleLogout(command: string) {
  if (command === 'logout') {
    await userStore.logout()
  }
}
</script>

<template>
  <div class="layout-container">
    <div class="sidebar" :style="{ width: sidebarWidth }">
      <div class="sidebar-logo">
        <transition name="fade" mode="out-in">
          <span v-if="!isCollapse" class="logo-text">智建云擎</span>
          <span v-else class="logo-text-mini">云</span>
        </transition>
      </div>
      <el-scrollbar>
        <el-menu
          :default-active="route.path"
          :collapse="isCollapse"
          :collapse-transition="false"
          background-color="#1d1e1f"
          text-color="#bfcbd9"
          active-text-color="#409eff"
          @select="handleMenuSelect"
        >
          <template v-for="menu in menuList" :key="menu.index">
            <el-sub-menu
              v-if="'children' in menu && menu.children"
              :index="menu.index"
            >
              <template #title>
                <el-icon><component :is="menu.icon" /></el-icon>
                <span>{{ menu.title }}</span>
              </template>
              <el-menu-item
                v-for="child in menu.children"
                :key="child.index"
                :index="child.index"
              >
                <el-icon><component :is="child.icon" /></el-icon>
                <span>{{ child.title }}</span>
              </el-menu-item>
            </el-sub-menu>
            <el-menu-item v-else :index="menu.index">
              <el-icon><component :is="menu.icon" /></el-icon>
              <span>{{ menu.title }}</span>
            </el-menu-item>
          </template>
        </el-menu>
      </el-scrollbar>
    </div>

    <div class="main-container" :style="{ marginLeft: sidebarWidth }">
      <div class="header">
        <div class="header-left">
          <el-icon
            class="collapse-btn"
            @click="appStore.toggleSidebar"
          >
            <component :is="isCollapse ? Expand : Fold" />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item
              v-for="item in breadcrumbItems"
              :key="item.title"
            >
              {{ item.title }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown trigger="click" @command="handleLogout">
            <div class="user-info">
              <el-avatar :size="32" class="user-avatar">
                {{ userStore.userInfo?.nickname?.charAt(0) || 'U' }}
              </el-avatar>
              <span class="user-name">{{ userStore.userInfo?.nickname || '用户' }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item>
                  <el-icon><User /></el-icon>个人中心
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>

      <div class="tags-bar">
        <el-scrollbar>
          <div class="tags-wrapper">
            <div
              v-for="(tag, index) in openedTags"
              :key="tag.path"
              class="tag-item"
              :class="{ active: route.path === tag.path }"
              @click="clickTag(tag)"
            >
              <span>{{ tag.title }}</span>
              <el-icon
                v-if="tag.closable"
                class="tag-close"
                @click.stop="closeTag(index)"
              >
                <Close />
              </el-icon>
            </div>
          </div>
        </el-scrollbar>
      </div>

      <div class="app-main">
        <router-view v-slot="{ Component }">
          <transition name="slide-right" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </div>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.layout-container {
  width: 100%;
  height: 100vh;
  overflow: hidden;
}

.sidebar {
  position: fixed;
  top: 0;
  left: 0;
  height: 100vh;
  background-color: #1d1e1f;
  transition: width 0.3s;
  z-index: 1001;
  overflow: hidden;
  display: flex;
  flex-direction: column;

  .sidebar-logo {
    height: 56px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: #141414;
    border-bottom: 1px solid rgba(255, 255, 255, 0.05);

    .logo-text {
      font-size: 18px;
      font-weight: 700;
      color: #fff;
      letter-spacing: 3px;
      white-space: nowrap;
    }

    .logo-text-mini {
      font-size: 20px;
      font-weight: 700;
      color: #409eff;
    }
  }

  :deep(.el-menu) {
    border-right: none;
  }

  :deep(.el-sub-menu__title:hover),
  :deep(.el-menu-item:hover) {
    background-color: rgba(255, 255, 255, 0.05) !important;
  }

  :deep(.el-menu-item.is-active) {
    background-color: rgba(64, 158, 255, 0.1) !important;
  }
}

.main-container {
  min-height: 100vh;
  transition: margin-left 0.3s;
  display: flex;
  flex-direction: column;
  background: #f0f2f5;
}

.header {
  height: 56px;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  z-index: 10;

  .header-left {
    display: flex;
    align-items: center;
    gap: 16px;
  }

  .header-right {
    display: flex;
    align-items: center;
  }

  .collapse-btn {
    font-size: 20px;
    cursor: pointer;
    color: #606266;
    transition: color 0.3s;

    &:hover {
      color: #409eff;
    }
  }
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 6px;
  transition: background 0.3s;

  &:hover {
    background: #f5f7fa;
  }

  .user-avatar {
    background: linear-gradient(135deg, #409eff, #67c23a);
    color: #fff;
    font-size: 14px;
  }

  .user-name {
    font-size: 14px;
    color: #303133;
  }
}

.tags-bar {
  height: 36px;
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
  padding: 0 10px;
  display: flex;
  align-items: center;

  .tags-wrapper {
    display: flex;
    gap: 6px;
    white-space: nowrap;
  }

  .tag-item {
    display: inline-flex;
    align-items: center;
    gap: 4px;
    padding: 2px 10px;
    font-size: 12px;
    border: 1px solid #d9d9d9;
    border-radius: 3px;
    cursor: pointer;
    transition: all 0.2s;
    color: #606266;
    background: #fff;

    &.active {
      color: #409eff;
      border-color: #409eff;
      background: #ecf5ff;
    }

    &:hover {
      color: #409eff;
    }

    .tag-close {
      font-size: 12px;
      border-radius: 50%;
      transition: all 0.2s;

      &:hover {
        background: #409eff;
        color: #fff;
      }
    }
  }
}

.app-main {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
}
</style>
