import { describe, it, expect, beforeEach, vi } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
vi.mock('@/api/messageRecordService', () => ({
  listMessageRecords: vi.fn().mockResolvedValue({ items: [], total: 0 }),
  markDeliveredMessageRecord: vi.fn().mockResolvedValue(undefined),
  softDeleteMessageRecord: vi.fn().mockResolvedValue(undefined)
}))
import { useNotificationsStore } from '../notifications'

describe('notifications store', () => {
  beforeEach(() => { setActivePinia(createPinia()) })

  it('markRead updates item and unreadCount', async () => {
    const store = useNotificationsStore()
    store.items = [
      { id: 1, title: 'A', content: 'a', read: false },
      { id: 2, title: 'B', content: 'b', read: false }
    ]
    await store.markRead(1)
    expect(store.items.find(i=>i.id===1)?.read).toBe(true)
    expect(store.unreadCount).toBe(1)
  })

  it('softDelete removes item locally', async () => {
    const store = useNotificationsStore()
    store.items = [
      { id: 1, title: 'A', content: 'a', read: false },
      { id: 2, title: 'B', content: 'b', read: false }
    ]
    await store.softDelete(1)
    expect(store.items.map(i=>i.id)).toEqual([2])
  })
})