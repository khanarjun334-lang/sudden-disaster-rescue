export type MessageChannel = 'platform_notice' | 'announcement' | 'sms' | 'email'

export interface MessageTemplate {
  id: number
  code: string
  channel: MessageChannel
  title: string
  content_template: string
  enabled: number
  created_at: string
  updated_at: string
}

export interface MessageTemplateQueryParams {
  page: number
  pageSize: number
  sortBy?: keyof MessageTemplate
  sortOrder?: 'asc' | 'desc'
  keyword?: string
  createdFrom?: string
  createdTo?: string
}