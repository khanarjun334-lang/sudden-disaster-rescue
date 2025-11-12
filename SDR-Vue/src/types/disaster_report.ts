export type ReportStatus = 'pending' | 'verified' | 'assigned' | 'resolved' | 'rejected'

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