import { http } from './http'
import { ensureOk, parseList, parseData } from './payload'
import type { Team, TeamQueryParams } from '../types/team'
import type { PagedResult } from '../types/user'

const base = '/teams'

function fromServer(t: any): Team {
  return {
    id: t.id,
    code: t.code,
    name: t.name,
    leader_user_id: t.leaderUser?.id ?? t.leaderUserId ?? null,
    status: t.status,
    created_at: t.createdAt
  }
}

export async function listTeams(params: TeamQueryParams){
  const resp = await http.get(`${base}/getAll`)
  const result = resp.data as any
  ensureOk(result)
  const { list, total } = parseList(result)
  const items = list.map(fromServer)
  return { items, total } as PagedResult<Team>
}

export async function createTeam(payload: Partial<Team>){
  const body = {
    id: payload.id,
    code: payload.code,
    name: payload.name,
    leaderUser: payload.leader_user_id ? { id: payload.leader_user_id } : undefined,
    status: payload.status
  }
  const resp = await http.post(`${base}/create`, body)
  const result = resp.data as any
  ensureOk(result)
  const data = parseData(result)
  return fromServer(data)
}

export async function updateTeam(id: number, payload: Partial<Team>){
  const body = {
    id,
    code: payload.code,
    name: payload.name,
    leaderUser: payload.leader_user_id ? { id: payload.leader_user_id } : undefined,
    status: payload.status
  }
  const resp = await http.put(`${base}/update/${id}`, body)
  const result = resp.data as any
  ensureOk(result)
  const data = parseData(result)
  return fromServer(data)
}

export async function deleteTeam(id: number){
  const resp = await http.delete(`${base}/delete/${id}`)
  const result = resp.data as any
  ensureOk(result)
  return parseData(result)
}

