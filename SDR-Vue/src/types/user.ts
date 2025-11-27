export type UserType = '用户' | '志愿者' | '队伍成员' | '管理员'
export type UserStatus = '正常可用' | '已禁用' | '待审核待激活'

export interface User {
  id: number
  username: string
  nickname: string | null
  phone: string | null
  email: string | null
  avatar: string | null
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
