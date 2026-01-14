<script setup lang="ts">
import { ref, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../../stores/auth'
import { ElMessage } from 'element-plus'
import { registerAdminAndLogin, sendEmailCode, emailLogin } from '../../api/authService'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const username = ref('')
const password = ref('')
const loading = ref(false)

// 注册表单
const activeTab = ref<'login' | 'register'>('login')
const regKey = ref('')
const regUsername = ref('')
const regPassword = ref('')
const regPassword2 = ref('')
const regNickname = ref('')
const regPhone = ref('')
const regEmail = ref('')

// 邮箱登录
const emailAddr = ref('')
const emailCode = ref('')
const emailSending = ref(false)
const emailCooldown = ref(0)
let emailTimer: any = null

// 邮箱格式验证
function isValidEmail(email: string): boolean {
  return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)
}

async function submit() {
  if (!username.value || !password.value) {
    ElMessage.error('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    console.log('[AdminLogin] Starting login...')
    await auth.login(username.value, password.value)
    const redirect = (route.query.redirect as string) || '/admin/dashboard'
    console.log('[AdminLogin] Login successful, redirecting to:', redirect)
    ElMessage.success('登录成功')
    await router.replace(redirect)
    console.log('[AdminLogin] Router replace completed')
  } catch (e: any) {
    console.error('[AdminLogin] Login failed:', e)
    // 显示友好的错误消息
    const errorMsg = e?.message || '登录失败，请检查用户名和密码'
    ElMessage.error(errorMsg)
  } finally {
    loading.value = false
  }
}

async function submitRegister() {
  if (!regKey.value || !regUsername.value || !regPassword.value) {
    ElMessage.error('请填写必填项：key、用户名、密码')
    return
  }
  if (regPassword.value !== regPassword2.value) {
    ElMessage.error('两次密码输入不一致')
    return
  }
  loading.value = true
  try {
    const { token, userId } = await registerAdminAndLogin({
      key: regKey.value,
      username: regUsername.value,
      nickname: regNickname.value || undefined,
      phone: regPhone.value || undefined,
      email: regEmail.value || undefined,
      password: regPassword.value
    })
    auth.setToken(token)
    auth.setUserId(userId ?? null)
    if (userId) {
      await auth.fetchMeById(userId)
    }
    ElMessage.success('注册成功')
    const redirect = (route.query.redirect as string) || '/admin/dashboard'
    router.replace(redirect)
  } catch (e: any) {
    // 显示友好的错误消息
    const errorMsg = e?.message || '注册失败，请检查输入'
    ElMessage.error(errorMsg)
  } finally {
    loading.value = false
  }
}

async function sendCode() {
  if (!emailAddr.value) { ElMessage.error('请输入邮箱'); return }
  if (!isValidEmail(emailAddr.value)) { ElMessage.error('请输入正确的邮箱格式'); return }
  emailSending.value = true
  try {
    const resp: any = await sendEmailCode(emailAddr.value, 'login')
    if (resp?.code === 503) {
      ElMessage.warning('邮件服务暂时不可用，请稍后重试')
    } else if (resp?.success === false) {
      ElMessage.error(resp?.message || '发送失败')
    } else {
      ElMessage.success('验证码已发送到您的邮箱')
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
  } catch (e: any) { 
    ElMessage.error(e?.message || '发送失败，请稍后重试') 
  } finally { 
    emailSending.value = false 
  }
}

async function submitEmailLogin() {
  if (!emailAddr.value || !emailCode.value) { ElMessage.error('请输入邮箱和验证码'); return }
  if (!isValidEmail(emailAddr.value)) { ElMessage.error('请输入正确的邮箱格式'); return }
  loading.value = true
  try {
    const { token, userId } = await emailLogin(emailAddr.value, emailCode.value)
    if (!token) throw new Error('登录失败，请重试')
    auth.setToken(token)
    auth.setUserId(userId ?? null)
    if (userId) {
      const me = await auth.fetchMeById(userId)
      const role = ((me as any)?.user_type ?? (me as any)?.userType)
      if (role?.toString?.() !== '管理员') {
        await auth.logout()
        throw new Error('仅管理员可登录后台')
      }
    }
    const redirect = (route.query.redirect as string) || '/admin/dashboard'
    ElMessage.success('登录成功')
    router.replace(redirect)
  } catch (e: any) {
    // 显示友好的错误消息
    const errorMsg = e?.message || '登录失败，请检查邮箱和验证码'
    ElMessage.error(errorMsg)
  } finally {
    loading.value = false
  }
}

onUnmounted(() => {
  if (emailTimer) { try { clearInterval(emailTimer) } catch {} }
  emailTimer = null
})
</script>

<template>
  <div class="login-wrap" v-loading="loading">
    <el-card class="login-card">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="登录" name="login">
          <h2>管理员登录</h2>
          <el-form label-width="90px">
            <el-form-item label="用户名" required>
              <el-input v-model="username" />
            </el-form-item>
            <el-form-item label="密码" required>
              <el-input v-model="password" type="password" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="submit">登录</el-button>
            </el-form-item>
            <el-alert type="info" :closable="false" title="此后台仅限管理员访问" />
          </el-form>
        </el-tab-pane>
        <el-tab-pane label="邮箱登录" name="email">
          <h2>管理员邮箱登录</h2>
          <el-form label-width="90px">
            <el-form-item label="邮箱" required>
              <el-input v-model="emailAddr" type="email" placeholder="请输入邮箱地址" />
            </el-form-item>
            <el-form-item label="验证码" required>
              <div style="display:flex;gap:8px;align-items:center;">
                <el-input v-model="emailCode" />
                <el-button :loading="emailSending" :disabled="emailSending || emailCooldown>0" @click="sendCode">{{ emailCooldown>0 ? `重新发送(${emailCooldown}s)` : '发送验证码' }}</el-button>
              </div>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="submitEmailLogin">登录</el-button>
            </el-form-item>
            <el-alert type="info" :closable="false" title="需绑定管理员邮箱方可登录后台" />
          </el-form>
        </el-tab-pane>
        <el-tab-pane label="注册" name="register">
          <h2>注册管理员</h2>
          <el-form label-width="110px">
            <el-form-item label="key" required>
              <el-input v-model="regKey" />
            </el-form-item>
            <el-form-item label="用户名" required>
              <el-input v-model="regUsername" />
            </el-form-item>
            <el-form-item label="密码" required>
              <el-input v-model="regPassword" type="password" />
            </el-form-item>
            <el-form-item label="确认密码" required>
              <el-input v-model="regPassword2" type="password" />
            </el-form-item>
            <el-form-item label="昵称">
              <el-input v-model="regNickname" />
            </el-form-item>
            <el-form-item label="邮箱">
              <el-input v-model="regEmail" type="email" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="submitRegister">注册并登录</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<style scoped>
.login-wrap{ display:flex; justify-content:center; align-items:center; min-height:60vh; }
.login-card{ width:520px; }
</style>
