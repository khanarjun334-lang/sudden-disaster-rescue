export type AssigneeType = 'volunteer' | 'team' | 'user'
export type TaskAssignmentStatus = 'assigned' | 'accepted' | 'rejected' | 'in_progress' | 'completed' | 'cancelled'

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