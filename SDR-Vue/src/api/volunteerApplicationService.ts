import { http } from './http'
import { ensureOk, parseList, parseData } from './payload'

export type VolunteerApplication = {
  id: number
  applicant_user_id: number
  status: 'pending'|'approved'|'rejected'|string
  remark: string|null
  media_urls: string[]|string|null
  reviewer_user_id?: number|null
  reviewer_comment?: string|null
  reviewed_at?: string|null
  created_at: string
  updated_at: string
}

export async function listVolunteerApplications(status?: string, page: number = 1, size: number = 10) {
  const map: Record<string,string> = { pending: '待审核', approved: '已通过', rejected: '已拒绝' }
  const s = status ? (map[status] || status) : undefined
  const resp = await http.get('/volunteer-applications/list', { params: { status: s, page, size } })
  const result = resp.data as any
  ensureOk(result)
  const { list, total } = parseList(result)
  const toAlias = (s: any): 'pending'|'approved'|'rejected'|string => {
    const zh2en: Record<string,string> = { '待审核': 'pending', '已通过': 'approved', '已拒绝': 'rejected' }
    const v = String(s ?? '').trim()
    return (zh2en[v] || v) as any
  }
  const parseMedia = (m: any): string[]|null => {
    if (!m) return null
    if (Array.isArray(m)) return m.map(String)
    try {
      const arr = JSON.parse(String(m))
      return Array.isArray(arr) ? arr.map(String) : null
    } catch { return null }
  }
  const items: VolunteerApplication[] = (list || []).map((x: any) => ({
    id: x.id,
    applicant_user_id: x.applicant?.id ?? 0,
    status: toAlias(x.status),
    remark: x.remark ?? null,
    media_urls: parseMedia(x.mediaUrls),
    reviewer_user_id: x.reviewedBy?.id ?? null,
    reviewer_comment: x.reviewerComment ?? null,
    reviewed_at: x.reviewedAt ?? null,
    created_at: x.createdAt,
    updated_at: x.updatedAt
  }))
  return { items, total }
}

export async function approveVolunteerApplication(id: number, comment?: string) {
  const resp = await http.post(`/volunteer-applications/${id}/approve`, { comment })
  const result = resp.data as any
  ensureOk(result)
  return parseData<VolunteerApplication>(result)
}

export async function rejectVolunteerApplication(id: number, comment?: string) {
  const resp = await http.post(`/volunteer-applications/${id}/reject`, { comment })
  const result = resp.data as any
  ensureOk(result)
  return parseData<VolunteerApplication>(result)
}
