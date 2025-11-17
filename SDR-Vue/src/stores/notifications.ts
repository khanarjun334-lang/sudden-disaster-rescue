import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { listMessageRecords, markDeliveredMessageRecord, softDeleteMessageRecord, markAllDeliveredMy } from '@/api/messageRecordService'

export interface NotificationItem {
  id?: number
  title: string
  content: string
  channel?: string
  sent_at?: string | null
  read?: boolean
}

export const useNotificationsStore = defineStore('notifications', () => {
  const items = ref<NotificationItem[]>([])
  const ws = ref<WebSocket | null>(null)
  const panelOpen = ref(false)

  const unreadCount = computed(() => items.value.filter(i => !i.read).length)

  function connect() {
    try {
      const proto = location.protocol === 'https:' ? 'wss' : 'ws'
      const apiBase = (import.meta as any).env?.VITE_API_BASE_URL as string | undefined
      const wsEnv = (import.meta as any).env?.VITE_WS_BASE_URL as string | undefined
      const originFromApi = (() => {
        if (apiBase && /^https?:\/\//.test(apiBase)) {
          try { const u = new URL(apiBase); return `${u.protocol.replace('http','ws').replace('https','wss')}//${u.host}` } catch { return undefined }
        }
        return undefined
      })()
      const uid = JSON.parse(localStorage.getItem('userId') ?? 'null') ?? undefined
      const uidQuery = uid ? `?uid=${uid}` : ''
      const candidates = [
        wsEnv ? `${wsEnv}${uidQuery}` : undefined,
        originFromApi ? `${originFromApi}/ws/notifications${uidQuery}` : undefined,
        `${proto}://${location.hostname}:8080/ws/notifications${uidQuery}`,
        `${proto}://127.0.0.1:8080/ws/notifications${uidQuery}`,
        `${proto}://localhost:8080/ws/notifications${uidQuery}`
      ].filter(Boolean) as string[]

      let idx = 0
      const tryNext = () => {
        if (idx >= candidates.length) return
        const url = candidates[idx++]
        const sock = new WebSocket(url)
        sock.onopen = () => { ws.value = sock }
        sock.onmessage = (ev) => {
          try {
            const data = JSON.parse(ev.data)
            if (data?.type === 'notification_update') {
              const id = data.id
              const idx = items.value.findIndex(i => i.id === id)
              if (idx >= 0) {
                const curr = items.value[idx]
                const read = data.status === '已送达' ? true : curr.read
                const deleted = !!data.is_deleted
                if (deleted) {
                  items.value.splice(idx, 1)
                } else {
                  items.value[idx] = { ...curr, read }
                }
              }
            } else {
              const uid = JSON.parse(localStorage.getItem('userId') ?? 'null')
              const recvId = data?.receiverUser?.id ?? data?.receiver_user_id ?? null
              if (uid != null && recvId != null && Number(recvId) !== Number(uid)) return
              items.value.unshift({ id: data.id, title: data.title, content: data.content, channel: data.channel, sent_at: data.sentAt, read: false })
              if (items.value.length > 50) items.value.pop()
            }
          } catch {}
        }
        sock.onerror = () => { tryNext() }
        sock.onclose = () => { /* 占位 */ }
      }
      tryNext()
    } catch {}
  }

  async function preload() {
    try {
      const { items: list } = await listMessageRecords({ page: 1, pageSize: 20 } as any)
      const uid = JSON.parse(localStorage.getItem('userId') ?? 'null') as number | null
      const mapped = list
        .filter((x:any)=> String(x.channel) === '站内通知')
        .filter((x:any)=> Number(x.is_deleted) !== 1)
        .filter((x:any)=> uid != null ? Number(x.receiver_user_id) === Number(uid) : false)
        .map((x:any) => ({ id: x.id, title: x.title, content: x.content, channel: x.channel, sent_at: x.sent_at, read: String(x.status) === '已送达' }))
      items.value = mapped
    } catch {}
  }

  async function markRead(id?: number) {
    if (id) { try { await markDeliveredMessageRecord(id) } catch {} }
    items.value = items.value.map(i => ({ ...i, read: i.id === id ? true : i.read }))
  }

  async function markAllRead() {
    try { await markAllDeliveredMy() } catch {}
    items.value = items.value.map(i => ({ ...i, read: true }))
  }

  async function softDelete(id?: number) {
    if (!id) return
    try { await softDeleteMessageRecord(id) } catch {}
    items.value = items.value.filter(i => i.id !== id)
  }
  function togglePanel() { panelOpen.value = !panelOpen.value }

  return { items, unreadCount, panelOpen, connect, preload, markRead, markAllRead, softDelete, togglePanel }
})