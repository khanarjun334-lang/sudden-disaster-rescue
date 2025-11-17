<script setup lang="ts">
import AdminCrudPage from '../../components/AdminCrudPage.vue'
import { listMessageRecords, createMessageRecord, updateMessageRecord, deleteMessageRecord } from '../../api/messageRecordService'
import type { MessageRecord, AudienceType, MessageStatus } from '../../types/message_record'
import type { MessageChannel } from '../../types/message_template'

const channelEnum: MessageChannel[] = ['站内通知','平台公告','短信','电子邮件']
const audienceEnum: AudienceType[] = ['指定用户','角色群体','全体用户']
const statusEnum: MessageStatus[] = ['待发送','已发送','已送达','发送失败']

const columns = [
  { key: 'id', label: 'ID', width: 80 },
  { key: 'scene_code', label: '场景编码', width: 140 },
  { key: 'channel', label: '渠道', width: 120 },
  { key: 'title', label: '标题' },
  { key: 'audience_type', label: '受众类型', width: 120 },
  { key: 'receiver_user_id', label: '接收用户ID', width: 120 },
  { key: 'status', label: '状态', width: 110 },
  { key: 'sent_at', label: '发送时间', width: 160 },
  { key: 'delivered_at', label: '送达时间', width: 160 },
  { key: 'is_deleted', label: '是否删除', width: 100 },
  { key: 'created_at', label: '创建时间', width: 160 },
  { key: 'updated_at', label: '更新时间', width: 160 }
]

const formSchema = [
  { key: 'id', label: 'ID', type: 'number', disabled: true },
  { key: 'scene_code', label: '场景编码', type: 'string', required: true },
  { key: 'channel', label: '渠道', type: 'enum', enum: channelEnum, required: true },
  { key: 'title', label: '标题', type: 'string', required: true },
  { key: 'content', label: '内容', type: 'text', required: true },
  { key: 'audience_type', label: '受众类型', type: 'enum', enum: audienceEnum, required: true },
  { key: 'receiver_user_id', label: '接收用户ID', type: 'number' },
  { key: 'status', label: '状态', type: 'enum', enum: statusEnum, required: true },
  { key: 'trace_id', label: '跟踪ID', type: 'string' },
  { key: 'sent_at', label: '发送时间', type: 'datetime' },
  { key: 'delivered_at', label: '送达时间', type: 'datetime' },
  { key: 'created_at', label: '创建时间', type: 'datetime', disabled: true },
  { key: 'updated_at', label: '更新时间', type: 'datetime', disabled: true }
]

const service = {
  list: (params: any) => listMessageRecords(params),
  create: (payload: Partial<MessageRecord>) => createMessageRecord(payload),
  update: (id: number, payload: Partial<MessageRecord>) => updateMessageRecord(id, payload),
  delete: (id: number) => deleteMessageRecord(id)
}

const filters = [ { key: 'status', enum: statusEnum } ]
</script>

<template>
  <AdminCrudPage
    title="通知记录"
    :columns="columns"
    :form-schema="formSchema"
    :service="service"
    :filters="filters"
    :enable-import="true"
    :enable-export="true"
  />
</template>

<style scoped></style>