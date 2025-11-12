import { http } from './http'
import type { Command, CommandQueryParams } from '../types/command'
import type { PagedResult } from '../types/user'

const base = '/commands'

export async function listCommands(params: CommandQueryParams){
  const { data } = await http.get<PagedResult<Command>>(base, { params })
  return data
}
export async function createCommand(payload: Partial<Command>){
  const { data } = await http.post(base, payload)
  return data
}
export async function updateCommand(id: number, payload: Partial<Command>){
  const { data } = await http.put(`${base}/${id}`, payload)
  return data
}
export async function deleteCommand(id: number){
  const { data } = await http.delete(`${base}/${id}`)
  return data
}