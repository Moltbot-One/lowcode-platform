import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'
import { getToken } from '@/utils'
import { useUserStore } from '@/stores/user'

NProgress.configure({ showSpinner: false })

const Layout = () => import('@/views/layout/Layout.vue')

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/LoginView.vue'),
    meta: { title: '登录', hidden: true },
  },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/DashboardView.vue'),
        meta: { title: '工作台', icon: 'Odometer' },
      },
      {
        path: 'applications',
        name: 'ApplicationList',
        component: () => import('@/views/application/ApplicationList.vue'),
        meta: { title: '应用管理', icon: 'Grid' },
      },
      {
        path: 'applications/:id/designer',
        name: 'AppDesigner',
        component: () => import('@/views/application/AppDesigner.vue'),
        meta: { title: '应用设计器', icon: 'Edit', hidden: true },
      },
      {
        path: 'data-models',
        name: 'DataModelList',
        component: () => import('@/views/datamodel/DataModelList.vue'),
        meta: { title: '数据模型', icon: 'Coin' },
      },
      {
        path: 'form-designer',
        name: 'FormDesigner',
        component: () => import('@/views/formdesigner/FormDesigner.vue'),
        meta: { title: '表单设计', icon: 'Document' },
      },
      {
        path: 'process-designer',
        name: 'ProcessDesigner',
        component: () => import('@/views/process/ProcessDesigner.vue'),
        meta: { title: '流程设计', icon: 'Share' },
      },
      {
        path: 'reports',
        name: 'ReportCenter',
        component: () => import('@/views/report/ReportCenter.vue'),
        meta: { title: '报表中心', icon: 'DataAnalysis' },
      },
      {
        path: 'system',
        name: 'System',
        redirect: '/system/users',
        meta: { title: '系统管理', icon: 'Setting' },
        children: [
          {
            path: 'users',
            name: 'UserManagement',
            component: () => import('@/views/system/UserManagement.vue'),
            meta: { title: '用户管理', icon: 'User' },
          },
          {
            path: 'roles',
            name: 'RoleManagement',
            component: () => import('@/views/system/RoleManagement.vue'),
            meta: { title: '角色管理', icon: 'UserFilled' },
          },
          {
            path: 'menus',
            name: 'MenuManagement',
            component: () => import('@/views/system/MenuManagement.vue'),
            meta: { title: '菜单管理', icon: 'Menu' },
          },
          {
            path: 'tenants',
            name: 'TenantManagement',
            component: () => import('@/views/system/TenantManagement.vue'),
            meta: { title: '租户管理', icon: 'OfficeBuilding' },
          },
        ],
      },
    ],
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

const whiteList = ['/login']

router.beforeEach(async (to, _from, next) => {
  NProgress.start()
  document.title = `${to.meta.title || ''} - 智建云擎`

  const token = getToken()

  if (token) {
    if (to.path === '/login') {
      next({ path: '/' })
    } else {
      const userStore = useUserStore()
      if (userStore.userInfo) {
        next()
      } else {
        try {
          await userStore.getUserInfo()
          next()
        } catch {
          userStore.logout()
          next(`/login?redirect=${to.path}`)
        }
      }
    }
  } else {
    if (whiteList.includes(to.path)) {
      next()
    } else {
      next(`/login?redirect=${to.path}`)
    }
  }
})

router.afterEach(() => {
  NProgress.done()
})

export default router
