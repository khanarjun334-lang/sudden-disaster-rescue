import { http } from './http'
import type { DisasterEvent, DisasterEventQueryParams } from '../types/disaster_event'
import type { PagedResult } from '../types/user'

const base = '/events'

export async function listEvents(params: DisasterEventQueryParams){
  const { data } = await http.get<PagedResult<DisasterEvent>>(base, { params })
  return data
}
export async function createEvent(payload: Partial<DisasterEvent>){
  const { data } = await http.post(base, payload)
  return data
}
export async function updateEvent(id: number, payload: Partial<DisasterEvent>){
  const { data } = await http.put(`${base}/${id}`, payload)
  return data
}
export async function deleteEvent(id: number){
  const { data } = await http.delete(`${base}/${id}`)
  return data
}