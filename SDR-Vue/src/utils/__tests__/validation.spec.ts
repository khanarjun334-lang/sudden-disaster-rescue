import { describe, it, expect } from 'vitest'
import { validateUserRecord, isEmail } from '../../utils/validation'
import type { User } from '../../types/user'

describe('validation utils', () => {
  it('validates email format', () => {
    expect(isEmail('a@b.com')).toBe(true)
    expect(isEmail('invalid')).toBe(false)
  })

  it('validates user record by DB constraints', () => {
    const ok: Partial<User> = {
      username: 'user1',
      password_hash: 'x'.repeat(64),
      user_type: 'admin',
      status: 'active' as UserStatus
    }
    expect(validateUserRecord(ok as any)).toHaveLength(0)

    const bad = {
      username: '',
      email: 'wrong',
      password_hash: '',
      user_type: 'oops' as any,
      status: 'bad' as any
    }
    const errors = validateUserRecord(bad)
    expect(errors.length).toBeGreaterThan(0)
  })
})