<script setup lang="ts">
import AdminCrudPage from '../../components/AdminCrudPage.vue'
import { listReports, createReport, updateReport, deleteReport } from '../../api/reportService'
import type { DisasterReport, ReportStatus } from '../../types/disaster_report'

const statusEnum: ReportStatus[] = ['待审核待验证', '已验证为有效', '已分派处理', '已处置完成', '已驳回无效上报']

const columns = [
  { key: 'id', label: 'ID', width: 80 },
  { key: 'reporter_user_id', label: '上报人ID', width: 100 },
  { key: 'template_code', label: '模板编码', width: 120 },
  { key: 'title', label: '标题' },
  { key: 'level', label: '等级', width: 80 },
  { key: 'latitude', label: '纬度', width: 100 },
  { key: 'longitude', label: '经度', width: 100 },
  { key: 'status', label: '状态', width: 110 },
  { key: 'created_at', label: '创建时间', width: 160 },
  { key: 'updated_at', label: '更新时间', width: 160 }
]

const formSchema = [
  { key: 'id', label: 'ID', type: 'number', disabled: true },
  { key: 'reporter_user_id', label: '上报人ID', type: 'number', required: true },
  { key: 'template_code', label: '模板编码', type: 'string' },
  { key: 'title', label: '标题', type: 'string', required: true },
  { key: 'description', label: '描述', type: 'text' },
  { key: 'level', label: '等级', type: 'number', required: true },
  { key: 'latitude', label: '纬度', type: 'decimal', required: true },
  { key: 'longitude', label: '经度', type: 'decimal', required: true },
  { key: 'address', label: '地址', type: 'string' },
  { key: 'media_urls', label: '媒体资源', type: 'upload' },
  { key: 'status', label: '状态', type: 'enum', enum: statusEnum, required: true },
  { key: 'created_at', label: '创建时间', type: 'datetime', disabled: true },
  { key: 'updated_at', label: '更新时间', type: 'datetime', disabled: true }
]

import { useAuthStore } from '@/stores/auth'
const auth = useAuthStore()

const service = {
  list: (params: any) => listReports(params),
  create: (payload: Partial<DisasterReport>) => createReport(payload),
  update: (id: number, payload: Partial<DisasterReport>) => updateReport(id, payload),
  delete: (id: number) => deleteReport(id)
}

const filters = [ { key: 'status', enum: statusEnum } ]

// 把上传得到的 URL 数组序列化为 JSON 字符串，并自动补齐上报人ID
function payloadTransform(payload: Record<string, any>, mode: 'create'|'edit'){
  const out = { ...payload }
  if (Array.isArray(out.media_urls)) {
    out.media_urls = out.media_urls.length ? JSON.stringify(out.media_urls) : null
  } else if (typeof out.media_urls === 'string' && out.media_urls.trim() === '') {
    out.media_urls = null
  }
  if (!out.reporter_user_id && auth?.userId != null) out.reporter_user_id = auth.userId as any
  return out
}
</script>

<template>
  <AdminCrudPage
    title="灾情上报"
    :columns="columns"
    :form-schema="formSchema"
    :service="service"
    :filters="filters"
    :enable-import="true"
    :enable-export="true"
    :payload-transform="payloadTransform"
  />
</template>

<style scoped></style>