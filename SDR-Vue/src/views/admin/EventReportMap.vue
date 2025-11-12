<script setup lang="ts">
import AdminCrudPage from '../../components/AdminCrudPage.vue'
import { listEventReportMap, createEventReportMap, updateEventReportMap, deleteEventReportMap } from '../../api/eventReportMapService'
import type { DisasterEventReportMap } from '../../types/disaster_event_report'

const columns = [
  { key: 'id', label: 'ID', width: 80 },
  { key: 'event_id', label: '事件ID', width: 100 },
  { key: 'report_id', label: '上报ID', width: 100 },
  { key: 'created_at', label: '创建时间', width: 160 }
]

const formSchema = [
  { key: 'id', label: 'ID', type: 'number', disabled: true },
  { key: 'event_id', label: '事件ID', type: 'number', required: true },
  { key: 'report_id', label: '上报ID', type: 'number', required: true },
  { key: 'created_at', label: '创建时间', type: 'datetime', disabled: true }
]

const service = {
  list: (params: any) => listEventReportMap(params),
  create: (payload: Partial<DisasterEventReportMap>) => createEventReportMap(payload),
  update: (id: number, payload: Partial<DisasterEventReportMap>) => updateEventReportMap(id, payload),
  delete: (id: number) => deleteEventReportMap(id)
}
</script>

<template>
  <AdminCrudPage
    title="事件-上报映射"
    :columns="columns"
    :form-schema="formSchema"
    :service="service"
    :enable-import="true"
    :enable-export="true"
  />

</template>

<style scoped></style>