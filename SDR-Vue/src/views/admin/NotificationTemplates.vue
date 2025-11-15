<script setup lang="ts">
import AdminCrudPage from '../../components/AdminCrudPage.vue'
import { listTemplates, createTemplate, updateTemplate, deleteTemplate } from '../../api/templateService'
import type { MessageTemplate, MessageChannel } from '../../types/message_template'

const channelEnum: MessageChannel[] = ['站内通知','平台公告','短信','电子邮件']

const columns = [
  { key: 'id', label: 'ID', width: 80 },
  { key: 'code', label: '模板编码', width: 140 },
  { key: 'channel', label: '渠道', width: 120 },
  { key: 'title', label: '标题' },
  { key: 'content_template', label: '内容模板' },
  { key: 'enabled', label: '启用', width: 90 },
  { key: 'created_at', label: '创建时间', width: 160 },
  { key: 'updated_at', label: '更新时间', width: 160 }
]

const formSchema = [
  { key: 'id', label: 'ID', type: 'number', disabled: true },
  { key: 'code', label: '模板编码', type: 'string', required: true },
  { key: 'channel', label: '渠道', type: 'enum', enum: channelEnum, required: true },
  { key: 'title', label: '标题', type: 'string', required: true },
  { key: 'content_template', label: '内容模板', type: 'text', required: true },
  { key: 'enabled', label: '启用', type: 'boolean', required: true },
  { key: 'created_at', label: '创建时间', type: 'datetime', disabled: true },
  { key: 'updated_at', label: '更新时间', type: 'datetime', disabled: true }
]

const service = {
  list: (params: any) => listTemplates(params),
  create: (payload: Partial<MessageTemplate>) => createTemplate(payload),
  update: (id: number, payload: Partial<MessageTemplate>) => updateTemplate(id, payload),
  delete: (id: number) => deleteTemplate(id)
}
</script>

<template>
  <AdminCrudPage
    title="通知模板"
    :columns="columns"
    :form-schema="formSchema"
    :service="service"
    :enable-import="true"
    :enable-export="true"
  />
</template>

<style scoped></style>