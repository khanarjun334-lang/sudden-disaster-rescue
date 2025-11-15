import { http } from './http'
import { ensureOk, parseList, parseData } from './payload'
import type { Command, CommandQueryParams } from '../types/command'
import type { PagedResult } from '../types/user'

const base = '/commands'

function fromServer(c: any): Command {
  return {
    id: c.id,
    task_id: c.task?.id ?? 0,
    target_user_id: c.targetUser?.id ?? null,
    target_team_id: c.targetTeam?.id ?? null,
    content: c.content,
    status: c.status,
    issued_by_user_id: c.issuedByUser?.id ?? 0,
    issued_at: c.issuedAt,
    acknowledged_at: c.acknowledgedAt ?? null,
    completed_at: c.completedAt ?? null
  }
}

export async function listCommands(params: CommandQueryParams){
  const resp = await http.get(`${base}/getAll`)
  const result = resp.data as any
  ensureOk(result)
  const { list, total } = parseList(result)
  const items = list.map(fromServer)
  return { items, total } as PagedResult<Command>
}
export async function createCommand(payload: Partial<Command>){
  const body = {
    id: payload.id,
    task: payload.task_id ? { id: payload.task_id } : undefined,
    targetUser: payload.target_user_id ? { id: payload.target_user_id } : undefined,
    targetTeam: payload.target_team_id ? { id: payload.target_team_id } : undefined,
    content: payload.content,
    status: payload.status,
    issuedByUser: payload.issued_by_user_id ? { id: payload.issued_by_user_id } : undefined,
    issuedAt: payload.issued_at,
    acknowledgedAt: payload.acknowledged_at,
    completedAt: payload.completed_at
  }
  const resp = await http.post(`${base}/create`, body)
  const result = resp.data as any
  ensureOk(result)
  const data = parseData(result)
  return fromServer(data)
}
export async function updateCommand(id: number, payload: Partial<Command>){
  const body = {
    id,
    task: payload.task_id ? { id: payload.task_id } : undefined,
    targetUser: payload.target_user_id ? { id: payload.target_user_id } : undefined,
    targetTeam: payload.target_team_id ? { id: payload.target_team_id } : undefined,
    content: payload.content,
    status: payload.status,
    issuedByUser: payload.issued_by_user_id ? { id: payload.issued_by_user_id } : undefined,
    issuedAt: payload.issued_at,
    acknowledgedAt: payload.acknowledged_at,
    completedAt: payload.completed_at
  }
  const resp = await http.put(`${base}/update/${id}`, body)
  const result = resp.data as any
  ensureOk(result)
  const data = parseData(result)
  return fromServer(data)
}
export async function deleteCommand(id: number){
  const resp = await http.delete(`${base}/delete/${id}`)
  const result = resp.data as any
  ensureOk(result)
  return parseData(result)
}