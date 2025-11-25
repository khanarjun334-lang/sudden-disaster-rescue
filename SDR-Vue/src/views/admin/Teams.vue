<script setup lang="ts">
import AdminCrudPage from '../../components/AdminCrudPage.vue'
import { listTeams, createTeam, updateTeam, deleteTeam } from '../../api/teamService'
import { listTeamMembersByTeam, addTeamMember, removeTeamMember } from '../../api/teamMemberService'
import { listUsers } from '../../api/userService'
import { ref } from 'vue'
import type { Team, TeamStatus } from '../../types/team'

const statusEnum: TeamStatus[] = ['active', 'disabled']

const columns = [
  { key: 'id', label: 'ID', width: 80 },
  { key: 'code', label: '队伍编码', width: 120 },
  { key: 'name', label: '队伍名称' },
  { key: 'member_names', label: '队员', width: 240 },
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

const users = ref<any[]>([])
const service = {
  list: async (params: any) => {
    const res = await listTeams(params)
    const items = await Promise.all(res.items.map(async (t:any) => {
      try {
        const ms = await listTeamMembersByTeam(t.id)
        const names = ms.map((m:any)=> m.display_name).filter(Boolean)
        return { ...t, member_names: names.join(', ') }
      } catch { return { ...t, member_names: '' } }
    }))
    return { items, total: res.total }
  },
  create: (payload: Partial<Team>) => createTeam(payload),
  update: (id: number, payload: Partial<Team>) => updateTeam(id, payload),
  delete: (id: number) => deleteTeam(id)
}

const filters = [ { key: 'status', enum: statusEnum } ]

const dialogVisible = ref(false)
const currentTeamId = ref<number|null>(null)
const members = ref<any[]>([])
const selectedUserId = ref<number|null>(null)

async function openMembers(row:any){
  currentTeamId.value = row.id
  try { const res = await listTeamMembersByTeam(row.id); members.value = res } catch { members.value = [] }
  try { const u = await listUsers({ page:1, pageSize:200 } as any); users.value = u.items } catch {}
  dialogVisible.value = true
}

async function addMember(){
  if (!currentTeamId.value || !selectedUserId.value) return
  await addTeamMember(currentTeamId.value, selectedUserId.value, '队员')
  const res = await listTeamMembersByTeam(currentTeamId.value)
  members.value = res
  selectedUserId.value = null
}

async function removeMember(id:number){
  await removeTeamMember(id)
  const res = await listTeamMembersByTeam(currentTeamId.value as number)
  members.value = res
}

function extraActions(row:any){
  return [ { label: '队员', type: 'primary', onClick: ()=> openMembers(row) } ]
}
</script>

<template>
  <AdminCrudPage
    title="队伍管理"
    :columns="columns"
    :form-schema="formSchema"
    :service="service"
    :filters="filters"
    :extra-actions="extraActions"
    :enable-import="true"
    :enable-export="true"
  />

  <el-dialog v-model="dialogVisible" title="队员管理" width="640px">
    <div>
      <el-table :data="members" border size="small">
        <el-table-column label="成员" >
          <template #default="{ row }">{{ row.display_name }}</template>
        </el-table-column>
        <el-table-column label="角色" prop="role" width="100" />
        <el-table-column label="操作" width="120">
          <template #default="{ row }"><el-button link type="danger" @click="removeMember(row.id)">移除</el-button></template>
        </el-table-column>
      </el-table>
      <div style="margin-top:12px; display:flex; gap:8px;">
        <el-select v-model="selectedUserId" placeholder="选择用户" style="flex:1">
          <el-option v-for="u in users" :key="u.id" :label="u.nickname || u.username" :value="u.id" />
        </el-select>
        <el-button type="primary" @click="addMember">添加队员</el-button>
      </div>
    </div>
  </el-dialog>
</template>

<style scoped></style>
