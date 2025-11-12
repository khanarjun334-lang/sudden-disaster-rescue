<script setup lang="ts">
import { ref, reactive, computed, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { toCsv, downloadText, parseCsv } from '../utils/csv'

export interface ColumnDef {
  key: string
  label?: string
  width?: number
}

export type FieldType = 'string' | 'text' | 'number' | 'decimal' | 'datetime' | 'json' | 'enum' | 'boolean' | 'password'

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
}>()

const rowKey = computed(() => props.rowKey ?? 'id')

// 查询参数与列表数据
const query = reactive({
  page: 1,
  pageSize: 10,
  sortBy: props.columns[0]?.key ?? rowKey.value,
  sortOrder: 'desc' as 'asc' | 'desc',
  keyword: '',
  status: '' as string | undefined,
  createdFrom: '' as string | undefined,
  createdTo: '' as string | undefined
})
const dateRange = ref<[string, string] | null>(null)
const loading = ref(false)
const tableData = ref<any[]>([])
const total = ref(0)

async function fetchList() {
  loading.value = true
  try {
    const params: any = { ...query }
    if (dateRange.value) {
      params.createdFrom = dateRange.value[0]
      params.createdTo = dateRange.value[1]
    }
    const { items, total: t } = await props.service.list(params)
    tableData.value = items
    total.value = t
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

// 表单弹窗
const formVisible = ref(false)
const formMode = ref<'create' | 'edit'>('create')
const currentId = ref<number | null>(null)
const formModel = reactive<Record<string, any>>({})
const formRef = ref()

function resetFormModel(){
  props.formSchema.forEach(f => {
    if (f.type === 'boolean') formModel[f.key] = false
    else formModel[f.key] = ''
  })
}
resetFormModel()

const formRules = computed(() => {
  const rules: Record<string, any> = {}
  props.formSchema.forEach((f) => {
    const r: any[] = []
    if (f.required) r.push({ required: true, message: `${f.label}为必填项`, trigger: 'blur' })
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
  formVisible.value = true
}

function openEdit(row: any){
  formMode.value = 'edit'
  currentId.value = row[rowKey.value] as number
  resetFormModel()
  Object.assign(formModel, row)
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

async function removeRow(row: any){
  await ElMessageBox.confirm('确认删除该记录吗？', '提示', { type: 'warning' })
  await props.service.delete(row[rowKey.value])
  ElMessage.success('删除成功')
  fetchList()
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
        <el-button v-if="enableExport" type="success" @click="exportCsv">导出CSV</el-button>
        <el-button v-if="enableImport" type="warning" @click="downloadTemplate">下载模板</el-button>
        <el-upload v-if="enableImport" :show-file-list="false" accept=".csv" :on-change="(f: any)=>{importFile=f.raw; importVisible=true}">
          <el-button type="warning">导入CSV</el-button>
        </el-upload>
        <el-button type="primary" @click="openCreate">新建</el-button>
      </div>
    </el-card>

    <el-card>
      <el-table :data="tableData" v-loading="loading" @sort-change="fetchList" border>
        <el-table-column v-for="col in columns" :key="col.key" :prop="col.key" :label="col.label || col.key" :width="col.width" sortable="custom" />
        <el-table-column label="操作" fixed="right" width="180">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="removeRow(row)">删除</el-button>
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

    <el-dialog v-model="importVisible" title="导入CSV" width="520px">
      <p class="mb8">CSV首行需为字段名，顺序与数据库表一致。</p>
      <div class="action-bar">
        <el-button type="warning" @click="downloadTemplate">下载模板</el-button>
        <el-button type="primary" @click="doImport">开始导入</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<style scoped>
.page-wrap h2{ font-size: 18px; margin: 0; }
</style>