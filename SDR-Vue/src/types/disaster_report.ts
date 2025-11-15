export type ReportStatus = '待审核待验证' | '已验证为有效' | '已分派处理' | '已处置完成' | '已驳回无效上报'

export interface DisasterReport {
  id: number
  reporter_user_id: number
  template_code: string | null
  title: string
  description: string | null
  level: number
  latitude: number
  longitude: number
  address: string | null
  media_urls: any | null
  status: ReportStatus
  created_at: string
  updated_at: string
}

export interface DisasterReportQueryParams {
  page: number
  pageSize: number
  sortBy?: keyof DisasterReport
  sortOrder?: 'asc' | 'desc'
  keyword?: string
  status?: ReportStatus
  createdFrom?: string
  createdTo?: string
}