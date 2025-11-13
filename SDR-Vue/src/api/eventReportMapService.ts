import { http } from './http'
import type { DisasterEventReportMap, DisasterEventReportQueryParams } from '../types/disaster_event_report'
import type { PagedResult } from '../types/user'

const base = '/event-reports'

function fromServer(m: any): DisasterEventReportMap {
  return {
    id: m.id,
    event_id: m.event?.id ?? 0,
    report_id: m.report?.id ?? 0,
    created_at: m.createdAt
  }
}

export async function listEventReportMap(params: DisasterEventReportQueryParams){
  const resp = await http.get(`${base}/getAll`)
  const result = resp.data as any
  const payload = result?.data ?? result
  const list = (payload ?? []) as any[]
  const items = list.map(fromServer)
  const total = items.length
  return { items, total } as PagedResult<DisasterEventReportMap>
}
export async function createEventReportMap(payload: Partial<DisasterEventReportMap>){
  const body = {
    id: payload.id,
    event: payload.event_id ? { id: payload.event_id } : undefined,
    report: payload.report_id ? { id: payload.report_id } : undefined
  }
  const resp = await http.post(`${base}/create`, body)
  const result = resp.data as any
  const data = result?.data ?? result
  return fromServer(data)
}
export async function updateEventReportMap(id: number, payload: Partial<DisasterEventReportMap>){
  const body = {
    id,
    event: payload.event_id ? { id: payload.event_id } : undefined,
    report: payload.report_id ? { id: payload.report_id } : undefined
  }
  const resp = await http.put(`${base}/update/${id}`, body)
  const result = resp.data as any
  const data = result?.data ?? result
  return fromServer(data)
}
export async function deleteEventReportMap(id: number){
  const resp = await http.delete(`${base}/delete/${id}`)
  const result = resp.data as any
  return result?.data ?? result
}