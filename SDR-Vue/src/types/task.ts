export type TaskType = '疏散转移' | '消防灭火' | '医疗救护' | '交通疏导' | '指挥协调'
export type TaskStatus = '已创建待分派' | '已指派执行人' | '执行中' | '已完成' | '已取消'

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