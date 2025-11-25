export type TaskType =
  | '疏散转移'
  | '消防灭火'
  | '医疗救护'
  | '交通疏导'
  | '指挥协调'
  | '搜救行动'
  | '现场勘察'
  | '排险加固'
  | '物资补给'
  | '通讯保障'
  | '电力抢修'
  | '后勤保障'
  | '心理疏导'
  | '治安维护'
  | '临时安置'
  | '环境消杀'
  | '信息采集'
  | '设备调度'
  | '边界管控'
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
