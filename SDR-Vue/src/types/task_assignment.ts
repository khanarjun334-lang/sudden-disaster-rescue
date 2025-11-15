export type AssigneeType = '志愿者' | '救援队伍' | '系统用户'
export type TaskAssignmentStatus = '已指派' | '已接受' | '已拒绝' | '执行中' | '已完成' | '已取消'

export interface TaskAssignment {
  id: number
  task_id: number
  assignee_type: AssigneeType
  assignee_user_id: number | null
  assignee_team_id: number | null
  role_hint: string | null
  status: TaskAssignmentStatus
  accepted_at: string | null
  started_at: string | null
  finished_at: string | null
  created_at: string
}

export interface TaskAssignmentQueryParams {
  page: number
  pageSize: number
  sortBy?: keyof TaskAssignment
  sortOrder?: 'asc' | 'desc'
  status?: TaskAssignmentStatus
  createdFrom?: string
  createdTo?: string
}