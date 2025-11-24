<script setup lang="ts">
import AdminCrudPage from '../../components/AdminCrudPage.vue'
import { listEvents, createEvent, updateEvent, deleteEvent } from '../../api/eventService'
import type { DisasterEvent, EventStatus } from '../../types/disaster_event'
import { useRouter } from 'vue-router'

const statusEnum: EventStatus[] = ['已创建待处置', '处置进行中', '已处置完成待关闭', '已关闭并归档']

const columns = [
  { key: 'id', label: 'ID', width: 80 },
  { key: 'title', label: '标题' },
  { key: 'ai_level', label: 'AI等级', width: 90 },
  { key: 'center_latitude', label: '中心纬度', width: 110 },
  { key: 'center_longitude', label: '中心经度', width: 110 },
  { key: 'alert_radius_m', label: '警戒半径(m)', width: 120 },
  { key: 'intensity', label: '强度', width: 90 },
  { key: 'status', label: '状态', width: 110 },
  { key: 'created_at', label: '创建时间', width: 160 },
  { key: 'updated_at', label: '更新时间', width: 160 }
]

const formSchema = [
  { key: 'id', label: 'ID', type: 'number', disabled: true },
  { key: 'title', label: '标题', type: 'string', required: true },
  { key: 'ai_level', label: 'AI等级', type: 'number', required: true },
  { key: 'center_latitude', label: '中心纬度', type: 'decimal', required: true },
  { key: 'center_longitude', label: '中心经度', type: 'decimal', required: true },
  { key: 'alert_radius_m', label: '警戒半径(m)', type: 'number', required: true },
  { key: 'intensity', label: '强度', type: 'number', required: true },
  { key: 'media_merged_urls', label: '媒体整合', type: 'json' },
  { key: 'verified_by_user_id', label: '审核人ID', type: 'number' },
  { key: 'verified_at', label: '审核时间', type: 'datetime' },
  { key: 'verify_source', label: '来源', type: 'string' },
  { key: 'status', label: '状态', type: 'enum', enum: statusEnum, required: true },
  { key: 'created_at', label: '创建时间', type: 'datetime', disabled: true },
  { key: 'updated_at', label: '更新时间', type: 'datetime', disabled: true }
]

const service = {
  list: (params: any) => listEvents(params),
  create: (payload: Partial<DisasterEvent>) => createEvent(payload),
  update: (id: number, payload: Partial<DisasterEvent>) => updateEvent(id, payload),
  delete: (id: number) => deleteEvent(id)
}

const filters = [ { key: 'status', enum: statusEnum } ]

const router = useRouter()
function extraActions(row: any){
  return [
    { label: '详情', type: 'primary', onClick: () => router.push({ name: 'EventDetail', params: { id: row.id } }) }
  ]
}
</script>

<template>
  <AdminCrudPage
    title="灾情详情"
    :columns="columns"
    :form-schema="formSchema"
    :service="service"
    :filters="filters"
    :extra-actions="extraActions"
    :enable-import="true"
    :enable-export="true"
  />
</template>

<style scoped>
</style>
