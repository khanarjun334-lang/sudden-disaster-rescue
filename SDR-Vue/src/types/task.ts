export type TaskType = 'evacuation' | 'firefight' | 'medical' | 'traffic' | 'command'
export type TaskStatus = 'created' | 'assigned' | 'in_progress' | 'completed' | 'cancelled'

export interface Task {
  id: number
  event_id: number
  title: string
  type: TaskType
  priority: number
  description: string | null
  status: TaskStatus
  created_by_user_id: number
  created_at: string
  updated_at: string
}

export interface TaskQueryParams {
  page: number
  pageSize: number
  sortBy?: keyof Task
  sortOrder?: 'asc' | 'desc'
  keyword?: string
  status?: TaskStatus
  createdFrom?: string
  createdTo?: string
}