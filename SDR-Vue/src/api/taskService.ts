import { http } from './http'
import type { Task, TaskQueryParams } from '../types/task'
import type { PagedResult } from '../types/user'

const base = '/tasks'

export async function listTasks(params: TaskQueryParams){
  const { data } = await http.get<PagedResult<Task>>(base, { params })
  return data
}
export async function createTask(payload: Partial<Task>){
  const { data } = await http.post(base, payload)
  return data
}
export async function updateTask(id: number, payload: Partial<Task>){
  const { data } = await http.put(`${base}/${id}`, payload)
  return data
}
export async function deleteTask(id: number){
  const { data } = await http.delete(`${base}/${id}`)
  return data
}