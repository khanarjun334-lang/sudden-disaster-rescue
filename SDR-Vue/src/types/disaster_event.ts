export type EventStatus = '已创建待处置' | '处置进行中' | '已处置完成待关闭' | '已关闭并归档'

export interface DisasterEvent {
  id: number
  title: string
  ai_level: number
  center_latitude: number
  center_longitude: number
  alert_radius_m: number
  intensity: number
  media_merged_urls: any | null
  verified_by_user_id: number | null
  verified_at: string | null
  verify_source: string | null
  status: EventStatus
  created_at: string
  updated_at: string
}

export interface DisasterEventQueryParams {
  page: number
  pageSize: number
  sortBy?: keyof DisasterEvent
  sortOrder?: 'asc' | 'desc'
  keyword?: string
  status?: EventStatus
  createdFrom?: string
  createdTo?: string
}