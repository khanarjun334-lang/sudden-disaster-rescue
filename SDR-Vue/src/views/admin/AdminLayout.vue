<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import { useNotificationsStore } from '@/stores/notifications'
import type { NotificationItem } from '@/stores/notifications'
import { Bell } from '@element-plus/icons-vue'
import { DataBoard, User, MapLocation, Edit, UserFilled, List, Promotion, Document, Setting, Message, Fold, Expand, Link } from '@element-plus/icons-vue'

const router = useRouter()
const auth = useAuthStore()
const noti = useNotificationsStore()

const collapsed = ref(false)
function toggleAside() { collapsed.value = !collapsed.value }
async function go(path: string) { router.push(path) }
async function doLogout() {
  try { await auth.logout(); ElMessage.success('已退出登录') } catch {}
  router.replace('/login')
}

const viewerOpen = ref(false)
const selected = ref<NotificationItem | null>(null)
function openViewer(n: NotificationItem) { selected.value = n; viewerOpen.value = true; noti.markRead(n.id) }

onMounted(() => { noti.preload(); noti.connect() })
</script>

<template>
  <el-container class="admin-layout">
    <el-aside :width="collapsed ? '64px' : '220px'" class="aside">
      <div class="brand">
        <span class="brand-text" v-show="!collapsed">灾害救援后台</span>
        <el-button class="collapse-btn" link @click="toggleAside">
          <el-icon><Fold v-if="!collapsed" /><Expand v-else /></el-icon>
        </el-button>
      </div>
      <el-menu :default-active="$route.path" class="menu" router :collapse="collapsed">
        <el-menu-item index="/admin/dashboard" @click="go('/admin/dashboard')">
          <el-icon><DataBoard /></el-icon>
          <template #title>仪表盘</template>
        </el-menu-item>
        <el-menu-item index="/admin/users" @click="go('/admin/users')">
          <el-icon><User /></el-icon>
          <template #title>用户管理</template>
        </el-menu-item>
        <el-menu-item index="/admin/events" @click="go('/admin/events')">
          <el-icon><MapLocation /></el-icon>
          <template #title>灾情详情</template>
        </el-menu-item>
        <el-menu-item index="/admin/reports" @click="go('/admin/reports')">
          <el-icon><Edit /></el-icon>
          <template #title>灾情上报</template>
        </el-menu-item>
        <el-menu-item index="/admin/teams" @click="go('/admin/teams')">
          <el-icon><UserFilled /></el-icon>
          <template #title>队伍管理</template>
        </el-menu-item>
        <el-menu-item index="/admin/tasks" @click="go('/admin/tasks')">
          <el-icon><List /></el-icon>
          <template #title>任务管理</template>
        </el-menu-item>
        <el-menu-item index="/admin/commands" @click="go('/admin/commands')">
          <el-icon><Promotion /></el-icon>
          <template #title>指令管理</template>
        </el-menu-item>
        <el-menu-item index="/admin/templates" @click="go('/admin/templates')">
          <el-icon><Document /></el-icon>
          <template #title>通知模板</template>
        </el-menu-item>
        <el-menu-item index="/admin/strategies" @click="go('/admin/strategies')">
          <el-icon><Setting /></el-icon>
          <template #title>推送策略</template>
        </el-menu-item>
        <el-menu-item index="/admin/messages" @click="go('/admin/messages')">
          <el-icon><Message /></el-icon>
          <template #title>通知记录</template>
        </el-menu-item>
        <el-menu-item index="/admin/oauth-accounts" @click="go('/admin/oauth-accounts')">
          <el-icon><Link /></el-icon>
          <template #title>OAuth账户</template>
        </el-menu-item>
        <el-menu-item index="/admin/event-report-map" @click="go('/admin/event-report-map')">
          <el-icon><Document /></el-icon>
          <template #title>事件-上报映射</template>
        </el-menu-item>
        <el-menu-item index="/admin/task-assignments" @click="go('/admin/task-assignments')">
          <el-icon><List /></el-icon>
          <template #title>任务指派</template>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <div class="title">管理员主页</div>
        <div class="spacer" />
        <div class="user-actions">
          <el-dropdown v-model:visible="noti.panelOpen" trigger="click">
            <span class="el-dropdown-link">
              <el-badge :value="noti.unreadCount" :hidden="noti.unreadCount===0">
                <el-button link><el-icon><Bell /></el-icon></el-button>
              </el-badge>
            </span>
            <template #dropdown>
              <el-dropdown-menu class="noti-menu">
                <el-dropdown-item v-if="!noti.items.length">暂无通知</el-dropdown-item>
                <el-dropdown-item v-for="n in noti.items" :key="n.id" @click="openViewer(n)">
                  <div class="noti-item">
                    <div class="noti-title">{{ n.title }}</div>
                  </div>
                </el-dropdown-item>
                <el-dropdown-item divided @click="noti.markAllRead()">全部已读</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <span class="role">角色：管理员</span>
          <el-button size="small" @click="doLogout">退出</el-button>
        </div>
      </el-header>
      <el-main class="main">
        <router-view />
        <el-dialog v-model="viewerOpen" :title="selected ? selected.title : '通知详情'" width="520px">
          <div class="noti-dialog-content">
            <div class="noti-dialog-title">{{ selected ? selected.title : '' }}</div>
            <div class="noti-dialog-body">{{ selected ? selected.content : '' }}</div>
            <div class="noti-dialog-meta">
              <span>{{ selected && selected.channel ? selected.channel : '' }}</span>
              <span v-if="selected && selected.sent_at">{{ selected.sent_at }}</span>
            </div>
          </div>
          <template #footer>
            <el-button type="primary" @click="viewerOpen = false">知道了</el-button>
          </template>
        </el-dialog>
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
.admin-layout { height: 100vh; --admin-bar-height: 56px; }
.aside { background: #ffffff; border-right: 1px solid #eee; padding: 0; }
.brand { font-weight: 600; height: var(--admin-bar-height); display: flex; align-items: center; justify-content: center; padding: 0 12px; border-bottom: 1px solid #eee; position: relative; }
.brand-text { white-space: nowrap; }
.collapse-btn { position: absolute; right: 12px; top: 50%; transform: translateY(-50%); }
.menu { border-right: none; background: #f7f9fc; }
/* 菜单项居中与高亮 */
:deep(.el-menu-item) { display: flex; align-items: center; justify-content: center; gap: 8px; }
:deep(.el-menu-item .el-icon) { margin: 0; }
:deep(.el-menu-item.is-active) { background-color: #eaf2ff; color: #409EFF; }
.header { display: flex; align-items: center; padding: 0 16px; border-bottom: 1px solid #eee; height: var(--admin-bar-height); --el-header-height: var(--admin-bar-height); background: #f7f9fc; }
.title { font-size: 16px; font-weight: 600; margin-left: 2%;}
.spacer { flex: 1; }
.user-actions { display: flex; align-items: center; gap: 12px; margin-right: 2%;}
.noti-menu { width: 320px; max-height: 400px; overflow: auto; }
.noti-item { display: flex; flex-direction: column; }
.noti-title { font-weight: 600; }
.noti-dialog-content { display: flex; flex-direction: column; gap: 8px; }
.noti-dialog-title { font-weight: 600; font-size: 16px; }
.noti-dialog-body { color: #333; line-height: 1.6; white-space: pre-wrap; word-break: break-word; }
.noti-dialog-meta { color: #666; display: flex; gap: 12px; font-size: 12px; }
.main { padding: 0; }
/* 移除 Element Plus 默认的容器内边距 */
:deep(.el-aside), :deep(.el-header), :deep(.el-main) { padding: 0 !important; }
</style>
