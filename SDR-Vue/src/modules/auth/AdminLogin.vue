<script setup lang="ts">
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../../stores/auth'
import { ElMessage } from 'element-plus'
import { createAdmin, registerAdminAndLogin } from '../../api/authService'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const username = ref('')
const password = ref('')
const loading = ref(false)

// 注册表单
const activeTab = ref<'login' | 'register'>('login')
const regKey = ref('')
const regAdminKey = ref('')
const regUsername = ref('')
const regPassword = ref('')
const regPassword2 = ref('')
const regNickname = ref('')
const regPhone = ref('')
const regEmail = ref('')

async function submit() {
  if (!username.value || !password.value) {
    ElMessage.error('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    await auth.login(username.value, password.value)
    const redirect = (route.query.redirect as string) || '/admin/dashboard'
    ElMessage.success('登录成功')
    router.replace(redirect)
  } catch (e: any) {
    ElMessage.error(e?.message || '登录失败')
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
    // 原子化：注册并登录，避免创建未可见时立即登录导致查不到用户
    const { token, userId } = await registerAdminAndLogin({
      key: regKey.value,
      username: regUsername.value,
      nickname: regNickname.value || undefined,
      phone: regPhone.value || undefined,
      email: regEmail.value || undefined,
      password: regPassword.value
    })
    // 写入登录状态并拉取用户信息
    auth.setToken(token)
    auth.setUserId(userId ?? null)
    if (userId) {
      await auth.fetchMeById(userId)
    }
    ElMessage.success('管理员创建并登录成功')
    const redirect = (route.query.redirect as string) || '/admin/dashboard'
    router.replace(redirect)
  } catch (e: any) {
    ElMessage.error(e?.message || '注册失败')
  } finally {
    loading.value = false
  }
}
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
            <el-form-item label="手机号">
              <el-input v-model="regPhone" />
            </el-form-item>
            <el-form-item label="邮箱">
              <el-input v-model="regEmail" />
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