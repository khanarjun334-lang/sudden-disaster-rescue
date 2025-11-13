import { http } from './http'
import type { MessageTemplate, MessageTemplateQueryParams } from '../types/message_template'
import type { PagedResult } from '../types/user'

const base = '/message-templates'

function fromServer(t: any): MessageTemplate {
  return {
    id: t.id,
    code: t.code,
    channel: t.channel,
    title: t.title,
    content_template: t.contentTemplate,
    enabled: t.enabled ? 1 : 0,
    created_at: t.createdAt,
    updated_at: t.updatedAt
  }
}

export async function listTemplates(params: MessageTemplateQueryParams){
  const resp = await http.get(`${base}/getAll`)
  const result = resp.data as any
  const payload = result?.data ?? result
  const list = (payload ?? []) as any[]
  const items = list.map(fromServer)
  const total = items.length
  return { items, total } as PagedResult<MessageTemplate>
}
export async function createTemplate(payload: Partial<MessageTemplate>){
  const body = {
    id: payload.id,
    code: payload.code,
    channel: payload.channel,
    title: payload.title,
    contentTemplate: payload.content_template,
    enabled: !!payload.enabled
  }
  const resp = await http.post(`${base}/create`, body)
  const result = resp.data as any
  const data = result?.data ?? result
  return fromServer(data)
}
export async function updateTemplate(id: number, payload: Partial<MessageTemplate>){
  const body = {
    id,
    code: payload.code,
    channel: payload.channel,
    title: payload.title,
    contentTemplate: payload.content_template,
    enabled: !!payload.enabled
  }
  const resp = await http.put(`${base}/update/${id}`, body)
  const result = resp.data as any
  const data = result?.data ?? result
  return fromServer(data)
}
export async function deleteTemplate(id: number){
  const resp = await http.delete(`${base}/delete/${id}`)
  const result = resp.data as any
  return result?.data ?? result
}