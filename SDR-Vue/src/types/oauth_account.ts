export interface OAuthAccount {
  id: number
  user_id: number
  provider: string
  open_id: string
  union_id: string | null
  session_key: string | null
  created_at: string
  updated_at: string
}

export interface OAuthAccountQueryParams {
  page: number
  pageSize: number
  sortBy?: keyof OAuthAccount
  sortOrder?: 'asc' | 'desc'
  keyword?: string
  status?: string
  createdFrom?: string
  createdTo?: string
}