<script setup lang="ts">
import { ref, reactive, computed, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { toCsv, downloadText, parseCsv } from '../utils/csv'

export interface ColumnDef {
  key: string
  label?: string
  width?: number
}

export type FieldType = 'string' | 'text' | 'number' | 'decimal' | 'datetime' | 'json' | 'enum' | 'boolean' | 'password' | 'upload'

export interface FieldDef {
  key: string
  label: string
  type: FieldType
  required?: boolean
  enum?: string[]
  disabled?: boolean
}

export interface ServiceApi<T = any> {
  list: (params: any) => Promise<{ items: T[]; total: number }>
  create: (payload: Partial<T>) => Promise<any>
  update: (id: number, payload: Partial<T>) => Promise<any>
  delete: (id: number) => Promise<any>
}

export interface ActionDef {
  label: string
  type?: string
  onClick?: (row: any) => void
}

const props = defineProps<{
  title: string
  columns: ColumnDef[]
  formSchema: FieldDef[]
  service: ServiceApi
  rowKey?: string
  enableImport?: boolean
  enableExport?: boolean
  filters?: Array<{ key: string; type?: FieldType; label?: string; enum?: string[] }>
  // 可选：提交前转换payload，可用于将明文密码等映射为真实字段
  payloadTransform?: (payload: Record<string, any>, mode: 'create' | 'edit') => Record<string, any>
  extraActions?: (row: any) => ActionDef[]
}>()

const rowKey = computed(() => props.rowKey ?? 'id')

// 查询参数与列表数据
const query = reactive({
  page: 1,
  pageSize: 10,
  sortBy: props.columns[1]?.key ?? rowKey.value,
  sortOrder: 'asc' as 'asc' | 'desc',
  keyword: '',
  status: '' as string | undefined,
  createdFrom: '' as string | undefined,
  createdTo: '' as string | undefined
})
const dateRange = ref<[string, string] | null>(null)
const loading = ref(false)
const tableData = ref<any[]>([])
const total = ref(0)
const mediaVisible = ref(false)
const mediaList = ref<string[]>([])
const selectedRows = ref<any[]>([])
const bulkMenuVisible = ref(false)
const bulkStatusVisible = ref(false)
const bulkStatusValue = ref<string>('')
const statusOptions = computed(() => {
  const fs = props.formSchema.find(f=>f.key==='status' && f.type==='enum')
  const opt = fs?.enum || props.filters?.find(f=>f.key==='status')?.enum || []
  return opt as string[]
})

async function fetchList() {
  loading.value = true
  try {
    const params: any = { ...query }
    if (dateRange.value) {
      params.createdFrom = dateRange.value[0]
      params.createdTo = dateRange.value[1]
    }
    const { items, total: t } = await props.service.list(params)
    total.value = t
    const orderMult = query.sortOrder === 'asc' ? 1 : -1
    const key = query.sortBy
    const toNumOrStr = (v: any) => {
      if (typeof v === 'number') return v
      const ts = Date.parse(String(v))
      return isNaN(ts) ? String(v ?? '') : ts
    }
    const sorted = [...items].sort((a: any, b: any) => {
      const va = toNumOrStr(a?.[key])
      const vb = toNumOrStr(b?.[key])
      if (va === vb) return 0
      return (va > vb ? 1 : -1) * orderMult
    })
    const start = (query.page - 1) * query.pageSize
    if (sorted.length > query.pageSize && t <= sorted.length) {
      tableData.value = sorted.slice(start, start + query.pageSize)
    } else {
      tableData.value = sorted
    }
  } catch (e: any) {
    ElMessage.error(e?.message ?? '加载列表失败')
  } finally {
    loading.value = false
  }
}

watch(() => [query.page, query.pageSize], fetchList)

function onSearch() {
  query.page = 1
  fetchList()
}

function onReset() {
  query.keyword = ''
  query.status = ''
  dateRange.value = null
  onSearch()
}

function onSizeChange(size: number){ query.pageSize = size }
function onPageChange(page: number){ query.page = page }

function onSortChange(e: any){
  const order = e?.order === 'ascending' ? 'asc' : (e?.order === 'descending' ? 'desc' : query.sortOrder)
  const prop = e?.prop || query.sortBy
  query.sortBy = prop
  query.sortOrder = order as any
  query.page = 1
  fetchList()
}

function openMedia(row: any){
  const pick = (x: any) => {
    if (!x) return []
    if (Array.isArray(x)) return x
    try { const j = JSON.parse(String(x)); return Array.isArray(j)?j:Object.values(j||{}) } catch {}
    return String(x).split(/[\s,\n]+/).filter(Boolean)
  }
  const urls = [
    ...pick((row as any).media_urls),
    ...pick((row as any).media_merged_urls)
  ]
  mediaList.value = urls
  mediaVisible.value = true
}

function onSelectionChange(rows: any[]){ selectedRows.value = rows }
function openBulkMenu(){ bulkMenuVisible.value = true }
async function doBulkDelete(){
  if (!selectedRows.value.length) { ElMessage.warning('请先选择数据'); return }
  try {
    await ElMessageBox.confirm(`确认删除选中的${selectedRows.value.length}条记录吗？`, '提示', { type: 'warning' })
    loading.value = true
    const ids = selectedRows.value.map(r => r[rowKey.value])
    const results = await Promise.allSettled(ids.map((id:any)=>props.service.delete(Number(id))))
    const ok = results.filter(r=>r.status==='fulfilled').length
    const fail = results.length - ok
    if (ok) ElMessage.success(`已删除${ok}条${fail?`，失败${fail}条`:''}`)
    if (fail) ElMessage.error(`删除失败${fail}条`)
    fetchList()
  } catch {} finally {
    loading.value = false
    bulkMenuVisible.value = false
    selectedRows.value = []
  }
}
function openBulkUpdateStatus(){
  if (!selectedRows.value.length) { ElMessage.warning('请先选择数据'); return }
  if (!statusOptions.value.length) { ElMessage.warning('当前页面不支持批量更新状态'); return }
  bulkStatusValue.value = statusOptions.value[0] || ''
  bulkStatusVisible.value = true
  bulkMenuVisible.value = false
}
async function applyBulkStatus(){
  if (!bulkStatusValue.value) { ElMessage.warning('请选择状态'); return }
  try {
    loading.value = true
    const target = String(bulkStatusValue.value)
    const ids = selectedRows.value.map(r => r[rowKey.value])
    const results = await Promise.allSettled(ids.map((id:any)=>props.service.update(Number(id), { status: target })))
    const ok = results.filter(r=>r.status==='fulfilled').length
    const fail = results.length - ok
    if (ok) ElMessage.success(`已更新${ok}条${fail?`，失败${fail}条`:''}`)
    if (fail) ElMessage.error(`更新失败${fail}条`)
    fetchList()
  } catch {} finally {
    loading.value = false
    bulkStatusVisible.value = false
    selectedRows.value = []
  }
}

// 表单弹窗
const formVisible = ref(false)
const formMode = ref<'create' | 'edit'>('create')
const currentId = ref<number | null>(null)
const formModel = reactive<Record<string, any>>({})
const formRef = ref()

// upload 字段：每个字段维护独立的 fileList
const uploadLists = reactive<Record<string, any[]>>({})
function getUploadList(key: string){ if (!uploadLists[key]) uploadLists[key] = []; return uploadLists[key] }

function toUrlArray(v: any): string[] {
  if (!v) return []
  if (Array.isArray(v)) return v.filter(Boolean).map(String)
  if (typeof v === 'string') {
    const s = v.trim()
    if (!s) return []
    try { const j = JSON.parse(s); return Array.isArray(j) ? j.filter(Boolean).map(String) : [] } catch {}
    return s.split(/[\s,\n]+/).filter(Boolean)
  }
  try { const j = JSON.parse(String(v)); return Array.isArray(j) ? j.filter(Boolean).map(String) : [] } catch {}
  return []
}

function resetFormModel(){
  props.formSchema.forEach(f => {
    if (f.type === 'boolean') formModel[f.key] = false
    else if (f.type === 'upload') { formModel[f.key] = []; uploadLists[f.key] = [] }
    else formModel[f.key] = ''
  })
}
resetFormModel()

const formRules = computed(() => {
  const rules: Record<string, any> = {}
  props.formSchema.forEach((f) => {
    const r: any[] = []
    if (f.required) r.push({ required: true, message: `${f.label}为必填项`, trigger: 'blur' })
    if (f.type === 'upload') {
      r.push({ validator: (_: any, v: any, cb: any) => {
        const arr = Array.isArray(v) ? v : toUrlArray(v)
        if (f.required && (!arr || arr.length === 0)) return cb(new Error(`${f.label}至少上传一项`))
        cb()
      }, trigger: 'change' })
    }
    if (f.type === 'number' || f.type === 'decimal') {
      r.push({ validator: (_: any, v: any, cb: any) => {
        if (v === '' || v === null || v === undefined) return cb()
        const ok = f.type === 'number' ? /^-?\d+$/.test(String(v)) : /^-?\d+(\.\d+)?$/.test(String(v))
        ok ? cb() : cb(new Error(`${f.label}需为${f.type==='number'?'整数':'数字'}`))
      }, trigger: 'blur' })
    }
    if (f.type === 'enum' && f.enum?.length) {
      r.push({ validator: (_: any, v: any, cb: any) => {
        if (v === '' || v === undefined || v === null) return cb()
        props.formSchema.find(x=>x.key===f.key)?.enum?.includes(v) ? cb() : cb(new Error(`${f.label}取值不合法`))
      }, trigger: 'change' })
    }
    rules[f.key] = r
  })
  return rules
})

function openCreate(){
  formMode.value = 'create'
  currentId.value = null
  resetFormModel()
  // 初始化 upload 列表
  props.formSchema.filter(f=>f.type==='upload').forEach(f=>{ uploadLists[f.key] = [] })
  formVisible.value = true
}

function openEdit(row: any){
  formMode.value = 'edit'
  currentId.value = row[rowKey.value] as number
  resetFormModel()
  Object.assign(formModel, row)
  // 将已有的媒体字段转换为 fileList
  props.formSchema.filter(f=>f.type==='upload').forEach(f=>{
    const urls = toUrlArray((row as any)[f.key])
    formModel[f.key] = urls
    uploadLists[f.key] = urls.map((u, idx)=>({ name: `file_${idx+1}`, url: u }))
  })
  formVisible.value = true
}

async function submitForm(){
  const el = formRef.value as any
  try {
    await el.validate()
    let payload = { ...formModel }
    if (props.payloadTransform) {
      payload = props.payloadTransform(payload, formMode.value)
    }
    if (formMode.value === 'create') await props.service.create(payload)
    else if (currentId.value != null) await props.service.update(currentId.value, payload)
    ElMessage.success('保存成功')
    formVisible.value = false
    fetchList()
  } catch (e: any) {
    if (e?.message) ElMessage.error(e.message)
  }
}

// 自定义上传：调用后端 /api/files/upload，回写 URL 到对应字段
import { http } from '../api/http'
async function doUpload(file: File): Promise<string> {
  const fd = new FormData()
  fd.append('file', file)
  const resp = await http.post('/files/upload', fd, { headers: { 'Content-Type': 'multipart/form-data' } })
  const data = resp.data as any
  if (data && typeof data === 'object' && 'success' in data) {
    if (!data.success) throw new Error(data?.message || '上传失败')
    return String(data.data)
  }
  return String(data)
}
async function onUploadRequest(opt: any, key: string){
  try {
    const url = await doUpload(opt.file as File)
    const list = getUploadList(key)
    list.push({ name: opt.file?.name || 'image', url })
    const arr: string[] = Array.isArray(formModel[key]) ? formModel[key] : toUrlArray(formModel[key])
    formModel[key] = [...arr, url]
    opt.onSuccess?.(url)
  } catch (e: any) {
    opt.onError?.(e)
    ElMessage.error(e?.message || '上传失败')
  }
}
function onUploadRemove(file: any, key: string){
  const list = getUploadList(key)
  const url = file?.url
  const idx = list.findIndex((x:any)=>x.url===url)
  if (idx >= 0) list.splice(idx, 1)
  const arr: string[] = Array.isArray(formModel[key]) ? formModel[key] : toUrlArray(formModel[key])
  formModel[key] = arr.filter(u => u !== url)
}

async function removeRow(row: any){
  await ElMessageBox.confirm('确认删除该记录吗？', '提示', { type: 'warning' })
  try {
    await props.service.delete(row[rowKey.value])
    ElMessage.success('删除成功')
    fetchList()
  } catch (e: any) {
    ElMessage.error(e?.message ?? '删除失败')
  }
}

// CSV 导出/导入
function exportCsv(){
  const cols = props.columns.map(c=>c.key)
  const csv = toCsv(tableData.value, cols)
  downloadText(`${props.title}-导出.csv`, csv)
}

const importVisible = ref(false)
const importFile = ref<File|null>(null)
function downloadTemplate(){
  const fields = props.formSchema.map(f=>f.key)
  const csv = [fields.join(',')].join('\n')
  downloadText(`${props.title}-导入模板.csv`, csv)
}
async function doImport(){
  if (!importFile.value) return ElMessage.warning('请选择要导入的CSV文件')
  const { fields, data } = await parseCsv(importFile.value)
  const keys = props.formSchema.map(f=>f.key)
  const mismatch = fields.some((f,i)=>f!==keys[i])
  if (mismatch) return ElMessage.error('CSV字段与表结构不一致')
  for (const row of data){
    const payload: Record<string, any> = {}
    keys.forEach((k, idx)=> payload[k] = row[idx])
    await props.service.create(payload)
  }
  ElMessage.success('导入完成')
  importVisible.value = false
  fetchList()
}

// 初始化加载
fetchList()
</script>

<template>
  <div class="page-wrap" style="padding:16px;">
    <h2 class="mb16">{{ title }}</h2>
    <el-card class="mb16">
      <div class="filters">
        <el-input v-model="query.keyword" placeholder="关键词" clearable />
        <template v-if="props.filters?.some(f=>f.key==='status')">
          <el-select v-model="query.status" placeholder="状态" clearable>
            <el-option v-for="opt in (props.filters?.find(f=>f.key==='status')?.enum||[])" :key="opt" :label="opt" :value="opt" />
          </el-select>
        </template>
        <template v-if="(props.filters?.some(f=>f.key==='created_at')) || props.formSchema.some(f=>f.key==='created_at')">
          <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" />
        </template>
        <el-button type="primary" @click="onSearch">搜索</el-button>
        <el-button @click="onReset">重置</el-button>
        <div style="flex:1"></div>
        <el-dropdown :hide-on-click="true" trigger="click" v-model:visible="bulkMenuVisible">
          <el-button type="primary" @click="openBulkMenu">批量操作</el-button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click="doBulkDelete">批量删除</el-dropdown-item>
              <el-dropdown-item v-if="statusOptions.length" @click="openBulkUpdateStatus">批量更新状态</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
        <el-button v-if="enableExport" type="success" @click="exportCsv">导出CSV</el-button>
        <el-button v-if="enableImport" type="warning" @click="downloadTemplate">下载模板</el-button>
        <el-upload v-if="enableImport" :show-file-list="false" accept=".csv" :on-change="(f: any)=>{importFile=f.raw; importVisible=true}">
          <el-button type="warning">导入CSV</el-button>
        </el-upload>
        <el-button type="primary" @click="openCreate">新增</el-button>
      </div>
    </el-card>

    <el-card>
      <el-table ref="tableRef" :data="tableData" v-loading="loading" @sort-change="onSortChange" @selection-change="onSelectionChange" border :row-key="rowKey">
        <el-table-column type="selection" width="56" align="center" />
        <el-table-column v-for="col in columns.slice(1)" :key="col.key" :prop="col.key" :label="col.label || col.key" :width="col.width" sortable="custom" />
        <el-table-column label="操作" fixed="right" width="240">
          <template #default="{ row }">
            <el-button v-if="row.media_urls || row.media_merged_urls" link type="success" @click="openMedia(row)">媒体</el-button>
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="removeRow(row)">删除</el-button>
            <template v-for="act in (props.extraActions ? props.extraActions(row) : [])" :key="act.label">
              <el-button link :type="act.type || 'primary'" @click="act.onClick && act.onClick(row)">{{ act.label }}</el-button>
            </template>
          </template>
        </el-table-column>
      </el-table>
      <div class="mt12" style="display:flex; justify-content:flex-end;">
        <el-pagination
          background
          layout="total, sizes, prev, pager, next"
          :total="total"
          :page-sizes="[5,10,15,20]"
          v-model:page-size="query.pageSize"
          v-model:current-page="query.page"
          @size-change="onSizeChange"
          @current-change="onPageChange"
        />
      </div>
    </el-card>

    <el-dialog v-model="formVisible" :title="formMode==='create'?'新建':'编辑'" width="680px">
      <el-form ref="formRef" :model="formModel" :rules="formRules" label-width="120px">
        <template v-for="f in formSchema" :key="f.key">
          <el-form-item :label="f.label" :prop="f.key">
            <template v-if="f.type==='upload'">
              <el-upload
                :file-list="uploadLists[f.key]"
                list-type="picture-card"
                :http-request="(opt:any)=>onUploadRequest(opt, f.key)"
                :on-remove="(file:any)=>onUploadRemove(file, f.key)"
                :auto-upload="true"
                multiple
                accept="image/*"
              >
                <div style="width:100%;height:100%;display:flex;align-items:center;justify-content:center;">上传</div>
              </el-upload>
            </template>
            <template v-else>
              <component :is="
                f.type==='string'||f.type==='text'?'el-input':
                f.type==='number'?'el-input-number':
                f.type==='decimal'?'el-input':
                f.type==='datetime'?'el-date-picker':
                f.type==='json'?'el-input':
                f.type==='enum'?'el-select':
                f.type==='boolean'?'el-switch':'el-input'
              "
              v-model="formModel[f.key]"
              :type="f.type==='text'?'textarea':(f.type==='password'?'password':'text')"
              :rows="f.type==='text'?4:undefined"
              :disabled="f.disabled"
              :placeholder="`请输入${f.label}`"
              :value-on-clear="''"
              :min="f.type==='number'?0:undefined"
              :max="undefined"
              :controls="f.type==='number'"
              :step="f.type==='number'?1:undefined"
              :format="f.type==='datetime'?'YYYY-MM-DD HH:mm:ss':undefined"
              :value-format="f.type==='datetime'?'YYYY-MM-DD HH:mm:ss':undefined"
              >
                <el-option v-if="f.type==='enum'" v-for="opt in (f.enum||[])" :key="opt" :label="opt" :value="opt" />
              </component>
            </template>
          </el-form-item>
        </template>
      </el-form>
      <template #footer>
        <div class="action-bar right">
          <el-button @click="formVisible=false">取消</el-button>
          <el-button type="primary" @click="submitForm">保存</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="mediaVisible" title="媒体资源" width="720px">
      <div style="display:flex;flex-wrap:wrap;gap:12px;min-height:120px;">
        <template v-if="mediaList.length">
          <template v-for="src in mediaList" :key="src">
            <template v-if="/\.(png|jpg|jpeg|gif|webp|bmp)$/i.test(src)">
              <img :src="src" style="width:160px;height:120px;object-fit:cover;border:1px solid #eee;border-radius:6px;" />
            </template>
            <template v-else-if="/\.(mp4|webm|ogg)$/i.test(src)">
              <video :src="src" controls style="width:220px;height:140px;border:1px solid #eee;border-radius:6px;"></video>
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
      <template #footer>
        <div class="action-bar right">
          <el-button @click="mediaVisible=false">关闭</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="importVisible" title="导入CSV" width="520px">
      <p class="mb8">CSV首行需为字段名，顺序与数据库表一致。</p>
      <div class="action-bar">
        <el-button type="warning" @click="downloadTemplate">下载模板</el-button>
        <el-button type="primary" @click="doImport">开始导入</el-button>
      </div>
    </el-dialog>

    <el-dialog v-model="bulkStatusVisible" title="批量更新状态" width="420px">
      <el-select v-model="bulkStatusValue" placeholder="请选择状态" style="width: 100%">
        <el-option v-for="opt in statusOptions" :key="opt" :label="opt" :value="opt" />
      </el-select>
      <template #footer>
        <div class="action-bar right">
          <el-button @click="bulkStatusVisible=false">取消</el-button>
          <el-button type="primary" @click="applyBulkStatus">确定</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.page-wrap h2{ font-size: 18px; margin: 0; }
</style>
