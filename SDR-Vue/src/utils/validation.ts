import type { User, UserStatus, UserType } from '../types/user'

const USERNAME_MAX = 64
const NICKNAME_MAX = 64
const PHONE_MAX = 20
const EMAIL_MAX = 128
const PASSWORD_HASH_MAX = 128

export function isEmail(value: string) {
  // 简单邮箱校验
  return /\S+@\S+\.\S+/.test(value)
}

export function validateUserRecord(record: Partial<User>) {
  const errors: string[] = []
  if (!record.username || record.username.length > USERNAME_MAX) {
    errors.push('用户名必填且长度<=64')
  }
  if (record.nickname && record.nickname.length > NICKNAME_MAX) {
    errors.push('昵称长度需<=64')
  }
  if (record.phone && record.phone.length > PHONE_MAX) {
    errors.push('手机号长度需<=20')
  }
  if (record.email) {
    if (record.email.length > EMAIL_MAX) errors.push('邮箱长度需<=128')
    if (!isEmail(record.email)) errors.push('邮箱格式不正确')
  }
  if (!record.password_hash || record.password_hash.length > PASSWORD_HASH_MAX) {
    errors.push('密码哈希必填且长度<=128')
  }
  const types: UserType[] = ['admin']
  const statuses: UserStatus[] = ['active', 'disabled', 'pending']
  if (!record.user_type || !types.includes(record.user_type)) {
    errors.push('用户类型仅支持admin')
  }
  if (!record.status || !statuses.includes(record.status)) {
    errors.push('状态不合法')
  }
  return errors
}