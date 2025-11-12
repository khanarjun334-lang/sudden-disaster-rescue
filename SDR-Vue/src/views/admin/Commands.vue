<script setup lang="ts">
import AdminCrudPage from '../../components/AdminCrudPage.vue'
import { listCommands, createCommand, updateCommand, deleteCommand } from '../../api/commandService'
import type { Command, CommandStatus } from '../../types/command'

const statusEnum: CommandStatus[] = ['issued','acknowledged','completed','cancelled']

const columns = [
  { key: 'id', label: 'ID', width: 80 },
  { key: 'task_id', label: '任务ID', width: 100 },
  { key: 'target_user_id', label: '目标用户ID', width: 120 },
  { key: 'target_team_id', label: '目标队伍ID', width: 120 },
  { key: 'content', label: '内容' },
  { key: 'status', label: '状态', width: 110 },
  { key: 'issued_by_user_id', label: '发布人ID', width: 120 },
  { key: 'issued_at', label: '发布时间', width: 160 },
  { key: 'acknowledged_at', label: '确认时间', width: 160 },
  { key: 'completed_at', label: '完成时间', width: 160 }
]

const formSchema = [
  { key: 'id', label: 'ID', type: 'number', disabled: true },
  { key: 'task_id', label: '任务ID', type: 'number', required: true },
  { key: 'target_user_id', label: '目标用户ID', type: 'number' },
  { key: 'target_team_id', label: '目标队伍ID', type: 'number' },
  { key: 'content', label: '内容', type: 'text', required: true },
  { key: 'status', label: '状态', type: 'enum', enum: statusEnum, required: true },
  { key: 'issued_by_user_id', label: '发布人ID', type: 'number', required: true },
  { key: 'issued_at', label: '发布时间', type: 'datetime', required: true },
  { key: 'acknowledged_at', label: '确认时间', type: 'datetime' },
  { key: 'completed_at', label: '完成时间', type: 'datetime' }
]

const service = {
  list: (params: any) => listCommands(params),
  create: (payload: Partial<Command>) => createCommand(payload),
  update: (id: number, payload: Partial<Command>) => updateCommand(id, payload),
  delete: (id: number) => deleteCommand(id)
}

const filters = [ { key: 'status', enum: statusEnum } ]
</script>

<template>
  <AdminCrudPage
    title="指令管理"
    :columns="columns"
    :form-schema="formSchema"
    :service="service"
    :filters="filters"
    :enable-import="true"
    :enable-export="true"
  />
</template>

<style scoped></style>