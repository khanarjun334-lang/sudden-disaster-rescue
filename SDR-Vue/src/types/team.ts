export type TeamStatus = 'active' | 'disabled'

export interface Team {
  id: number
  code: string
  name: string
  leader_user_id: number | null
  status: TeamStatus
  created_at: string
}

export interface TeamQueryParams {
  page: number
  pageSize: number
  sortBy?: keyof Team
  sortOrder?: 'asc' | 'desc'
  keyword?: string
  status?: TeamStatus
  createdFrom?: string
  createdTo?: string
}