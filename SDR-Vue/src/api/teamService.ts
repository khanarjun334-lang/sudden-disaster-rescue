import { http } from './http'
import type { Team, TeamQueryParams } from '../types/team'
import type { PagedResult } from '../types/user'

const base = '/teams'

export async function listTeams(params: TeamQueryParams){
  const { data } = await http.get<PagedResult<Team>>(base, { params })
  return data
}
export async function createTeam(payload: Partial<Team>){
  const { data } = await http.post(base, payload)
  return data
}
export async function updateTeam(id: number, payload: Partial<Team>){
  const { data } = await http.put(`${base}/${id}`, payload)
  return data
}
export async function deleteTeam(id: number){
  const { data } = await http.delete(`${base}/${id}`)
  return data
}