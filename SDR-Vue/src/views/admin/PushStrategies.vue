<script setup lang="ts">
import AdminCrudPage from '../../components/AdminCrudPage.vue'
import { listStrategies, createStrategy, updateStrategy, deleteStrategy } from '../../api/strategyService'
import type { PushStrategy } from '../../types/push_strategy'
import type { MessageChannel } from '../../types/message_template'
import { ref, onMounted, computed } from 'vue'
import { listUsers } from '../../api/userService'
import { listTemplates } from '../../api/templateService'
import { ElMessage } from 'element-plus'

const channelEnum: MessageChannel[] = ['站内通知','平台公告','短信','电子邮件']
const roleEnum = ['管理员','志愿者','队伍成员','用户']
const users = ref<any[]>([])
const templates = ref<any[]>([])
const userEnum = computed(() => users.value.map(u => `${u.id}:${u.username}`))
const templateEnum = computed(() => templates.value.map(t => `${t.id}:${t.title}`))
const optionsLoading = ref(false)

onMounted(async () => {
  optionsLoading.value = true
  ElMessage.info('正在加载用户与模板选项…')
  try {
    const respUsers = await listUsers({ page: 1, pageSize: 1000 })
    users.value = respUsers.items
  } catch { ElMessage.warning('用户选项加载失败') }
  try {
    const respTpls = await listTemplates({} as any)
    templates.value = respTpls.items
  } catch { ElMessage.warning('模板选项加载失败') }
  optionsLoading.value = false
})

const columns = [
  { key: 'id', label: 'ID', width: 80 },
  { key: 'role', label: '角色', width: 120 },
  { key: 'user_id', label: '用户ID', width: 100 },
  { key: 'template_id', label: '模板ID', width: 100 },
  { key: 'channel', label: '渠道', width: 120 },
  { key: 'created_at', label: '创建时间', width: 160 },
  { key: 'updated_at', label: '更新时间', width: 160 }
]

const formSchema = computed(() => ([
  { key: 'id', label: 'ID', type: 'number', disabled: true },
  { key: 'role', label: '角色', type: 'enum', enum: roleEnum },
  { key: 'user_id', label: '用户', type: 'enum', enum: userEnum.value },
  { key: 'template_id', label: '模板', type: 'enum', enum: templateEnum.value, required: true },
  // 渠道由模板决定，移除选择控件
  { key: 'created_at', label: '创建时间', type: 'datetime', disabled: true },
  { key: 'updated_at', label: '更新时间', type: 'datetime', disabled: true }
]))

const service = {
  list: (params: any) => listStrategies(params),
  create: (payload: Partial<PushStrategy>) => {
    const p: any = { ...payload }
    if (typeof p.user_id === 'string') {
      p.user_id = Number(String(p.user_id).split(':')[0]) || null
      if (p.user_id) p.role = null
    }
    if (typeof p.template_id === 'string') {
      p.template_id = Number(String(p.template_id).split(':')[0]) || 0
    }
    return createStrategy(p)
  },
  update: (id: number, payload: Partial<PushStrategy>) => {
    const p: any = { ...payload }
    if (typeof p.user_id === 'string') {
      p.user_id = Number(String(p.user_id).split(':')[0]) || null
      if (p.user_id) p.role = null
    }
    if (typeof p.template_id === 'string') {
      p.template_id = Number(String(p.template_id).split(':')[0]) || 0
    }
    return updateStrategy(id, p)
  },
  delete: (id: number) => deleteStrategy(id)
}
</script>

<template>
  <AdminCrudPage
    title="推送策略"
    :columns="columns"
    :form-schema="formSchema"
    :service="service"
    :enable-import="true"
    :enable-export="true"
  />
</template>

<style scoped></style>