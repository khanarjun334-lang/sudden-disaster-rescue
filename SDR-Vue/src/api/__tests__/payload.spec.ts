import { describe, it, expect } from 'vitest'
import { ensureOk, parseList, parseData } from '../payload'

describe('payload helpers', () => {
  it('parseList handles array payload', () => {
    const result = { data: [ { a: 1 }, { a: 2 } ] }
    const { list, total } = parseList(result)
    expect(list.length).toBe(2)
    expect(total).toBe(2)
  })

  it('parseList handles page payload', () => {
    const result = { data: { list: [1,2,3], total: 10 } }
    const { list, total } = parseList(result)
    expect(list.length).toBe(3)
    expect(total).toBe(10)
  })

  it('parseList returns empty on invalid payload', () => {
    const result = { data: { foo: 'bar' } }
    const { list, total } = parseList(result)
    expect(list.length).toBe(0)
    expect(total).toBe(0)
  })

  it('ensureOk throws on fail result', () => {
    const result = { success: false, code: 401, message: '未登录' }
    let thrown = false
    try { ensureOk(result) } catch { thrown = true }
    expect(thrown).toBe(true)
  })

  it('parseData returns inner data', () => {
    const result = { data: { id: 1 } }
    const d = parseData(result)
    expect((d as any).id).toBe(1)
  })
})