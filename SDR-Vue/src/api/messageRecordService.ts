import { http } from './http'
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
    created_at: m.createdAt,
    updated_at: m.updatedAt
  }
}

export async function listMessageRecords(params: MessageRecordQueryParams){
  const resp = await http.get(`${base}/getAll`)
  const result = resp.data as any
  const payload = result?.data ?? result
  const list = (payload ?? []) as any[]
  const items = list.map(fromServer)
  const total = items.length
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
  const data = result?.data ?? result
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
    deliveredAt: payload.delivered_at
  }
  const resp = await http.put(`${base}/update/${id}`, body)
  const result = resp.data as any
  const data = result?.data ?? result
  return fromServer(data)
}
export async function deleteMessageRecord(id: number){
  const resp = await http.delete(`${base}/delete/${id}`)
  const result = resp.data as any
  return result?.data ?? result
}