import { http } from './http'
import type { DisasterReport, DisasterReportQueryParams } from '../types/disaster_report'
import type { PagedResult } from '../types/user'

const base = '/reports'

export async function listReports(params: DisasterReportQueryParams){
  const { data } = await http.get<PagedResult<DisasterReport>>(base, { params })
  return data
}
export async function createReport(payload: Partial<DisasterReport>){
  const { data } = await http.post(base, payload)
  return data
}
export async function updateReport(id: number, payload: Partial<DisasterReport>){
  const { data } = await http.put(`${base}/${id}`, payload)
  return data
}
export async function deleteReport(id: number){
  const { data } = await http.delete(`${base}/${id}`)
  return data
}