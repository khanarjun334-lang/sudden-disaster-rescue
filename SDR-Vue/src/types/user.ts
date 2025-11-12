export type UserType = 'admin'
export type UserStatus = 'active' | 'disabled' | 'pending'

export interface User {
  id: number
  username: string
  nickname: string | null
  phone: string | null
  email: string | null
  password_hash: string
  user_type: UserType
  status: UserStatus
  created_at: string
  updated_at: string
}

export interface UserQueryParams {
  page: number
  pageSize: number
  sortBy?: keyof User
  sortOrder?: 'asc' | 'desc'
  keyword?: string
  status?: UserStatus
  createdFrom?: string
  createdTo?: string
}

export interface PagedResult<T> {
  items: T[]
  total: number
}