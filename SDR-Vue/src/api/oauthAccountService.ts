import { http } from './http'
import type { OAuthAccount, OAuthAccountQueryParams } from '../types/oauth_account'
import type { PagedResult } from '../types/user'

const base = '/oauth-accounts'

function fromServer(o: any): OAuthAccount {
  return {
    id: o.id,
    user_id: o.user?.id ?? 0,
    provider: o.provider,
    open_id: o.openId,
    union_id: o.unionId ?? null,
    session_key: o.sessionKey ?? null,
    created_at: o.createdAt,
    updated_at: o.updatedAt
  }
}

export async function listOAuthAccounts(params: OAuthAccountQueryParams){
  const resp = await http.get(`${base}/getAll`)
  const result = resp.data as any
  const payload = result?.data ?? result
  const list = (payload ?? []) as any[]
  const items = list.map(fromServer)
  const total = items.length
  return { items, total } as PagedResult<OAuthAccount>
}
export async function createOAuthAccount(payload: Partial<OAuthAccount>){
  const body = {
    id: payload.id,
    user: payload.user_id ? { id: payload.user_id } : undefined,
    provider: payload.provider,
    openId: payload.open_id,
    unionId: payload.union_id,
    sessionKey: payload.session_key
  }
  const resp = await http.post(`${base}/create`, body)
  const result = resp.data as any
  const data = result?.data ?? result
  return fromServer(data)
}
export async function updateOAuthAccount(id: number, payload: Partial<OAuthAccount>){
  const body = {
    id,
    user: payload.user_id ? { id: payload.user_id } : undefined,
    provider: payload.provider,
    openId: payload.open_id,
    unionId: payload.union_id,
    sessionKey: payload.session_key
  }
  const resp = await http.put(`${base}/update/${id}`, body)
  const result = resp.data as any
  const data = result?.data ?? result
  return fromServer(data)
}
export async function deleteOAuthAccount(id: number){
  const resp = await http.delete(`${base}/delete/${id}`)
  const result = resp.data as any
  return result?.data ?? result
}