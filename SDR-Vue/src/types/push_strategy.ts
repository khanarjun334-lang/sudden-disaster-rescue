import type { MessageChannel } from './message_template'

export interface PushStrategy {
  id: number
  role: string | null
  user_id: number | null
  template_id: number
  channel: MessageChannel
  created_at: string
  updated_at: string
}

export interface PushStrategyQueryParams {
  page: number
  pageSize: number
  sortBy?: keyof PushStrategy
  sortOrder?: 'asc' | 'desc'
  createdFrom?: string
  createdTo?: string
}