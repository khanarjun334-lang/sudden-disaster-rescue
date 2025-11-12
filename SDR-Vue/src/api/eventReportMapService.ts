import { http } from './http'
import type { DisasterEventReportMap, DisasterEventReportQueryParams } from '../types/disaster_event_report'
import type { PagedResult } from '../types/user'

const base = '/event-report-map'

export async function listEventReportMap(params: DisasterEventReportQueryParams){
  const { data } = await http.get<PagedResult<DisasterEventReportMap>>(base, { params })
  return data
}
export async function createEventReportMap(payload: Partial<DisasterEventReportMap>){
  const { data } = await http.post(base, payload)
  return data
}
export async function updateEventReportMap(id: number, payload: Partial<DisasterEventReportMap>){
  const { data } = await http.put(`${base}/${id}`, payload)
  return data
}
export async function deleteEventReportMap(id: number){
  const { data } = await http.delete(`${base}/${id}`)
  return data
}