<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import AMapLoader from '@amap/amap-jsapi-loader'
import { listEvents } from '@/api/eventService'
import { listTeams } from '@/api/teamService'
import { listUsers } from '@/api/userService'
import { listTeamMembersByTeam, addTeamMember } from '@/api/teamMemberService'
import { createTask, listTasks } from '@/api/taskService'
import { createTaskAssignment, listTaskAssignments } from '@/api/taskAssignmentService'
import { createMessageRecord } from '@/api/messageRecordService'
import type { TaskType } from '@/types/task'
import type { AssigneeType } from '@/types/task_assignment'
import type { MessageChannel } from '@/types/message_template'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const id = Number(route.params.id)
const event = ref<any>(null)
const loading = ref(false)
const mapEl = ref<HTMLDivElement | null>(null)
const mediaList = ref<string[]>([])
let map: any = null
const mapEngine = (localStorage.getItem('MAP_ENGINE') || (import.meta as any).env?.VITE_MAP_ENGINE || 'auto')
const amapKey = (import.meta as any).env?.VITE_AMAP_KEY || localStorage.getItem('AMAP_KEY')
const amapSec = (import.meta as any).env?.VITE_AMAP_SEC || localStorage.getItem('AMAP_SEC')

const address = ref<string>('')
const teams = ref<any[]>([])
const users = ref<any[]>([])
const volunteerUsers = computed(() => users.value.filter(u => String((u as any).user_type ?? (u as any).userType ?? '') === '志愿者'))
const taskTitle = ref('现场救援')
const taskType = ref<TaskType>('指挥协调')
const taskPriority = ref(3)
const taskDesc = ref('')
const assigneeType = ref<AssigneeType>('救援队伍')
const selectedTeamIds = ref<number[]>([])
const selectedUserIds = ref<number[]>([])
const selectedTaskIds = ref<number[]>([])
const increaseUserIds = ref<number[]>([])
const tasks = ref<any[]>([])
const assignments = ref<any[]>([])
const teamMembersMap = ref<Record<number, any[]>>({})
const createTaskDialogVisible = ref(false)
const assignDialogVisible = ref(false)

function statusZh(s: any){
  const v = String(s ?? '').trim()
  const map: Record<string,string> = { '已创建待处置': '待确认', '处置进行中': '执行中', '已处置完成待关闭': '已完成', '已关闭并归档': '已完成' }
  return map[v] || v
}

function rows(){
  const teamName = (id:number|null)=>{ if(!id) return ''; const t = teams.value.find(x=>x.id===id); return t?String(t.name):'' }
  const userName = (id:number|null)=>{ if(!id) return ''; const u = users.value.find(x=>x.id===id); return String(u?.nickname||u?.username||'') }
  const rows = tasks.value.filter(t=>String(t.status)!=='已完成').map(t=>{
    const as = assignments.value.filter(a=>a.task_id===t.id)
    const teamNames = Array.from(new Set(as.map(a=>teamName(a.assignee_team_id)).filter(Boolean)))
    const volunteerNames: string[] = []
    as.forEach(a=>{
      const tid = a.assignee_team_id
      if (tid && teamMembersMap.value[tid]) {
        teamMembersMap.value[tid].forEach(m=>{ const n = String(m.display_name||''); if(n) volunteerNames.push(n) })
      }
    })
    const userNames = as.map(a=>userName(a.assignee_user_id)).filter(Boolean)
    const people = Array.from(new Set([...volunteerNames, ...userNames]))
    const assignStatuses = Array.from(new Set(as.map(a=>a.status))).join(',')
    return { id: t.id, title: t.title, type: t.type, priority: t.priority, status: t.status, teams: teamNames.join(','), users: people.join(','), assignStatus: assignStatuses }
  })
  return rows
}

function pickMedia(v: any): string[]{
  if (!v) return []
  if (Array.isArray(v)) return v.filter(Boolean).map(String)
  try { const j = JSON.parse(String(v)); return Array.isArray(j)?j.filter(Boolean).map(String):Object.values(j||{}) as any }
  catch{}
  return String(v).split(/[\s,\n]+/).filter(Boolean)
}

async function initMap(){
  if (!mapEl.value || !event.value) return
  const c = [Number(event.value.center_longitude), Number(event.value.center_latitude)]
  if (String(mapEngine).toLowerCase()==='leaflet') { await initLeaflet(c); return }
  try {
    const win: any = window
    if (amapSec) win._AMapSecurityConfig = { securityJsCode: String(amapSec) }
    const AMap: any = await AMapLoader.load({ key: String(amapKey||''), version: '2.0', plugins: ['AMap.Scale','AMap.ToolBar','AMap.Circle','AMap.Geocoder'] })
    map = new AMap.Map(mapEl.value, { viewMode: '2D', zoom: 13, center: c, resizeEnable: true })
    map.addControl(new AMap.Scale())
    map.addControl(new AMap.ToolBar())
    const marker = new AMap.Marker({ position: c, title: event.value.title })
    map.add(marker)
    const r = Number(event.value.alert_radius_m || 0)
    if (r>0) { const circle = new AMap.Circle({ center: c, radius: r, strokeColor:'#4B97E2', fillColor:'#4B97E2', fillOpacity:.1 }); map.add(circle) }
    try { const geocoder = new AMap.Geocoder({}); geocoder.getAddress(c, (status:any, result:any)=>{ if(status==='complete'&&result?.regeocode){ address.value = String(result.regeocode.formattedAddress||'') } }) } catch{}
  } catch { await initLeaflet(c) }
}

async function initLeaflet(c: [number, number]){
  const load = await loadLeaflet()
  if (!load || !mapEl.value) return
  const L = (window as any).L
  const latlng = [c[1], c[0]]
  map = L.map(mapEl.value).setView(latlng, 13)
  L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', { maxZoom: 19 }).addTo(map)
  const marker = L.circleMarker(latlng, { radius: 8, color:'#4B97E2', fillColor:'#4B97E2', fillOpacity:.8 })
  marker.addTo(map)
  const r = Number(event.value.alert_radius_m || 0)
  if (r>0) L.circle(latlng, { radius: r, color:'#4B97E2' }).addTo(map)
}

function loadLeaflet(){
  return new Promise<boolean>((resolve)=>{
    const win: any = window
    if (win.L) { resolve(true); return }
    const css = document.createElement('link'); css.rel='stylesheet'; css.href='https://unpkg.com/leaflet@1.9.4/dist/leaflet.css'; document.head.appendChild(css)
    const s = document.createElement('script'); s.src='https://unpkg.com/leaflet@1.9.4/dist/leaflet.js'; s.onload=()=>resolve(true); s.onerror=()=>resolve(false); document.body.appendChild(s)
  })
}

onMounted(async ()=>{
  loading.value = true
  try {
    const { items } = await listEvents({} as any)
    event.value = items.find(x=>Number(x.id)===id)
    mediaList.value = pickMedia(event.value?.media_merged_urls)
    const ts = await listTeams({ page:1, pageSize:200 } as any)
    teams.value = ts.items
    const us = await listUsers({ page:1, pageSize:200 } as any)
    users.value = us.items
    const tk = await listTasks({ page:1, pageSize:500 } as any)
    tasks.value = tk.items.filter((x:any)=>Number(x.event_id)===Number(event.value?.id) && String(x.status)!=='已完成')
    const as = await listTaskAssignments({ page:1, pageSize:1000 } as any)
    const ids = new Set(tasks.value.map((t:any)=>t.id))
    assignments.value = as.items.filter((a:any)=>ids.has(a.task_id))
    const teamIds = Array.from(new Set(assignments.value.map((a:any)=>a.assignee_team_id).filter(Boolean))) as number[]
    await ensureTeamMembersLoaded(teamIds)
  } catch {} finally {
    loading.value = false
    initMap()
  }
})

function goBack(){ router.back() }

async function assignTask(){
  if (!event.value) return
  const auth = useAuthStore()
  let targetTaskIds = selectedTaskIds.value.slice()
  if (!targetTaskIds.length) {
    const t = await createTask({
      event_id: Number(event.value.id),
      title: taskTitle.value || String(event.value.title || '现场救援'),
      type: taskType.value as any,
      priority: 3,
      description: taskDesc.value,
      status: '已指派执行人' as any,
      created_by_user_id: auth.userId ?? undefined
    } as any)
    let createdId = Number((t as any)?.id)
    if (!createdId || Number.isNaN(createdId)) {
      try {
        const tk = await listTasks({ page:1, pageSize:500 } as any)
        const candidates = tk.items.filter((x:any)=>Number(x.event_id)===Number(event.value?.id))
        createdId = candidates.length ? Number(candidates[0].id) : 0
      } catch {}
    }
    if (t) tasks.value = [t, ...tasks.value]
    if (createdId) targetTaskIds = [createdId]
  }
  const createdList: any[] = []
  if (assigneeType.value==='救援队伍' && selectedTeamIds.value.length) {
    for (const tid of selectedTeamIds.value) {
      for (const tId of targetTaskIds) {
        const payload: any = { task_id: Number(tId), assignee_type: '救援队伍', assignee_team_id: Number(tid), role_hint: '现场救援', status: '已指派' }
        const created = await createTaskAssignment(payload)
        createdList.push(created)
      }
    }
  } else if (assigneeType.value==='系统用户' && selectedUserIds.value.length) {
    for (const uid of selectedUserIds.value) {
      for (const tId of targetTaskIds) {
        const payload: any = { task_id: Number(tId), assignee_type: '系统用户', assignee_user_id: Number(uid), role_hint: '现场救援', status: '已指派' }
        const created = await createTaskAssignment(payload)
        createdList.push(created)
      }
    }
  }
  if (createdList.length) assignments.value = [...assignments.value, ...createdList]
  if (assigneeType.value==='救援队伍' && selectedTeamIds.value.length && increaseUserIds.value.length) {
    const adds: Promise<any>[] = []
    for (const tid of selectedTeamIds.value) {
      for (const uid of increaseUserIds.value) {
        adds.push(addTeamMember(Number(tid), Number(uid)).catch(()=>null))
      }
    }
    try { await Promise.all(adds) } catch {}
  }
  const scene_code = 'assignment_notice'
  const channel: MessageChannel = '站内通知' as any
  const title = `任务指派：${event.value.title}`
  const addr = address.value || `坐标(${event.value.center_latitude}, ${event.value.center_longitude})`
  const content = `事件：${event.value.title}\n地址：${addr}\n任务：${taskTitle.value}\n类型：${taskType.value}\n优先级：${taskPriority.value}`
  let receiver_user_id: number | null = null
  if (assigneeType.value==='系统用户') receiver_user_id = selectedUserIds.value[0] ?? null
  else if (assigneeType.value==='救援队伍' && selectedTeamIds.value.length){ const team = teams.value.find(x=>x.id===selectedTeamIds.value[0]); receiver_user_id = team?.leader_user_id ?? null }
  try { await createMessageRecord({ scene_code, channel: '站内通知' as any, title, content, audience_type: receiver_user_id? '指定用户':'全体用户', receiver_user_id, status: '待发送' } as any) } catch {}
  try {
    const tk = await listTasks({ page:1, pageSize:500 } as any)
    tasks.value = tk.items.filter((x:any)=>Number(x.event_id)===Number(event.value?.id))
    const as = await listTaskAssignments({ page:1, pageSize:1000 } as any)
    const ids = new Set(tasks.value.map((t:any)=>t.id))
    assignments.value = as.items.filter((a:any)=>ids.has(a.task_id))
    const teamIds2 = Array.from(new Set(assignments.value.map((a:any)=>a.assignee_team_id).filter(Boolean))) as number[]
    await reloadTeamMembers(teamIds2)
  } catch {}
  selectedTeamIds.value = []
  selectedUserIds.value = []
  selectedTaskIds.value = []
  increaseUserIds.value = []
  ElMessage.success('任务已创建并完成分配')
}

async function ensureTeamMembersLoaded(teamIds: number[]){
  const missing = teamIds.filter(id=>!(id in teamMembersMap.value))
  if (!missing.length) return
  const res = await Promise.all(missing.map(id=>listTeamMembersByTeam(id).then(list=>({ id, list })).catch(()=>({ id, list: [] as any[] }))))
  const map: Record<number, any[]> = { ...teamMembersMap.value }
  res.forEach(({ id, list })=>{ map[id] = list })
  teamMembersMap.value = map
}

async function reloadTeamMembers(teamIds: number[]){
  if (!teamIds.length) return
  const res = await Promise.all(teamIds.map(id=>listTeamMembersByTeam(id).then(list=>({ id, list })).catch(()=>({ id, list: [] as any[] }))))
  const map: Record<number, any[]> = { ...teamMembersMap.value }
  res.forEach(({ id, list })=>{ map[id] = list })
  teamMembersMap.value = map
}
</script>

<template>
  <div class="detail-page" v-loading="loading">
    <el-row :gutter="16" class="main-row">
      <el-col :span="16">
        <el-card shadow="never" class="map-card">
          <div class="map-wrap">
            <div ref="mapEl" class="map"></div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="never" class="side-card">
          <div class="title">{{ event?.title || '—' }}</div>
          <div class="info">等级：{{ event?.ai_level ?? '—' }} ｜ 强度：{{ event?.intensity ?? '—' }} ｜ 状态：{{ statusZh(event?.status) ?? '—' }}</div>
          <div class="sub">地址：{{ address || (event ? `${event.center_latitude}, ${event.center_longitude}` : '—') }}</div>
          <div class="sub">警戒半径：{{ event?.alert_radius_m ?? '—' }}m</div>
          <div class="media-title">多媒体资源</div>
          <div class="media-list">
            <template v-if="mediaList.length">
              <template v-for="src in mediaList" :key="src">
                <template v-if="/\.(png|jpg|jpeg|gif|webp|bmp)$/i.test(src)">
                  <img :src="src" class="img" />
                </template>
                <template v-else-if="/\.(mp4|webm|ogg)$/i.test(src)">
                  <video :src="src" class="video" controls />
                </template>
                <template v-else>
                  <a :href="src" target="_blank">{{ src }}</a>
                </template>
              </template>
            </template>
            <template v-else>
              <el-empty description="暂无媒体" />
            </template>
          </div>
          <div class="action-bar">
            <el-button @click="goBack">返回</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="0" class="bottom-row">
      <el-col :span="24">
        <el-card shadow="never" class="assign-card">
          <div class="assign-title">任务与分配</div>
          <div class="assign-actions"><el-button type="primary" @click="createTaskDialogVisible=true">新建任务</el-button></div>
          <el-table :data="rows()" border size="small" class="mb12">
            <el-table-column prop="title" label="任务" />
            <el-table-column prop="type" label="类型" width="100" />
            <el-table-column prop="priority" label="优先级" width="90" />
            <el-table-column prop="status" label="状态" width="120" />
            <el-table-column prop="teams" label="关联队伍" />
            <el-table-column prop="users" label="关联人员" />
            <el-table-column label="操作" width="140">
              <template #default="{ row }">
            <el-button link type="primary" @click="selectedTaskIds=[row.id]; assignDialogVisible=true">调配</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog v-model="createTaskDialogVisible" title="新建并分配任务" width="560px">
      <el-form label-width="96px">
        <el-form-item label="任务主题"><el-input v-model="taskTitle" placeholder="任务主题" /></el-form-item>
        <el-form-item label="指派对象">
          <el-radio-group v-model="assigneeType">
            <el-radio label="救援队伍">救援队伍</el-radio>
            <el-radio label="系统用户">系统用户</el-radio>
          </el-radio-group>
        </el-form-item>
        <template v-if="assigneeType==='救援队伍'">
          <el-form-item label="队伍"><el-select multiple v-model="selectedTeamIds" placeholder="选择队伍" style="width:100%" filterable collapse-tags><el-option v-for="t in teams" :key="t.id" :label="t.name" :value="t.id" /></el-select></el-form-item>
          <el-form-item label="增加队员"><el-select multiple v-model="increaseUserIds" placeholder="选择要添加的人员" style="width:100%" filterable collapse-tags><el-option v-for="u in volunteerUsers" :key="u.id" :label="u.nickname || u.username" :value="u.id" /></el-select></el-form-item>
        </template>
        <template v-else>
          <el-form-item label="人员"><el-select multiple v-model="selectedUserIds" placeholder="选择人员" style="width:100%" filterable collapse-tags><el-option v-for="u in volunteerUsers" :key="u.id" :label="u.nickname || u.username" :value="u.id" /></el-select></el-form-item>
        </template>
      </el-form>
      <template #footer>
        <div class="action-bar right">
          <el-button @click="createTaskDialogVisible=false">取消</el-button>
          <el-button type="primary" @click="selectedTaskIds=[]; assignTask(); createTaskDialogVisible=false">确定</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="assignDialogVisible" title="调配任务" width="560px">
      <el-form label-width="96px">
        <el-form-item label="任务"><el-select multiple v-model="selectedTaskIds" placeholder="选择任务" style="width:100%" filterable collapse-tags><el-option v-for="t in tasks" :key="t.id" :label="t.title" :value="t.id" /></el-select></el-form-item>
        <el-form-item label="指派对象">
          <el-radio-group v-model="assigneeType">
            <el-radio label="救援队伍">救援队伍</el-radio>
            <el-radio label="系统用户">系统用户</el-radio>
          </el-radio-group>
        </el-form-item>
        <template v-if="assigneeType==='救援队伍'">
          <el-form-item label="队伍"><el-select multiple v-model="selectedTeamIds" placeholder="选择队伍" style="width:100%" filterable collapse-tags><el-option v-for="t in teams" :key="t.id" :label="t.name" :value="t.id" /></el-select></el-form-item>
          <el-form-item label="增加队员"><el-select multiple v-model="increaseUserIds" placeholder="选择要添加的人员" style="width:100%" filterable collapse-tags><el-option v-for="u in volunteerUsers" :key="u.id" :label="u.nickname || u.username" :value="u.id" /></el-select></el-form-item>
        </template>
        <template v-else>
          <el-form-item label="用户"><el-select multiple v-model="selectedUserIds" placeholder="选择用户" style="width:100%" filterable collapse-tags><el-option v-for="u in volunteerUsers" :key="u.id" :label="u.nickname || u.username" :value="u.id" /></el-select></el-form-item>
        </template>
      </el-form>
      <template #footer>
        <div class="action-bar right">
          <el-button @click="assignDialogVisible=false">取消</el-button>
          <el-button type="primary" @click="assignTask(); assignDialogVisible=false">确定</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.detail-page { padding: 12px; }
.main-row { align-items: stretch; }
.map-card { height: 600px; }
.map-card :deep(.el-card__body){ height: 600px; padding: 0; }
.map-wrap { position: relative; height: 100%; }
.map { position: absolute; inset: 0; width: 100%; height: 100%; }
.side-card { height: 600px; display: flex; flex-direction: column; }
.side-card :deep(.el-card__body){ height: 600px; display: flex; flex-direction: column; }
.title { font-weight: 600; margin-bottom: 8px; }
.info { color: #666; margin-bottom: 4px; }
.sub { color: #666; margin-bottom: 4px; }
.assign-title { font-weight: 600; margin: 12px 0 8px; }
.assign-form { margin-bottom: 8px; }
.assign-actions { display:flex; justify-content:flex-end; }
.media-title { font-weight: 600; margin: 12px 0 8px; }
.media-list { display: flex; flex-wrap: wrap; gap: 10px; }
.img { width: 160px; height: 120px; object-fit: cover; border: 1px solid #eee; border-radius: 6px; }
.video { width: 220px; height: 140px; border: 1px solid #eee; border-radius: 6px; }
.action-bar { margin-top: auto; display: flex; justify-content: flex-end; }
.action-bar.right { justify-content: flex-end; }
.mb12 { margin-bottom: 12px; }
.bottom-row { margin-top: 12px; }
.assign-card :deep(.el-card__body){ padding: 12px; }
</style>
