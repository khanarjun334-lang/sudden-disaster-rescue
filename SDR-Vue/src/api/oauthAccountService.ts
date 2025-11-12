import { http } from './http'
import type { OAuthAccount, OAuthAccountQueryParams } from '../types/oauth_account'
import type { PagedResult } from '../types/user'

const base = '/oauth-accounts'

export async function listOAuthAccounts(params: OAuthAccountQueryParams){
  const { data } = await http.get<PagedResult<OAuthAccount>>(base, { params })
  return data
}
export async function createOAuthAccount(payload: Partial<OAuthAccount>){
  const { data } = await http.post(base, payload)
  return data
}
export async function updateOAuthAccount(id: number, payload: Partial<OAuthAccount>){
  const { data } = await http.put(`${base}/${id}`, payload)
  return data
}
export async function deleteOAuthAccount(id: number){
  const { data } = await http.delete(`${base}/${id}`)
  return data
}