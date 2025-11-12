import { http } from './http'
import type { MessageRecord, MessageRecordQueryParams } from '../types/message_record'
import type { PagedResult } from '../types/user'

const base = '/messages'

export async function listMessageRecords(params: MessageRecordQueryParams){
  const { data } = await http.get<PagedResult<MessageRecord>>(base, { params })
  return data
}
export async function createMessageRecord(payload: Partial<MessageRecord>){
  const { data } = await http.post(base, payload)
  return data
}
export async function updateMessageRecord(id: number, payload: Partial<MessageRecord>){
  const { data } = await http.put(`${base}/${id}`, payload)
  return data
}
export async function deleteMessageRecord(id: number){
  const { data } = await http.delete(`${base}/${id}`)
  return data
}