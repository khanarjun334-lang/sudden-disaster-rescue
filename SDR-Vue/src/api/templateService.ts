import { http } from './http'
import type { MessageTemplate, MessageTemplateQueryParams } from '../types/message_template'
import type { PagedResult } from '../types/user'

const base = '/templates'

export async function listTemplates(params: MessageTemplateQueryParams){
  const { data } = await http.get<PagedResult<MessageTemplate>>(base, { params })
  return data
}
export async function createTemplate(payload: Partial<MessageTemplate>){
  const { data } = await http.post(base, payload)
  return data
}
export async function updateTemplate(id: number, payload: Partial<MessageTemplate>){
  const { data } = await http.put(`${base}/${id}`, payload)
  return data
}
export async function deleteTemplate(id: number){
  const { data } = await http.delete(`${base}/${id}`)
  return data
}