<script setup lang="ts">
import AdminCrudPage from '../../components/AdminCrudPage.vue'
import { listTaskAssignments, createTaskAssignment, updateTaskAssignment, deleteTaskAssignment } from '../../api/taskAssignmentService'
import type { TaskAssignment, AssigneeType, TaskAssignmentStatus } from '../../types/task_assignment'

const assigneeEnum: AssigneeType[] = ['volunteer','team','user']
const statusEnum: TaskAssignmentStatus[] = ['assigned','accepted','rejected','in_progress','completed','cancelled']

const columns = [
  { key: 'id', label: 'ID', width: 80 },
  { key: 'task_id', label: '任务ID', width: 100 },
  { key: 'assignee_type', label: '指派类型', width: 120 },
  { key: 'assignee_user_id', label: '用户ID', width: 100 },
  { key: 'assignee_team_id', label: '队伍ID', width: 100 },
  { key: 'role_hint', label: '角色提示' },
  { key: 'status', label: '状态', width: 120 },
  { key: 'accepted_at', label: '接受时间', width: 160 },
  { key: 'started_at', label: '开始时间', width: 160 },
  { key: 'finished_at', label: '完成时间', width: 160 },
  { key: 'created_at', label: '创建时间', width: 160 }
]

const formSchema = [
  { key: 'id', label: 'ID', type: 'number', disabled: true },
  { key: 'task_id', label: '任务ID', type: 'number', required: true },
  { key: 'assignee_type', label: '指派类型', type: 'enum', enum: assigneeEnum, required: true },
  { key: 'assignee_user_id', label: '用户ID', type: 'number' },
  { key: 'assignee_team_id', label: '队伍ID', type: 'number' },
  { key: 'role_hint', label: '角色提示', type: 'string' },
  { key: 'status', label: '状态', type: 'enum', enum: statusEnum, required: true },
  { key: 'accepted_at', label: '接受时间', type: 'datetime' },
  { key: 'started_at', label: '开始时间', type: 'datetime' },
  { key: 'finished_at', label: '完成时间', type: 'datetime' },
  { key: 'created_at', label: '创建时间', type: 'datetime', disabled: true }
]

const service = {
  list: (params: any) => listTaskAssignments(params),
  create: (payload: Partial<TaskAssignment>) => createTaskAssignment(payload),
  update: (id: number, payload: Partial<TaskAssignment>) => updateTaskAssignment(id, payload),
  delete: (id: number) => deleteTaskAssignment(id)
}

const filters = [ { key: 'status', enum: statusEnum } ]
</script>

<template>
  <AdminCrudPage
    title="任务指派"
    :columns="columns"
    :form-schema="formSchema"
    :service="service"
    :filters="filters"
    :enable-import="true"
    :enable-export="true"
  />

</template>

<style scoped></style>