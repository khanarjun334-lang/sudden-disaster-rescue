import { http } from './http'
import { ensureOk, parseList, parseData } from './payload'
import type { Task, TaskQueryParams } from '../types/task'
import type { PagedResult } from '../types/user'

const base = '/tasks'

function fromServer(t: any): Task {
  return {
    id: t.id,
    event_id: t.event?.id ?? t.eventId ?? 0,
    title: t.title,
    type: t.type,
    priority: t.priority,
    description: t.description ?? null,
    status: t.status,
    created_by_user_id: t.createdByUser?.id ?? t.createdByUserId ?? 0,
    created_at: t.createdAt,
    updated_at: t.updatedAt
  }
}

export async function listTasks(params: TaskQueryParams){
  const resp = await http.get(`${base}/getAll`)
  const result = resp.data as any
  ensureOk(result)
  const { list, total } = parseList(result)
  const items = list.map(fromServer)
  return { items, total } as PagedResult<Task>
}
export async function createTask(payload: Partial<Task>){
  const body = {
    id: payload.id,
    event: payload.event_id ? { id: payload.event_id } : undefined,
    title: payload.title,
    type: payload.type,
    priority: payload.priority,
    description: payload.description,
    status: payload.status,
    createdByUser: payload.created_by_user_id ? { id: payload.created_by_user_id } : undefined
  }
  const resp = await http.post(`${base}/create`, body)
  const result = resp.data as any
  const data = result?.data ?? result
  return fromServer(data)
}
export async function updateTask(id: number, payload: Partial<Task>){
  const body = {
    id,
    event: payload.event_id ? { id: payload.event_id } : undefined,
    title: payload.title,
    type: payload.type,
    priority: payload.priority,
    description: payload.description,
    status: payload.status,
    createdByUser: payload.created_by_user_id ? { id: payload.created_by_user_id } : undefined
  }
  const resp = await http.put(`${base}/update/${id}`, body)
  const result = resp.data as any
  const data = result?.data ?? result
  return fromServer(data)
}
export async function deleteTask(id: number){
  const resp = await http.delete(`${base}/delete/${id}`)
  const result = resp.data as any
  return result?.data ?? result
}