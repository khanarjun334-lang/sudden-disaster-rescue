import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const AdminLayout = () => import('@/views/admin/AdminLayout.vue')
const Dashboard = () => import('@/views/admin/Dashboard.vue')
const UserPage = () => import('@/views/admin/Users.vue')
const DisasterEvents = () => import('@/views/admin/DisasterEvents.vue')
const DisasterReports = () => import('@/views/admin/DisasterReports.vue')
const Teams = () => import('@/views/admin/Teams.vue')
const Tasks = () => import('@/views/admin/Tasks.vue')
const Commands = () => import('@/views/admin/Commands.vue')
const NotificationTemplates = () => import('@/views/admin/NotificationTemplates.vue')
const PushStrategies = () => import('@/views/admin/PushStrategies.vue')
const MessageRecords = () => import('@/views/admin/MessageRecords.vue')
const OAuthAccounts = () => import('@/views/admin/OAuthAccounts.vue')
const EventReportMap = () => import('@/views/admin/EventReportMap.vue')
const EventDetail = () => import('@/views/admin/EventDetailMap.vue')
const TaskAssignments = () => import('@/views/admin/TaskAssignments.vue')
const VolunteerApplications = () => import('@/views/admin/VolunteerApplications.vue')
const AdminLogin = () => import('@/modules/auth/AdminLogin.vue')
const Forbidden = () => import('@/modules/common/Forbidden.vue')

const routes: RouteRecordRaw[] = [
  { path: '/', redirect: '/admin/dashboard' },
  { path: '/login', name: 'Login', component: AdminLogin },
  { path: '/403', name: 'Forbidden', component: Forbidden },
  {
    path: '/admin',
    name: 'Admin',
    component: AdminLayout,
    meta: { requiresAdmin: true },
    children: [
      { path: 'dashboard', name: 'Dashboard', component: Dashboard },
      { path: 'users', name: 'Users', component: UserPage },
      { path: 'events', name: 'DisasterEvents', component: DisasterEvents },
      { path: 'reports', name: 'DisasterReports', component: DisasterReports },
      { path: 'teams', name: 'Teams', component: Teams },
      { path: 'tasks', name: 'Tasks', component: Tasks },
      { path: 'commands', name: 'Commands', component: Commands },
      { path: 'templates', name: 'NotificationTemplates', component: NotificationTemplates },
      { path: 'strategies', name: 'PushStrategies', component: PushStrategies },
      { path: 'messages', name: 'MessageRecords', component: MessageRecords },
      { path: 'oauth-accounts', name: 'OAuthAccounts', component: OAuthAccounts },
      { path: 'event-report-map', name: 'EventReportMap', component: EventReportMap },
      { path: 'event-detail/:id', name: 'EventDetail', component: EventDetail },
      { path: 'task-assignments', name: 'TaskAssignments', component: TaskAssignments },
      { path: 'volunteer-applications', name: 'VolunteerApplications', component: VolunteerApplications }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to) => {
  const auth = useAuthStore()
  if (to.meta?.requiresAdmin) {
    // 未登录先转登录
    if (!auth.isAuthenticated) return { path: '/login', query: { redirect: to.fullPath } }
    // 已登录但未拉取用户信息时获取（基于 userId 持久化恢复）
    if (!auth.user) {
      try {
        await auth.fetchMeIfPossible()
        if (!auth.user) return { path: '/login', query: { redirect: to.fullPath } }
      } catch { return { path: '/login', query: { redirect: to.fullPath } } }
    }
    // 非管理员禁止访问
    if (!auth.isAdmin) return { path: '/403' }
  }
})

export default router
