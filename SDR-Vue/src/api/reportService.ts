import { http } from './http'
import { ensureOk, parseList, parseData } from './payload'
import type { DisasterReport, DisasterReportQueryParams } from '../types/disaster_report'
import type { PagedResult } from '../types/user'

const base = '/reports'

function reportStatusZh(s: any){
  const v = String(s ?? '').trim()
  const map: Record<string,string> = {
    '已处置完成': '已完成'
  }
  return map[v] || v
}

function reportStatusToServer(s: any){
  const v = String(s ?? '').trim()
  const map: Record<string,string> = {
    '已完成': '已处置完成'
  }
  return map[v] || v
}

function fromServer(r: any): DisasterReport {
  return {
    id: r.id,
    reporter_user_id: r.reporter?.id ?? null,
    template_code: r.templateCode ?? null,
    title: r.title,
    description: r.description ?? null,
    level: r.level,
    latitude: r.latitude,
    longitude: r.longitude,
    address: r.address ?? null,
    media_urls: r.mediaUrls ?? null,
    status: reportStatusZh(r.status),
    created_at: r.createdAt,
    updated_at: r.updatedAt
  }
}

export async function listReports(params: DisasterReportQueryParams){
  const resp = await http.get(`${base}/getAll`)
  const result = resp.data as any
  ensureOk(result)
  const { list, total } = parseList(result)
  const items = list.map(fromServer)
  return { items, total } as PagedResult<DisasterReport>
}
export async function createReport(payload: Partial<DisasterReport>){
  const media = Array.isArray(payload.media_urls) ? JSON.stringify(payload.media_urls) : payload.media_urls
  const body = {
    id: payload.id,
    reporter: payload.reporter_user_id ? { id: payload.reporter_user_id } : undefined,
    templateCode: payload.template_code,
    title: payload.title,
    description: payload.description,
    level: payload.level,
    latitude: payload.latitude,
    longitude: payload.longitude,
    address: payload.address,
    mediaUrls: media,
    status: reportStatusToServer(payload.status)
  }
  const resp = await http.post(`${base}/create`, body)
  const result = resp.data as any
  ensureOk(result)
  const data = parseData(result)
  return fromServer(data)
}
export async function updateReport(id: number, payload: Partial<DisasterReport>){
  const media = Array.isArray(payload.media_urls) ? JSON.stringify(payload.media_urls) : payload.media_urls
  const body = {
    id,
    reporter: payload.reporter_user_id ? { id: payload.reporter_user_id } : undefined,
    templateCode: payload.template_code,
    title: payload.title,
    description: payload.description,
    level: payload.level,
    latitude: payload.latitude,
    longitude: payload.longitude,
    address: payload.address,
    mediaUrls: media,
    status: reportStatusToServer(payload.status)
  }
  const resp = await http.put(`${base}/update/${id}`, body)
  const result = resp.data as any
  ensureOk(result)
  const data = parseData(result)
  return fromServer(data)
}
export async function deleteReport(id: number){
  const resp = await http.delete(`${base}/delete/${id}`)
  const result = resp.data as any
  ensureOk(result)
  return parseData(result)
}
