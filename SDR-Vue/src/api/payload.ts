export function ensureOk(result: any) {
  if (result && typeof result === 'object' && 'success' in result) {
    if (result.success === false) {
      throw new Error(result.message || '请求失败')
    }
  }
}

export function parseList(result: any): { list: any[]; total: number } {
  const payload = result?.data ?? result
  if (Array.isArray(payload)) {
    return { list: payload, total: payload.length }
  }
  if (payload && Array.isArray(payload.list)) {
    const t = typeof payload.total === 'number' ? payload.total : payload.list.length
    return { list: payload.list, total: t }
  }
  return { list: [], total: 0 }
}

export function parseData<T = any>(result: any): T {
  const payload = result?.data ?? result
  return payload as T
}