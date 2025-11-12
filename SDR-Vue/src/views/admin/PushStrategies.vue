<script setup lang="ts">
import AdminCrudPage from '../../components/AdminCrudPage.vue'
import { listStrategies, createStrategy, updateStrategy, deleteStrategy } from '../../api/strategyService'
import type { PushStrategy } from '../../types/push_strategy'
import type { MessageChannel } from '../../types/message_template'

const channelEnum: MessageChannel[] = ['platform_notice','announcement','sms','email']

const columns = [
  { key: 'id', label: 'ID', width: 80 },
  { key: 'role', label: '角色', width: 120 },
  { key: 'user_id', label: '用户ID', width: 100 },
  { key: 'template_id', label: '模板ID', width: 100 },
  { key: 'channel', label: '渠道', width: 120 },
  { key: 'created_at', label: '创建时间', width: 160 },
  { key: 'updated_at', label: '更新时间', width: 160 }
]

const formSchema = [
  { key: 'id', label: 'ID', type: 'number', disabled: true },
  { key: 'role', label: '角色', type: 'string' },
  { key: 'user_id', label: '用户ID', type: 'number' },
  { key: 'template_id', label: '模板ID', type: 'number', required: true },
  { key: 'channel', label: '渠道', type: 'enum', enum: channelEnum, required: true },
  { key: 'created_at', label: '创建时间', type: 'datetime', disabled: true },
  { key: 'updated_at', label: '更新时间', type: 'datetime', disabled: true }
]

const service = {
  list: (params: any) => listStrategies(params),
  create: (payload: Partial<PushStrategy>) => createStrategy(payload),
  update: (id: number, payload: Partial<PushStrategy>) => updateStrategy(id, payload),
  delete: (id: number) => deleteStrategy(id)
}
</script>

<template>
  <AdminCrudPage
    title="推送策略"
    :columns="columns"
    :form-schema="formSchema"
    :service="service"
    :enable-import="true"
    :enable-export="true"
  />
</template>

<style scoped></style>