<script setup lang="ts">
import AdminCrudPage from '../../components/AdminCrudPage.vue'
import CryptoJS from 'crypto-js'
import { listUsers, createUser, updateUser, deleteUser } from '../../api/userService'
import type { User, UserStatus } from '../../types/user'

const statuses: UserStatus[] = ['active', 'disabled', 'pending']

const columns = [
  { key: 'id', label: 'id', width: 90 },
  { key: 'username', label: 'username' },
  { key: 'nickname', label: 'nickname' },
  { key: 'phone', label: 'phone' },
  { key: 'email', label: 'email' },
  { key: 'password_hash', label: 'password_hash' },
  { key: 'user_type', label: 'user_type' },
  { key: 'status', label: 'status' },
  { key: 'created_at', label: 'created_at' },
  { key: 'updated_at', label: 'updated_at' }
]

const formSchema = [
  { key: 'username', label: '用户名', type: 'string', required: true },
  { key: 'nickname', label: '昵称', type: 'string' },
  { key: 'phone', label: '手机号', type: 'string' },
  { key: 'email', label: '邮箱', type: 'string' },
  { key: 'raw_password', label: '密码(明文)', type: 'password' },
  { key: 'user_type', label: '用户类型', type: 'string', disabled: true },
  { key: 'status', label: '状态', type: 'enum', enum: statuses },
]

const service = {
  list: (params: any) => listUsers(params),
  create: (payload: Partial<User>) => createUser(payload),
  update: (id: number, payload: Partial<User>) => updateUser(id, payload),
  delete: (id: number) => deleteUser(id)
}

function transformPayload(payload: Record<string, any>, mode: 'create' | 'edit'){
  const out: Record<string, any> = { ...payload }
  if (payload.raw_password) {
    out.password_hash = CryptoJS.SHA256(String(payload.raw_password)).toString()
  } else if (mode === 'create') {
    throw new Error('创建用户需要提供密码')
  }
  delete out.raw_password
  out.user_type = 'admin'
  return out
}
</script>

<template>
    <AdminCrudPage
      title="用户管理"
      :columns="columns"
      :form-schema="formSchema"
      :service="service"
      :filters="[
        { key: 'status', type: 'enum', label: '状态', enum: statuses },
        { key: 'created_at', type: 'datetime', label: '创建时间' }
      ]"
      :enable-import="true"
      :enable-export="true"
      :payload-transform="transformPayload"
    />
</template>

<style scoped>
</style>