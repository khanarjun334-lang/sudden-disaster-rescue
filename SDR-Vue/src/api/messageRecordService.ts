import { http } from './http'
import { ensureOk, parseList, parseData } from './payload'
import type { MessageRecord, MessageRecordQueryParams } from '../types/message_record'
import type { PagedResult } from '../types/user'

const base = '/message-records'

function fromServer(m: any): MessageRecord {
  return {
    id: m.id,
    scene_code: m.sceneCode,
    channel: m.channel,
    title: m.title,
    content: m.content,
    audience_type: m.audienceType,
    receiver_user_id: m.receiverUser?.id ?? null,
    status: m.status,
    trace_id: m.traceId ?? null,
    sent_at: m.sentAt ?? null,
    delivered_at: m.deliveredAt ?? null,
    is_deleted: m.isDeleted ? 1 : 0,
    created_at: m.createdAt,
    updated_at: m.updatedAt
  }
}

export async function listMessageRecords(params: MessageRecordQueryParams){
  const resp = await http.get(`${base}/getAll`)
  const result = resp.data as any
  ensureOk(result)
  const { list, total } = parseList(result)
  const items = list.map(fromServer)
  return { items, total } as PagedResult<MessageRecord>
}
export async function createMessageRecord(payload: Partial<MessageRecord>){
  const body = {
    id: payload.id,
    sceneCode: payload.scene_code,
    channel: payload.channel,
    title: payload.title,
    content: payload.content,
    audienceType: payload.audience_type,
    receiverUser: payload.receiver_user_id ? { id: payload.receiver_user_id } : undefined,
    status: payload.status,
    traceId: payload.trace_id,
    sentAt: payload.sent_at,
    deliveredAt: payload.delivered_at
  }
  const resp = await http.post(`${base}/create`, body)
  const result = resp.data as any
  ensureOk(result)
  const data = parseData(result)
  return fromServer(data)
}
export async function updateMessageRecord(id: number, payload: Partial<MessageRecord>){
  const body = {
    id,
    sceneCode: payload.scene_code,
    channel: payload.channel,
    title: payload.title,
    content: payload.content,
    audienceType: payload.audience_type,
    receiverUser: payload.receiver_user_id ? { id: payload.receiver_user_id } : undefined,
    status: payload.status,
    traceId: payload.trace_id,
    sentAt: payload.sent_at,
    deliveredAt: payload.delivered_at,
    isDeleted: payload.is_deleted ? true : false
  }
  const resp = await http.put(`${base}/update/${id}`, body)
  const result = resp.data as any
  ensureOk(result)
  const data = parseData(result)
  return fromServer(data)
}
export async function deleteMessageRecord(id: number){
  const resp = await http.delete(`${base}/delete/${id}`)
  const result = resp.data as any
  ensureOk(result)
  return parseData(result)
}

export async function markDeliveredMessageRecord(id: number){
  const resp = await http.post(`${base}/status/delivered/${id}`)
  const result = resp.data as any
  ensureOk(result)
}

export async function softDeleteMessageRecord(id: number){
  const resp = await http.post(`${base}/soft-delete/${id}`)
  const result = resp.data as any
  ensureOk(result)
}

export async function markAllDeliveredMy(){
  const resp = await http.post(`${base}/status/mark-all-delivered`)
  const result = resp.data as any
  ensureOk(result)
  return parseData(result)
}