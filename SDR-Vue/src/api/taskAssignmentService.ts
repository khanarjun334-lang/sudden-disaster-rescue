import { http } from './http'
import { ensureOk, parseList, parseData } from './payload'
import type { TaskAssignment, TaskAssignmentQueryParams } from '../types/task_assignment'
import type { PagedResult } from '../types/user'

const base = '/task-assignments'

function fromServer(a: any): TaskAssignment {
  return {
    id: a.id,
    task_id: a.task?.id ?? 0,
    assignee_type: a.assigneeType,
    assignee_user_id: a.assigneeUser?.id ?? null,
    assignee_team_id: a.assigneeTeam?.id ?? null,
    role_hint: a.roleHint ?? null,
    status: a.status,
    accepted_at: a.acceptedAt ?? null,
    started_at: a.startedAt ?? null,
    finished_at: a.finishedAt ?? null,
    created_at: a.createdAt
  }
}

export async function listTaskAssignments(params: TaskAssignmentQueryParams){
  const resp = await http.get(`${base}/getAll`)
  const result = resp.data as any
  ensureOk(result)
  const { list, total } = parseList(result)
  const items = list.map(fromServer)
  return { items, total } as PagedResult<TaskAssignment>
}
export async function createTaskAssignment(payload: Partial<TaskAssignment>){
  const body = {
    id: payload.id,
    task: payload.task_id ? { id: payload.task_id } : undefined,
    assigneeType: payload.assignee_type,
    assigneeUser: payload.assignee_user_id ? { id: payload.assignee_user_id } : undefined,
    assigneeTeam: payload.assignee_team_id ? { id: payload.assignee_team_id } : undefined,
    roleHint: payload.role_hint,
    status: payload.status,
    acceptedAt: payload.accepted_at,
    startedAt: payload.started_at,
    finishedAt: payload.finished_at
  }
  const resp = await http.post(`${base}/create`, body)
  const result = resp.data as any
  ensureOk(result)
  const data = parseData(result)
  return fromServer(data)
}
export async function updateTaskAssignment(id: number, payload: Partial<TaskAssignment>){
  const body = {
    id,
    task: payload.task_id ? { id: payload.task_id } : undefined,
    assigneeType: payload.assignee_type,
    assigneeUser: payload.assignee_user_id ? { id: payload.assignee_user_id } : undefined,
    assigneeTeam: payload.assignee_team_id ? { id: payload.assignee_team_id } : undefined,
    roleHint: payload.role_hint,
    status: payload.status,
    acceptedAt: payload.accepted_at,
    startedAt: payload.started_at,
    finishedAt: payload.finished_at
  }
  const resp = await http.put(`${base}/update/${id}`, body)
  const result = resp.data as any
  ensureOk(result)
  const data = parseData(result)
  return fromServer(data)
}
export async function deleteTaskAssignment(id: number){
  const resp = await http.delete(`${base}/delete/${id}`)
  const result = resp.data as any
  ensureOk(result)
  return parseData(result)
}