import type { MessageChannel } from './message_template'

export type AudienceType = '指定用户' | '角色群体' | '全体用户'
export type MessageStatus = '待发送' | '已发送' | '已送达' | '发送失败'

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
  is_deleted: number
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