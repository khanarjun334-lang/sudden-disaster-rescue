import { http } from './http'
import type { PushStrategy, PushStrategyQueryParams } from '../types/push_strategy'
import type { PagedResult } from '../types/user'

const base = '/strategies'

export async function listStrategies(params: PushStrategyQueryParams){
  const { data } = await http.get<PagedResult<PushStrategy>>(base, { params })
  return data
}
export async function createStrategy(payload: Partial<PushStrategy>){
  const { data } = await http.post(base, payload)
  return data
}
export async function updateStrategy(id: number, payload: Partial<PushStrategy>){
  const { data } = await http.put(`${base}/${id}`, payload)
  return data
}
export async function deleteStrategy(id: number){
  const { data } = await http.delete(`${base}/${id}`)
  return data
}