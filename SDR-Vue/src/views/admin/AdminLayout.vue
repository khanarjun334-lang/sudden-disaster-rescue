<script setup lang="ts">
import { ref, onMounted, computed, watch, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import { useNotificationsStore } from '@/stores/notifications'
import type { NotificationItem } from '@/stores/notifications'
import { Bell } from '@element-plus/icons-vue'
import { DataBoard, User, MapLocation, Edit, UserFilled, List, Promotion, Document, Setting, Message, Fold, Expand, Link, ArrowDown, Delete } from '@element-plus/icons-vue'
import { changePassword, sendSmsCode, sendEmailCode, rebindPhone, resetPasswordBySms, bindPhone } from '@/api/authService'
import { uploadUserAvatar, updateUser } from '@/api/userService'
import type { UploadRequestOptions } from 'element-plus'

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
async function deleteNotification(n: NotificationItem) {
  try {
    await ElMessageBox.confirm('确定删除该通知吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }
  try {
    await noti.softDelete(n.id)
    ElMessage.success('已删除')
  } catch {}
}

const profileOpen = ref(false)
const profileEdit = ref(false)
const editModel = ref({ nickname: '', email: '', phone: '' })
const emailCode = ref('')
const emailSending = ref(false)
const emailCooldown = ref(0)
let emailTimer: any = null
const avatarSrc = computed(() => {
  const u: any = auth.user
  const p: string = (u?.avatar ?? u?.avatarUrl ?? '') as string
  if (!p) return ''
  if (/^https?:\/\//.test(p)) return p
  const rel = p.startsWith('/') ? p : `/${p}`
  return `/api/files/view${rel}`
})
const avatarKey = computed(() => avatarSrc.value || 'none')
const avatarBlobSrc = ref('')
let avatarObjUrl: string | null = null
async function refreshAvatar() {
  const src = avatarSrc.value
  avatarBlobSrc.value = ''
  if (!src) return
  try {
    const res = await fetch(src, { credentials: 'include', cache: 'no-store' })
    if (!res.ok) { avatarBlobSrc.value = src; return }
    const blob = await res.blob()
    if (avatarObjUrl) { try { URL.revokeObjectURL(avatarObjUrl) } catch {} }
    if (blob && (blob.type || '').startsWith('image/')) {
      avatarObjUrl = URL.createObjectURL(blob)
      avatarBlobSrc.value = avatarObjUrl
    } else {
      avatarBlobSrc.value = src
    }
  } catch {
    avatarBlobSrc.value = src
  }
}
watch(avatarSrc, () => { refreshAvatar() }, { immediate: true })
onUnmounted(() => { if (avatarObjUrl) { try { URL.revokeObjectURL(avatarObjUrl) } catch {} } })
const phoneOldCode = ref('')
const phoneNewCode = ref('')
const phoneOldSending = ref(false)
const phoneNewSending = ref(false)
const phoneOldCooldown = ref(0)
const phoneNewCooldown = ref(0)
let phoneOldTimer: any = null
let phoneNewTimer: any = null
async function sendEmailBindCode(){
  if (!editModel.value.email) { ElMessage.error('请输入邮箱'); return }
  emailSending.value = true
  try{
    const resp:any = await sendEmailCode(editModel.value.email)
    if (resp?.code === 503) { ElMessage.info('邮箱验证码服务未启用，流程已预留') }
    else {
      ElMessage.success('验证码已发送')
      emailCooldown.value = 60
      if (emailTimer) { try { clearInterval(emailTimer) } catch {} }
      emailTimer = setInterval(() => {
        if (emailCooldown.value <= 1) {
          emailCooldown.value = 0
          try { clearInterval(emailTimer) } catch {}
          emailTimer = null
        } else {
          emailCooldown.value = emailCooldown.value - 1
        }
      }, 1000)
    }
  }catch(e:any){ ElMessage.error(e?.message || '发送失败') } finally { emailSending.value=false }
}
function startEditProfile(){
  profileEdit.value = true
  editModel.value = {
    nickname: auth.user?.nickname || '',
    email: auth.user?.email || '',
    phone: auth.user?.phone || ''
  }
}
async function saveProfile(){
  if (!auth.user?.id) return
  const payload: any = {}
  payload.nickname = editModel.value.nickname
  if ((editModel.value.email||'') !== (auth.user?.email||'')) {
    if (!emailCode.value) { ElMessage.error('请输入邮箱验证码'); return }
    payload.email = editModel.value.email
  }
  if ((editModel.value.phone||'') !== (auth.user?.phone||'')) {
    const isBound = !!(auth.user?.phone || '')
    if (isBound) {
      if (!phoneOldCode.value || !phoneNewCode.value) { ElMessage.error('请填写旧/新手机号验证码'); return }
      try { await rebindPhone(phoneOldCode.value, phoneNewCode.value, editModel.value.phone, '86', '86'); await auth.fetchMeIfPossible() } catch(e:any) { ElMessage.error(e?.message||'更换手机号失败'); return }
    } else {
      if (!phoneNewCode.value) { ElMessage.error('请输入手机号验证码'); return }
      try { await bindPhone('86', editModel.value.phone, phoneNewCode.value); await auth.fetchMeIfPossible() } catch(e:any) { ElMessage.error(e?.message||'绑定手机号失败'); return }
    }
  }
  const updated = await updateUser(auth.user.id, payload)
  auth.user = { ...updated }
  profileEdit.value = false
  ElMessage.success('资料已更新')
}
const avatarUploading = ref(false)
async function doUploadAvatar(o: UploadRequestOptions){
  if (!auth.user?.id) return
  avatarUploading.value = true
  try{
    const url = await uploadUserAvatar(auth.user.id, o.file as File)
    auth.user = { ...(auth.user as any), avatar: url }
    ElMessage.success('头像已更新')
  }catch(e:any){
    ElMessage.error(e?.message || '上传失败')
  }finally{ avatarUploading.value = false }
}
const passwordOpen = ref(false)
const pwdLoading = ref(false)
const passwordForm = ref({ old: '', new1: '', new2: '' })
const pwdTab = ref<'byOld'|'bySms'>('byOld')
const smsPhone = ref('')
const smsCode = ref('')
const smsSending = ref(false)
async function sendPwdSms(){
  if (!smsPhone.value) { ElMessage.error('请输入手机号'); return }
  smsSending.value = true
  try{
    const resp:any = await sendSmsCode(smsPhone.value, '86', 'login')
    if (resp?.code === 503) {
      ElMessage.info('短信功能未启用，已预留流程')
    } else {
      ElMessage.success('验证码已发送')
    }
  }catch(e:any){ ElMessage.error(e?.message || '发送失败') } finally { smsSending.value=false }
}

async function submitChangePassword() {
  if (!passwordForm.value.old || !passwordForm.value.new1 || !passwordForm.value.new2) {
    ElMessage.error('请填写完整密码信息')
    return
  }
  if (passwordForm.value.new1 !== passwordForm.value.new2) {
    ElMessage.error('两次输入的新密码不一致')
    return
  }
  pwdLoading.value = true
  try {
    if (pwdTab.value==='byOld') {
      await changePassword(passwordForm.value.old, passwordForm.value.new1)
    } else {
      if (!smsPhone.value || !smsCode.value) { ElMessage.error('请填写手机号与短信验证码'); pwdLoading.value=false; return }
      await resetPasswordBySms('86', smsPhone.value, smsCode.value, passwordForm.value.new1)
    }
    ElMessage.success('密码已更新')
    passwordOpen.value = false
    passwordForm.value = { old: '', new1: '', new2: '' }
  } catch (e: any) {
    ElMessage.error(e?.message || '修改密码失败')
  } finally {
    pwdLoading.value = false
  }
}

async function sendPhoneOldCode(){
  const phoneFull = auth.user?.phone || ''
  const phoneLocal = phoneFull.startsWith('86') ? phoneFull.slice(2) : phoneFull
  if (!phoneLocal) { ElMessage.error('旧手机号为空'); return }
  phoneOldSending.value=true
  try{
    const resp:any = await sendSmsCode(phoneLocal, '86', 'rebind')
    if (resp?.code===503) {
      ElMessage.info('短信未启用，流程预留')
    } else if (resp?.code===429) {
      ElMessage.warning('发送频繁，请稍候再试')
      phoneOldCooldown.value = 60
      if (phoneOldTimer) { try { clearInterval(phoneOldTimer) } catch {} }
      phoneOldTimer = setInterval(() => {
        if (phoneOldCooldown.value <= 1) {
          phoneOldCooldown.value = 0
          try { clearInterval(phoneOldTimer) } catch {}
          phoneOldTimer = null
        } else {
          phoneOldCooldown.value = phoneOldCooldown.value - 1
        }
      }, 1000)
    } else {
      ElMessage.success('验证码已发送')
      phoneOldCooldown.value = 60
      if (phoneOldTimer) { try { clearInterval(phoneOldTimer) } catch {} }
      phoneOldTimer = setInterval(() => {
        if (phoneOldCooldown.value <= 1) {
          phoneOldCooldown.value = 0
          try { clearInterval(phoneOldTimer) } catch {}
          phoneOldTimer = null
        } else {
          phoneOldCooldown.value = phoneOldCooldown.value - 1
        }
      }, 1000)
    }
  }catch(e:any){ ElMessage.error(e?.message||'发送失败') } finally { phoneOldSending.value=false }
}
async function sendPhoneNewCode(){
  if (!editModel.value.phone) { ElMessage.error('请输入新手机号'); return }
  phoneNewSending.value=true
  try{
    const resp:any = await sendSmsCode(editModel.value.phone, '86', 'rebind')
    if (resp?.code===503) {
      ElMessage.info('短信未启用，流程预留')
    } else if (resp?.code===429) {
      ElMessage.warning('发送频繁，请稍候再试')
      phoneNewCooldown.value = 60
      if (phoneNewTimer) { try { clearInterval(phoneNewTimer) } catch {} }
      phoneNewTimer = setInterval(() => {
        if (phoneNewCooldown.value <= 1) {
          phoneNewCooldown.value = 0
          try { clearInterval(phoneNewTimer) } catch {}
          phoneNewTimer = null
        } else {
          phoneNewCooldown.value = phoneNewCooldown.value - 1
        }
      }, 1000)
    } else {
      ElMessage.success('验证码已发送')
      phoneNewCooldown.value = 60
      if (phoneNewTimer) { try { clearInterval(phoneNewTimer) } catch {} }
      phoneNewTimer = setInterval(() => {
        if (phoneNewCooldown.value <= 1) {
          phoneNewCooldown.value = 0
          try { clearInterval(phoneNewTimer) } catch {}
          phoneNewTimer = null
        } else {
          phoneNewCooldown.value = phoneNewCooldown.value - 1
        }
      }, 1000)
    }
  }catch(e:any){ ElMessage.error(e?.message||'发送失败') } finally { phoneNewSending.value=false }
}

onMounted(() => { noti.preload(); noti.connect(); auth.fetchMeIfPossible() })
onUnmounted(() => {
  if (emailTimer) { try { clearInterval(emailTimer) } catch {} }
  if (phoneOldTimer) { try { clearInterval(phoneOldTimer) } catch {} }
  if (phoneNewTimer) { try { clearInterval(phoneNewTimer) } catch {} }
})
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
        <el-menu-item index="/admin/volunteer-applications" @click="go('/admin/volunteer-applications')">
          <el-icon><Document /></el-icon>
          <template #title>志愿者申请</template>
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
                    <div class="noti-title" :style="{ fontWeight: n.read ? 'normal' : '600' }">{{ n.title }}</div>
                    <el-button link type="danger" @click.stop="deleteNotification(n)">
                      <el-icon><Delete /></el-icon>
                    </el-button>
                  </div>
                </el-dropdown-item>
                <el-dropdown-item divided @click="noti.markAllRead()">全部已读</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <span class="role">角色：管理员</span>
          <el-dropdown trigger="click">
            <div class="user-entry">
              <el-avatar :size="28" :src="avatarBlobSrc || avatarSrc" :key="avatarKey">
                {{ (auth.user?.nickname || auth.user?.username || 'U').slice(0,1).toUpperCase() }}
              </el-avatar>
              <span class="user-name">{{ auth.user?.nickname || auth.user?.username || '未登录' }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="profileOpen = true">用户信息</el-dropdown-item>
                <el-dropdown-item @click="passwordOpen = true">修改密码</el-dropdown-item>
                <el-dropdown-item divided @click="doLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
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

        <el-dialog v-model="profileOpen" :title="profileEdit?'编辑资料':'用户信息'" width="620px">
          <div class="profile-wrap">
            <div class="profile-left">
              <el-avatar :size="64" :src="avatarBlobSrc || avatarSrc" :key="avatarKey">
                {{ (auth.user?.nickname || auth.user?.username || 'U').slice(0,1).toUpperCase() }}
              </el-avatar>
              <el-upload :show-file-list="false" :http-request="doUploadAvatar" accept="image/*">
                <el-button size="small" :loading="avatarUploading">更换头像</el-button>
              </el-upload>
            </div>
            <div class="profile-right" v-if="!profileEdit">
              <div class="profile-row"><span>用户名</span><b>{{ auth.user?.username || '-' }}</b></div>
              <div class="profile-row"><span>昵称</span><b>{{ auth.user?.nickname || '-' }}</b></div>
              <div class="profile-row"><span>手机号</span><b>{{ auth.user?.phone || '-' }}</b></div>
              <div class="profile-row"><span>邮箱</span><b>{{ auth.user?.email || '-' }}</b></div>
              <div class="profile-row"><span>角色</span><b>{{ (auth.user as any)?.user_type || '管理员' }}</b></div>
            </div>
            <div class="profile-right" v-else>
              <el-form label-width="72px" style="width:100%">
                <el-form-item label="昵称">
                  <el-input v-model="editModel.nickname" />
                </el-form-item>
                <el-form-item label="邮箱">
                  <div style="display:flex;gap:8px;align-items:center;width:100%">
                    <el-input v-model="editModel.email" />
                    <el-input v-model="emailCode" placeholder="验证码" style="max-width:160px;" />
                    <el-button :loading="emailSending" :disabled="emailSending || emailCooldown>0" @click="sendEmailBindCode">{{ emailCooldown>0 ? `重新发送(${emailCooldown}s)` : '发送验证码' }}</el-button>
                  </div>
                </el-form-item>
                <el-form-item v-if="auth.user?.phone" label="旧手机号">
                  <div style="display:flex;gap:8px;align-items:center;width:100%">
                    <el-input :model-value="auth.user?.phone || ''" disabled />
                    <el-input v-model="phoneOldCode" placeholder="验证码" style="max-width:160px;" />
                    <el-button :loading="phoneOldSending" :disabled="phoneOldSending || phoneOldCooldown>0" @click="sendPhoneOldCode">{{ phoneOldCooldown>0 ? `重新发送(${phoneOldCooldown}s)` : '发送验证码' }}</el-button>
                  </div>
                </el-form-item>
                <el-form-item :label="auth.user?.phone ? '新手机号' : '手机号'">
                  <div style="display:flex;gap:8px;align-items:center;width:100%">
                    <el-input v-model="editModel.phone" />
                    <el-input v-model="phoneNewCode" placeholder="验证码" style="max-width:160px;" />
                    <el-button :loading="phoneNewSending" :disabled="phoneNewSending || phoneNewCooldown>0" @click="sendPhoneNewCode">{{ phoneNewCooldown>0 ? `重新发送(${phoneNewCooldown}s)` : '发送验证码' }}</el-button>
                  </div>
                </el-form-item>
              </el-form>
            </div>
          </div>
          <template #footer>
            <template v-if="!profileEdit">
              <el-button @click="profileOpen=false">关闭</el-button>
              <el-button type="primary" @click="startEditProfile">编辑资料</el-button>
            </template>
            <template v-else>
              <el-button @click="profileEdit=false">取消</el-button>
              <el-button type="primary" @click="saveProfile">保存</el-button>
            </template>
          </template>
        </el-dialog>


        <el-dialog v-model="passwordOpen" title="修改密码" width="480px">
          <el-tabs v-model="pwdTab">
            <el-tab-pane label="使用当前密码" name="byOld">
              <el-form label-width="100px">
                <el-form-item label="当前密码" required>
                  <el-input v-model="passwordForm.old" type="password" />
                </el-form-item>
                <el-form-item label="新密码" required>
                  <el-input v-model="passwordForm.new1" type="password" />
                </el-form-item>
                <el-form-item label="确认新密码" required>
                  <el-input v-model="passwordForm.new2" type="password" />
                </el-form-item>
              </el-form>
            </el-tab-pane>
            <el-tab-pane label="短信验证重置" name="bySms">
              <el-form label-width="100px">
                <el-form-item label="手机号" required>
                  <el-input v-model="smsPhone" />
                </el-form-item>
                <el-form-item label="验证码" required>
                  <div style="display:flex;gap:8px;align-items:center;">
                    <el-input v-model="smsCode" />
                    <el-button :loading="smsSending" @click="sendPwdSms">发送验证码</el-button>
                  </div>
                </el-form-item>
                <el-form-item label="新密码" required>
                  <el-input v-model="passwordForm.new1" type="password" />
                </el-form-item>
                <el-form-item label="确认新密码" required>
                  <el-input v-model="passwordForm.new2" type="password" />
                </el-form-item>
              </el-form>
            </el-tab-pane>
          </el-tabs>
          <template #footer>
            <el-button @click="passwordOpen=false">取消</el-button>
            <el-button type="primary" :loading="pwdLoading" @click="submitChangePassword">保存</el-button>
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
:deep(.el-menu-item) { display: flex; align-items: center; justify-content: center; gap: 8px; }
:deep(.el-menu-item .el-icon) { margin: 0; }
:deep(.el-menu-item.is-active) { background-color: #eaf2ff; color: #409EFF; }
.header { display: flex; align-items: center; padding: 0 16px; border-bottom: 1px solid #eee; height: var(--admin-bar-height); --el-header-height: var(--admin-bar-height); background: #f7f9fc; }
.title { font-size: 16px; font-weight: 600; margin-left: 2%;}
.spacer { flex: 1; }
.user-actions { display: flex; align-items: center; gap: 12px; margin-right: 2%;}
.user-entry { display: flex; align-items: center; gap: 8px; cursor: pointer; padding: 4px 8px; border-radius: 8px; }
.user-entry:hover { background: #eef2f7; }
.user-name { font-weight: 500; }
.noti-menu { width: 320px; max-height: 400px; overflow: auto; }
.noti-item { display: flex; align-items: center; justify-content: space-between; gap: 8px; width: 100%; }
.noti-title { font-weight: 600; flex: 1; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.noti-dialog-content { display: flex; flex-direction: column; gap: 8px; }
.noti-dialog-title { font-weight: 600; font-size: 16px; }
.noti-dialog-body { color: #333; line-height: 1.6; white-space: pre-wrap; word-break: break-word; }
.noti-dialog-meta { color: #666; display: flex; gap: 12px; font-size: 12px; }
.main { padding: 0; }
.profile-wrap { display:flex; align-items:center; gap:16px; }
.profile-right { display:flex; flex-direction:column; gap:8px; }
.profile-row { display:flex; align-items:center; gap:12px; }
.profile-row span { color:#666; width:72px; }
.profile-row b { color:#333; }
:deep(.el-aside), :deep(.el-header), :deep(.el-main) { padding: 0 !important; }
</style>
