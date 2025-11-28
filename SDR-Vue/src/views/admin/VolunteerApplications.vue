<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox, ElImageViewer } from 'element-plus'
import { listVolunteerApplications, approveVolunteerApplication, rejectVolunteerApplication, type VolunteerApplication } from '@/api/volunteerApplicationService'

const loading = ref(false)
const page = ref(1)
const size = ref(10)
const total = ref(0)
const status = ref<'all'|'pending'|'approved'|'rejected'>('pending')
const rows = ref<VolunteerApplication[]>([])
const selectedRows = ref<VolunteerApplication[]>([])

async function fetchList(){
  loading.value = true
  try{
    const s = status.value === 'all' ? undefined : status.value
    const { items, total: t } = await listVolunteerApplications(s, page.value, size.value)
    rows.value = items
    total.value = t
  }catch(e:any){ ElMessage.error(e?.message || '加载失败') } finally { loading.value=false }
}
onMounted(()=>{ fetchList() })

const zh: Record<string,string> = { pending: '待审核', approved: '已通过', rejected: '已拒绝' }
function toZh(s: any){ const v = String(s ?? '').trim().toLowerCase(); return zh[v] || s }
const apiBase = (import.meta as any).env?.VITE_API_BASE_URL || '/api'
const origin = String(apiBase).replace(/\/api$/, '')
function imgSrc(u: string){ return /^https?:\/\//.test(u) ? u : (origin + u) }
function mediaList(row: VolunteerApplication): string[]{ const m = row.media_urls; return Array.isArray(m) ? m : [] }
const viewerOpen = ref(false)
const viewerList = ref<string[]>([])
const viewerIndex = ref(0)
function openViewer(row: VolunteerApplication, idx: number){ viewerList.value = mediaList(row).map(imgSrc); viewerIndex.value = idx; viewerOpen.value = true }

async function approve(row: VolunteerApplication){
  try{ await ElMessageBox.confirm('确认通过该申请吗？', '审核确认', { type: 'success' }) } catch { return }
  try{
    await approveVolunteerApplication(row.id, '')
    ElMessage.success('已通过')
    fetchList()
  }catch(e:any){ ElMessage.error(e?.message || '操作失败') }
}
async function reject(row: VolunteerApplication){
  let reason = ''
  try {
    const r = await ElMessageBox.prompt('请输入拒绝理由（将反馈给申请人）', '填写理由', {
      confirmButtonText: '提交',
      cancelButtonText: '取消',
      inputPlaceholder: '例如：材料不完整，请补充证件照片',
      inputValidator: (v: string) => {
        const s = String(v || '').trim()
        return s ? true : '请输入拒绝理由'
      },
      type: 'warning'
    })
    reason = String(r.value || '').trim()
  } catch { return }
  try{
    await rejectVolunteerApplication(row.id, reason)
    ElMessage.success('已拒绝')
    fetchList()
  }catch(e:any){ ElMessage.error(e?.message || '操作失败') }
}

function onSelectionChange(list: VolunteerApplication[]){ selectedRows.value = list }
async function bulkApprove(){
  if (!selectedRows.value.length) { ElMessage.warning('请先选择数据'); return }
  try{ await ElMessageBox.confirm(`确认批量通过${selectedRows.value.length}条申请吗？`, '审核确认', { type: 'success' }) } catch { return }
  loading.value = true
  try{
    const ids = selectedRows.value.map(r=>r.id)
    const results = await Promise.allSettled(ids.map(id=>approveVolunteerApplication(id, '批量通过')))
    const ok = results.filter(r=>r.status==='fulfilled').length
    const fail = results.length - ok
    if (ok) ElMessage.success(`已通过${ok}条${fail?`，失败${fail}条`:''}`)
    if (fail) ElMessage.error(`失败${fail}条`)
    fetchList()
  } finally { loading.value=false; selectedRows.value=[] }
}
async function bulkReject(){
  if (!selectedRows.value.length) { ElMessage.warning('请先选择数据'); return }
  let reason = ''
  try {
    const r = await ElMessageBox.prompt('请输入批量拒绝理由', '填写理由', {
      confirmButtonText: '提交', cancelButtonText: '取消', inputPlaceholder: '例如：材料不完整'
    })
    reason = String(r.value || '').trim()
  } catch { return }
  loading.value = true
  try{
    const ids = selectedRows.value.map(r=>r.id)
    const results = await Promise.allSettled(ids.map(id=>rejectVolunteerApplication(id, reason || '批量拒绝')))
    const ok = results.filter(r=>r.status==='fulfilled').length
    const fail = results.length - ok
    if (ok) ElMessage.success(`已拒绝${ok}条${fail?`，失败${fail}条`:''}`)
    if (fail) ElMessage.error(`失败${fail}条`)
    fetchList()
  } finally { loading.value=false; selectedRows.value=[] }
}
</script>

<template>
  <div class="page" v-loading="loading">
    <div class="toolbar">
      <el-radio-group v-model="status" @change="fetchList">
        <el-radio-button label="pending">待审核</el-radio-button>
        <el-radio-button label="approved">已通过</el-radio-button>
        <el-radio-button label="rejected">已拒绝</el-radio-button>
        <el-radio-button label="all">全部</el-radio-button>
      </el-radio-group>
      <el-button @click="fetchList">刷新</el-button>
      <div style="flex:1"></div>
      <el-dropdown :hide-on-click="true" trigger="click">
        <el-button type="primary">批量操作</el-button>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item @click="bulkApprove">批量通过</el-dropdown-item>
            <el-dropdown-item @click="bulkReject">批量拒绝</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
    <el-table :data="rows" border stripe @selection-change="onSelectionChange">
      <el-table-column type="selection" width="56" />
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="applicant_user_id" label="申请人ID" width="120" />
      <el-table-column label="状态" width="120">
        <template #default="{ row }">{{ toZh(row.status) }}</template>
      </el-table-column>
      <el-table-column prop="remark" label="申请说明" />
      <el-table-column label="材料" width="280">
        <template #default="{ row }">
          <div class="media-row">
            <template v-for="(u, i) in mediaList(row).slice(0,3)" :key="u">
              <div class="thumb" @click="openViewer(row, i)">
                <img :src="imgSrc(u)" alt="material" />
                <div v-if="i===2 && mediaList(row).length>3" class="more-mask">+{{ mediaList(row).length-3 }}</div>
              </div>
            </template>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="created_at" label="申请时间" width="180" />
      <el-table-column prop="reviewed_at" label="审核时间" width="180" />
      <el-table-column prop="reviewer_comment" label="审核备注" />
      <el-table-column label="操作" width="220">
        <template #default="{ row }">
          <el-button size="small" type="success" :disabled="String(row.status).toLowerCase()!=='pending'" @click="approve(row)">通过</el-button>
          <el-button size="small" type="warning" :disabled="String(row.status).toLowerCase()!=='pending'" @click="reject(row)">拒绝</el-button>
        </template>
      </el-table-column>
    </el-table>
    <ElImageViewer v-if="viewerOpen" :url-list="viewerList" :initial-index="viewerIndex" @close="viewerOpen=false" />
    <div class="pager">
      <el-pagination :current-page="page" :page-size="size" :total="total"
                     layout="prev, pager, next" @current-change="(p:number)=>{page=p;fetchList()}" />
    </div>
  </div>
  
  
</template>

<style scoped>
.page { padding: 12px; }
.toolbar { display:flex; align-items:center; gap:12px; margin-bottom: 12px; }
.pager { margin-top: 12px; display:flex; justify-content:flex-end; }
.media-row { display:flex; align-items:center; gap:8px; flex-wrap:nowrap; overflow:hidden; }
.thumb { position:relative; width:60px; height:60px; border-radius:6px; overflow:hidden; flex:0 0 auto; }
.thumb img { width:100%; height:100%; object-fit:cover; display:block; }
.more-mask { position:absolute; inset:0; background:rgba(0,0,0,0.45); color:#fff; display:flex; align-items:center; justify-content:center; font-weight:600; font-size:14px; }
</style>
