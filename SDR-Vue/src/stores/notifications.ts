import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { listMessageRecords } from '@/api/messageRecordService'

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
            items.value.unshift({ id: data.id, title: data.title, content: data.content, channel: data.channel, sent_at: data.sentAt, read: false })
            if (items.value.length > 50) items.value.pop()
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
      const mapped = list.filter((x:any)=> String(x.channel) === '站内通知').map((x:any) => ({ id: x.id, title: x.title, content: x.content, channel: x.channel, sent_at: x.sent_at, read: false }))
      items.value = mapped
    } catch {}
  }

  function markRead(id?: number) {
    items.value = items.value.map(i => ({ ...i, read: i.id === id ? true : i.read }))
  }

  function markAllRead() { items.value = items.value.map(i => ({ ...i, read: true })) }
  function togglePanel() { panelOpen.value = !panelOpen.value }

  return { items, unreadCount, panelOpen, connect, preload, markRead, markAllRead, togglePanel }
})