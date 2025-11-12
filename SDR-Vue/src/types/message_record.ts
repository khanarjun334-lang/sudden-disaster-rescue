import type { MessageChannel } from './message_template'

export type AudienceType = 'USER' | 'ROLE' | 'ALL'
export type MessageStatus = 'pending' | 'sent' | 'delivered' | 'failed'

export interface MessageRecord {
  id: number
  scene_code: string
  channel: MessageChannel
  title: string
  content: string
  audience_type: AudienceType
  receiver_user_id: number | null
  status: MessageStatus
  trace_id: string | null
  sent_at: string | null
  delivered_at: string | null
  created_at: string
  updated_at: string
}

export interface MessageRecordQueryParams {
  page: number
  pageSize: number
  sortBy?: keyof MessageRecord
  sortOrder?: 'asc' | 'desc'
  status?: MessageStatus
  createdFrom?: string
  createdTo?: string
}