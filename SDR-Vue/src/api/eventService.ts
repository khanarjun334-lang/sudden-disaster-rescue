import { http } from './http'
import { ensureOk, parseList, parseData } from './payload'
import type { DisasterEvent, DisasterEventQueryParams } from '../types/disaster_event'
import type { PagedResult } from '../types/user'

const base = '/events'

function statusZh(s: any){
  const v = String(s ?? '').trim()
  const map: Record<string,string> = {
    '已创建待处置': '待确认',
    '处置进行中': '执行中',
    '已处置完成待关闭': '已完成',
    '已关闭并归档': '已完成'
  }
  return map[v] || v
}

function fromServer(e: any): DisasterEvent {
  return {
    id: e.id,
    title: e.title,
    ai_level: e.aiLevel,
    center_latitude: e.centerLatitude,
    center_longitude: e.centerLongitude,
    alert_radius_m: e.alertRadiusM,
    intensity: e.intensity,
    media_merged_urls: e.mediaMergedUrls ?? null,
    verified_by_user_id: e.verifiedByUser?.id ?? null,
    verified_at: e.verifiedAt ?? null,
    verify_source: e.verifySource ?? null,
    status: statusZh(e.status),
    created_at: e.createdAt,
    updated_at: e.updatedAt
  }
}

function statusToServer(s: any){
  const v = String(s ?? '').trim()
  const map: Record<string,string> = {
    '待确认': '已创建待处置',
    '执行中': '处置进行中',
    '已完成': '已处置完成待关闭',
    '已归档': '已关闭并归档'
  }
  return map[v] || v
}

export async function listEvents(params: DisasterEventQueryParams){
  const resp = await http.get(`${base}/getAll`)
  const result = resp.data as any
  ensureOk(result)
  const { list, total } = parseList(result)
  const items = list.map(fromServer)
  return { items, total } as PagedResult<DisasterEvent>
}
export async function createEvent(payload: Partial<DisasterEvent>){
  const body = {
    id: payload.id,
    title: payload.title,
    aiLevel: payload.ai_level,
    centerLatitude: payload.center_latitude,
    centerLongitude: payload.center_longitude,
    alertRadiusM: payload.alert_radius_m,
    intensity: payload.intensity,
    mediaMergedUrls: payload.media_merged_urls,
    verifiedByUser: payload.verified_by_user_id ? { id: payload.verified_by_user_id } : undefined,
    verifiedAt: payload.verified_at,
    verifySource: payload.verify_source,
    status: statusToServer(payload.status)
  }
  const resp = await http.post(`${base}/create`, body)
  const result = resp.data as any
  const data = result?.data ?? result
  return fromServer(data)
}
export async function updateEvent(id: number, payload: Partial<DisasterEvent>){
  const body = {
    id,
    title: payload.title,
    aiLevel: payload.ai_level,
    centerLatitude: payload.center_latitude,
    centerLongitude: payload.center_longitude,
    alertRadiusM: payload.alert_radius_m,
    intensity: payload.intensity,
    mediaMergedUrls: payload.media_merged_urls,
    verifiedByUser: payload.verified_by_user_id ? { id: payload.verified_by_user_id } : undefined,
    verifiedAt: payload.verified_at,
    verifySource: payload.verify_source,
    status: statusToServer(payload.status)
  }
  const resp = await http.put(`${base}/update/${id}`, body)
  const result = resp.data as any
  const data = result?.data ?? result
  return fromServer(data)
}
export async function deleteEvent(id: number){
  const resp = await http.delete(`${base}/delete/${id}`)
  const result = resp.data as any
  return result?.data ?? result
}
