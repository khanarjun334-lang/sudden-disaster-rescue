<script setup lang="ts">
import AdminCrudPage from '../../components/AdminCrudPage.vue'
import { listTasks, createTask, updateTask, deleteTask } from '../../api/taskService'
import type { Task, TaskType, TaskStatus } from '../../types/task'

const typeEnum: TaskType[] = [
  '疏散转移','消防灭火','医疗救护','交通疏导','指挥协调',
  '搜救行动','现场勘察','排险加固','物资补给','通讯保障',
  '电力抢修','后勤保障','心理疏导','治安维护','临时安置',
  '环境消杀','信息采集','设备调度','边界管控'
]
const statusEnum: TaskStatus[] = ['已创建待分派','已指派执行人','执行中','已完成','已取消']

const columns = [
  { key: 'id', label: 'ID', width: 80 },
  { key: 'event_id', label: '事件ID', width: 100 },
  { key: 'title', label: '标题' },
  { key: 'type', label: '类型', width: 120 },
  { key: 'priority', label: '优先级', width: 100 },
  { key: 'status', label: '状态', width: 120 },
  { key: 'created_by_user_id', label: '创建人ID', width: 120 },
  { key: 'created_at', label: '创建时间', width: 160 },
  { key: 'updated_at', label: '更新时间', width: 160 }
]

const formSchema = [
  { key: 'id', label: 'ID', type: 'number', disabled: true },
  { key: 'event_id', label: '事件ID', type: 'number', required: true },
  { key: 'title', label: '标题', type: 'string', required: true },
  { key: 'type', label: '类型', type: 'enum', enum: typeEnum, required: true },
  { key: 'priority', label: '优先级', type: 'number', required: true },
  { key: 'description', label: '描述', type: 'text' },
  { key: 'status', label: '状态', type: 'enum', enum: statusEnum, required: true },
  { key: 'created_by_user_id', label: '创建人ID', type: 'number', required: true },
  { key: 'created_at', label: '创建时间', type: 'datetime', disabled: true },
  { key: 'updated_at', label: '更新时间', type: 'datetime', disabled: true }
]

const service = {
  list: (params: any) => listTasks(params),
  create: (payload: Partial<Task>) => createTask(payload),
  update: (id: number, payload: Partial<Task>) => updateTask(id, payload),
  delete: (id: number) => deleteTask(id)
}

const filters = [ { key: 'status', enum: statusEnum } ]
</script>

<template>
  <AdminCrudPage
    title="任务管理"
    :columns="columns"
    :form-schema="formSchema"
    :service="service"
    :filters="filters"
    :enable-import="true"
    :enable-export="true"
  />
</template>

<style scoped></style>
