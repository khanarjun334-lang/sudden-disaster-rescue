export type CommandStatus = '已下达' | '已确认接收' | '已执行完成' | '已撤回取消'

export interface Command {
  id: number
  task_id: number
  target_user_id: number | null
  target_team_id: number | null
  content: string
  status: CommandStatus
  issued_by_user_id: number
  issued_at: string
  acknowledged_at: string | null
  completed_at: string | null
}

export interface CommandQueryParams {
  page: number
  pageSize: number
  sortBy?: keyof Command
  sortOrder?: 'asc' | 'desc'
  status?: CommandStatus
  createdFrom?: string
  createdTo?: string
}