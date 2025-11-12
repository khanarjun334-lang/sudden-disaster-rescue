import { http } from './http'
import type { TaskAssignment, TaskAssignmentQueryParams } from '../types/task_assignment'
import type { PagedResult } from '../types/user'

const base = '/task-assignments'

export async function listTaskAssignments(params: TaskAssignmentQueryParams){
  const { data } = await http.get<PagedResult<TaskAssignment>>(base, { params })
  return data
}
export async function createTaskAssignment(payload: Partial<TaskAssignment>){
  const { data } = await http.post(base, payload)
  return data
}
export async function updateTaskAssignment(id: number, payload: Partial<TaskAssignment>){
  const { data } = await http.put(`${base}/${id}`, payload)
  return data
}
export async function deleteTaskAssignment(id: number){
  const { data } = await http.delete(`${base}/${id}`)
  return data
}