import { http } from './http'
import { ensureOk, parseList, parseData } from './payload'

const base = '/team-members'

function fromServer(m: any): any {
  const user = m.user ?? {}
  const display = user?.nickname ?? user?.username ?? String(user?.id ?? m.userId ?? '')
  return {
    id: m.id,
    team_id: m.team?.id ?? m.teamId ?? 0,
    user_id: user?.id ?? m.userId ?? 0,
    user,
    username: user?.username ?? null,
    nickname: user?.nickname ?? null,
    display_name: display,
    role: m.role ?? null,
    status: m.status ?? 'active',
    created_at: m.createdAt
  }
}

export async function listTeamMembersByTeam(teamId: number){
  const resp = await http.get(`${base}/byTeam/${teamId}`)
  const result = resp.data as any
  ensureOk(result)
  const { list } = parseList(result)
  return list.map(fromServer)
}

export async function addTeamMember(teamId: number, userId: number, role?: string){
  const body = {
    team: { id: teamId },
    user: { id: userId },
    role
  }
  const resp = await http.post(`${base}/create`, body)
  const result = resp.data as any
  ensureOk(result)
  const data = parseData(result)
  return fromServer(data)
}

export async function removeTeamMember(id: number){
  const resp = await http.delete(`${base}/delete/${id}`)
  const result = resp.data as any
  ensureOk(result)
  return parseData(result)
}
