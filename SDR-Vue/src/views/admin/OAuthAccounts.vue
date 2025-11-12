<script setup lang="ts">
import AdminCrudPage from '../../components/AdminCrudPage.vue'
import { listOAuthAccounts, createOAuthAccount, updateOAuthAccount, deleteOAuthAccount } from '../../api/oauthAccountService'
import type { OAuthAccount } from '../../types/oauth_account'

const columns = [
  { key: 'id', label: 'ID', width: 80 },
  { key: 'user_id', label: '用户ID', width: 100 },
  { key: 'provider', label: '平台' },
  { key: 'open_id', label: 'OpenID' },
  { key: 'union_id', label: 'UnionID' },
  { key: 'session_key', label: '会话Key' },
  { key: 'created_at', label: '创建时间', width: 160 },
  { key: 'updated_at', label: '更新时间', width: 160 }
]

const formSchema = [
  { key: 'id', label: 'ID', type: 'number', disabled: true },
  { key: 'user_id', label: '用户ID', type: 'number', required: true },
  { key: 'provider', label: '平台', type: 'string', required: true },
  { key: 'open_id', label: 'OpenID', type: 'string', required: true },
  { key: 'union_id', label: 'UnionID', type: 'string' },
  { key: 'session_key', label: '会话Key', type: 'string' },
  { key: 'created_at', label: '创建时间', type: 'datetime', disabled: true },
  { key: 'updated_at', label: '更新时间', type: 'datetime', disabled: true }
]

const service = {
  list: (params: any) => listOAuthAccounts(params),
  create: (payload: Partial<OAuthAccount>) => createOAuthAccount(payload),
  update: (id: number, payload: Partial<OAuthAccount>) => updateOAuthAccount(id, payload),
  delete: (id: number) => deleteOAuthAccount(id)
}
</script>

<template>
  <AdminCrudPage
    title="OAuth账户映射"
    :columns="columns"
    :form-schema="formSchema"
    :service="service"
    :enable-import="true"
    :enable-export="true"
  />
  
</template>

<style scoped></style>