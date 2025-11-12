<script setup lang="ts">
import AdminCrudPage from '../../components/AdminCrudPage.vue'
import { listTeams, createTeam, updateTeam, deleteTeam } from '../../api/teamService'
import type { Team, TeamStatus } from '../../types/team'

const statusEnum: TeamStatus[] = ['active', 'disabled']

const columns = [
  { key: 'id', label: 'ID', width: 80 },
  { key: 'code', label: '队伍编码', width: 120 },
  { key: 'name', label: '队伍名称' },
  { key: 'leader_user_id', label: '队长用户ID', width: 120 },
  { key: 'status', label: '状态', width: 110 },
  { key: 'created_at', label: '创建时间', width: 160 }
]

const formSchema = [
  { key: 'id', label: 'ID', type: 'number', disabled: true },
  { key: 'code', label: '队伍编码', type: 'string', required: true },
  { key: 'name', label: '队伍名称', type: 'string', required: true },
  { key: 'leader_user_id', label: '队长用户ID', type: 'number' },
  { key: 'status', label: '状态', type: 'enum', enum: statusEnum, required: true },
  { key: 'created_at', label: '创建时间', type: 'datetime', disabled: true }
]

const service = {
  list: (params: any) => listTeams(params),
  create: (payload: Partial<Team>) => createTeam(payload),
  update: (id: number, payload: Partial<Team>) => updateTeam(id, payload),
  delete: (id: number) => deleteTeam(id)
}

const filters = [ { key: 'status', enum: statusEnum } ]
</script>

<template>
  <AdminCrudPage
    title="队伍管理"
    :columns="columns"
    :form-schema="formSchema"
    :service="service"
    :filters="filters"
    :enable-import="true"
    :enable-export="true"
  />
</template>

<style scoped></style>