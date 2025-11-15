import { http } from './http'
import { ensureOk, parseList, parseData } from './payload'
import type { PushStrategy, PushStrategyQueryParams } from '../types/push_strategy'
import type { PagedResult } from '../types/user'

const base = '/push-strategies'

function fromServer(s: any): PushStrategy {
  return {
    id: s.id,
    role: s.role ?? null,
    user_id: s.user?.id ?? null,
    template_id: s.template?.id ?? 0,
    channel: s.channel,
    created_at: s.createdAt,
    updated_at: s.updatedAt
  }
}

export async function listStrategies(params: PushStrategyQueryParams){
  const resp = await http.get(`${base}/getAll`)
  const result = resp.data as any
  ensureOk(result)
  const { list, total } = parseList(result)
  const items = list.map(fromServer)
  return { items, total } as PagedResult<PushStrategy>
}
export async function createStrategy(payload: Partial<PushStrategy>){
  const body = {
    id: payload.id,
    role: payload.role,
    user: payload.user_id ? { id: payload.user_id } : undefined,
    template: payload.template_id ? { id: payload.template_id } : undefined,
    channel: payload.channel
  }
  const resp = await http.post(`${base}/create`, body)
  const result = resp.data as any
  ensureOk(result)
  const data = parseData(result)
  return fromServer(data)
}
export async function updateStrategy(id: number, payload: Partial<PushStrategy>){
  const body = {
    id,
    role: payload.role,
    user: payload.user_id ? { id: payload.user_id } : undefined,
    template: payload.template_id ? { id: payload.template_id } : undefined,
    channel: payload.channel
  }
  const resp = await http.put(`${base}/update/${id}`, body)
  const result = resp.data as any
  ensureOk(result)
  const data = parseData(result)
  return fromServer(data)
}
export async function deleteStrategy(id: number){
  const resp = await http.delete(`${base}/delete/${id}`)
  const result = resp.data as any
  ensureOk(result)
  return parseData(result)
}