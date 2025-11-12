<script setup lang="ts">
import AdminCrudPage from '../../components/AdminCrudPage.vue'
import { listReports, createReport, updateReport, deleteReport } from '../../api/reportService'
import type { DisasterReport, ReportStatus } from '../../types/disaster_report'

const statusEnum: ReportStatus[] = ['pending', 'verified', 'assigned', 'resolved', 'rejected']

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
  { key: 'media_urls', label: '媒体地址', type: 'json' },
  { key: 'status', label: '状态', type: 'enum', enum: statusEnum, required: true },
  { key: 'created_at', label: '创建时间', type: 'datetime', disabled: true },
  { key: 'updated_at', label: '更新时间', type: 'datetime', disabled: true }
]

const service = {
  list: (params: any) => listReports(params),
  create: (payload: Partial<DisasterReport>) => createReport(payload),
  update: (id: number, payload: Partial<DisasterReport>) => updateReport(id, payload),
  delete: (id: number) => deleteReport(id)
}

const filters = [ { key: 'status', enum: statusEnum } ]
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
  />
</template>

<style scoped></style>