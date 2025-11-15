export type MessageChannel = '站内通知' | '平台公告' | '短信' | '电子邮件'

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