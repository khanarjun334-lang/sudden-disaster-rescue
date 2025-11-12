export interface DisasterEventReportMap {
  id: number
  event_id: number
  report_id: number
  created_at: string
}

export interface DisasterEventReportQueryParams {
  page: number
  pageSize: number
  sortBy?: keyof DisasterEventReportMap
  sortOrder?: 'asc' | 'desc'
  createdFrom?: string
  createdTo?: string
}