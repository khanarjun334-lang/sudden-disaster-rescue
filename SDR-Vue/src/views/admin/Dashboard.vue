<script setup lang="ts">
import { ref, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { listUsers } from '@/api/userService'
import { listEvents } from '@/api/eventService'
import AMapLoader from '@amap/amap-jsapi-loader'
let echarts: any = null
import { listTasks } from '@/api/taskService'

const loading = ref(false)
const userTotal = ref<number | null>(null)
const events = ref<any[]>([])
const statusStats = ref<Record<string, number>>({})
const mapReady = ref(false)
const mapError = ref<string | null>(null)
const mapEl = ref<HTMLDivElement | null>(null)
const barEl = ref<HTMLDivElement | null>(null)
const pieEl = ref<HTMLDivElement | null>(null)
const statsCardEl = ref<HTMLDivElement | null>(null)
let map: any = null
let overlayGroup: any = null
const mapEngine = (localStorage.getItem('MAP_ENGINE') || (import.meta as any).env?.VITE_MAP_ENGINE || 'auto')
const amapKey = (import.meta as any).env?.VITE_AMAP_KEY || localStorage.getItem('AMAP_KEY')
const amapSec = (import.meta as any).env?.VITE_AMAP_SEC || localStorage.getItem('AMAP_SEC')
const logs = ref<string[]>([])
let tilesLoaded = false
const router = useRouter()
function log(msg: string, data?: any){
  try {
    const time = new Date().toISOString().substring(11,19)
    const text = data!==undefined ? `${msg} :: ${JSON.stringify(data)}` : msg
    const line = `[${time}] ${text}`
    logs.value.push(line)
    if (logs.value.length>40) logs.value.shift()
    console.log('[DashboardMap]', msg, data??'')
  } catch {
    try { console.log('[DashboardMap]', msg) } catch {}
  }
}
function setupNetLog(){
  try {
    const win: any = window
    if (!win.__mapFetchPatched){
      const orig = win.fetch?.bind(win)
      if (orig){
        win.fetch = async (...args: any[]) => {
          try {
            const url = String(args[0])
            if (url.includes('amap.com')||url.includes('autonavi')) log('fetch start', { url })
            const res = await orig(...args)
            if (url.includes('amap.com')||url.includes('autonavi')) log('fetch done', { url, status: res.status })
            return res
          } catch (err: any) {
            log('fetch error', { message: String(err) })
            throw err
          }
        }
      }
      win.__mapFetchPatched = true
    }
    if (!win.__mapXHRPatched){
      const XHR = win.XMLHttpRequest
      if (XHR){
        const Open = XHR.prototype.open
        const Send = XHR.prototype.send
        XHR.prototype.open = function(method: any, url: any){
          try { const u = String(url); if (u.includes('amap.com')||u.includes('autonavi')) log('xhr open', { url: u }) } catch {}
          return Open.apply(this, arguments as any)
        }
        XHR.prototype.send = function(body: any){
          try {
            this.addEventListener('load', () => { try { log('xhr load', { status: (this as any).status }) } catch {} })
            this.addEventListener('error', () => { try { log('xhr error') } catch {} })
            this.addEventListener('abort', () => { try { log('xhr abort') } catch {} })
          } catch {}
          return Send.apply(this, arguments as any)
        }
        win.__mapXHRPatched = true
      }
    }
  } catch {}
}

async function initMap(){
  if (map) return
  if (!mapEl.value) return
  if (String(mapEngine).toLowerCase()==='leaflet') { await initLeaflet(); return }
  try {
    setupNetLog()
    log('initMap start', { engine: mapEngine, hasKey: !!amapKey, hasSec: !!amapSec })
    const win: any = window
    if (amapSec) { try { win._AMapSecurityConfig = { securityJsCode: String(amapSec) } } catch {} }
    const AMap: any = await AMapLoader.load({
      key: String(amapKey || ''),
      version: '2.0',
      plugins: ['AMap.Scale', 'AMap.ToolBar'],
    })
    log('AMapLoader.load ok')
    const center = resolveCenter()
    log('create AMap.Map', { center })
    map = new AMap.Map(mapEl.value, { viewMode: '2D', zoom: 12, center, resizeEnable: true })
    map.addControl(new AMap.Scale())
    map.addControl(new AMap.ToolBar())
    let fallbackTimer: any = setTimeout(async () => {
      if (!mapReady.value) { log('complete timeout, fallback to Leaflet'); try { await initLeaflet() } catch {} }
    }, 3000)
    map.on('complete', () => {
      log('AMap complete fired')
      try { clearTimeout(fallbackTimer) } catch {}
      let postCompleteTimer: any = setTimeout(async () => {
        if (!tilesLoaded && !mapReady.value) { log('tilesloaded timeout after complete, fallback Leaflet'); try { await initLeaflet() } catch {} }
      }, 3000)
      overlayGroup = new AMap.OverlayGroup([])
      map.add(overlayGroup)
      mapReady.value = true
      renderMarkers()
      try { map.on('tilesloaded', () => { tilesLoaded = true; log('AMap tilesloaded') ; try { clearTimeout(postCompleteTimer) } catch {} }) } catch {}
      try { map.on('error', (e: any) => { log('AMap error', { message: String(e?.message||e) }) }) } catch {}
      try {
        const rect = mapEl.value!.getBoundingClientRect()
        log('container rect after complete', { width: Math.round(rect.width), height: Math.round(rect.height) })
        const childCount = mapEl.value!.children.length
        log('mapEl children count', { childCount })
        Array.from(mapEl.value!.children).slice(0,3).forEach((el, idx) => {
          const r = (el as HTMLElement).getBoundingClientRect()
          const cs = window.getComputedStyle(el as HTMLElement)
          log(`child[${idx}] rect`, { w: Math.round(r.width), h: Math.round(r.height), disp: cs.display, vis: cs.visibility, op: cs.opacity })
        })
        try { map.resize() } catch {}
      } catch {}
    })
    tilesLoaded = false
  } catch (e: any) {
    log('AMapLoader.load error', { message: String(e?.message||e) })
    if (String(mapEngine).toLowerCase()==='leaflet') { await initLeaflet(); return }
    try {
      await loadAmapScript()
      log('loadAmapScript ok')
      const AMap = (window as any).AMap
      if (!AMap) throw new Error('fallback failed')
      const center = resolveCenter()
      log('create AMap.Map via script', { center })
      map = new AMap.Map(mapEl.value, { viewMode: '2D', zoom: 12, center, resizeEnable: true })
      map.addControl(new AMap.Scale())
      map.addControl(new AMap.ToolBar())
      let fallbackTimer: any = setTimeout(async () => {
        if (!mapReady.value) { log('complete timeout(script), fallback to Leaflet'); try { await initLeaflet() } catch {} }
      }, 3000)
      map.on('complete', () => {
        log('AMap complete fired(script)')
        try { clearTimeout(fallbackTimer) } catch {}
        let postCompleteTimer: any = setTimeout(async () => {
          if (!tilesLoaded && !mapReady.value) { log('tilesloaded timeout(script), fallback Leaflet'); try { await initLeaflet() } catch {} }
        }, 3000)
        overlayGroup = new AMap.OverlayGroup([])
        map.add(overlayGroup)
        mapReady.value = true
        renderMarkers()
        try { map.on('tilesloaded', () => { tilesLoaded = true; log('AMap tilesloaded(script)') ; try { clearTimeout(postCompleteTimer) } catch {} }) } catch {}
        try { map.on('error', (e: any) => { log('AMap error(script)', { message: String(e?.message||e) }) }) } catch {}
        try {
          const rect = mapEl.value!.getBoundingClientRect()
          log('container rect after complete(script)', { width: Math.round(rect.width), height: Math.round(rect.height) })
          const childCount = mapEl.value!.children.length
          log('mapEl children count(script)', { childCount })
          Array.from(mapEl.value!.children).slice(0,3).forEach((el, idx) => {
            const r = (el as HTMLElement).getBoundingClientRect()
            const cs = window.getComputedStyle(el as HTMLElement)
            log(`child(script)[${idx}] rect`, { w: Math.round(r.width), h: Math.round(r.height), disp: cs.display, vis: cs.visibility, op: cs.opacity })
          })
          try { map.resize() } catch {}
        } catch {}
      })
      tilesLoaded = false
    } catch {
      log('loadAmapScript error, fallback Leaflet')
      await initLeaflet()
    }
  }
}

function resolveCenter(){
  const actives = events.value.filter(e => String(e.status) !== '已完成')
  if (actives.length){
    const e = actives[0]
    const lat = Number(e.center_latitude) || 21.479
    const lng = Number(e.center_longitude) || 109.119
    log('resolveCenter by event', { lng, lat })
    return [lng, lat]
  }
  log('resolveCenter default', { lng: 109.119, lat: 21.479 })
  return [109.119, 21.479]
}

function renderMarkers(){
  const AMap = (window as any).AMap
  if (!AMap || !overlayGroup) return
  overlayGroup.clearOverlays()
  const overlays: any[] = []
  events.value.filter(e => String(e.status) !== '已完成').forEach(e => {
    const lat = Number(e.center_latitude)
    const lng = Number(e.center_longitude)
    if (!isFinite(lat) || !isFinite(lng)) return
    const lvl = Number(e.intensity || e.ai_level || 0)
    const color = lvl>=5?'#B00020':lvl>=4?'#E65100':lvl>=3?'#C8A600':'#0D47A1'
    const content = `<div class="pulse-marker" style="--c:${color}"></div>`
    const marker = new AMap.Marker({ position: [lng, lat], title: e.title, content, offset: new (window as any).AMap.Pixel(-10, -10) })
    const info = new AMap.InfoWindow({ offset: new AMap.Pixel(0, -30) })
    const statusMap: Record<string,string> = { '已创建待处置': '待确认', '处置进行中': '执行中', '已处置完成待关闭': '已完成', '已关闭并归档': '已完成' }
    const text = `${e.title}（${statusMap[String(e.status)||'']||e.status}，等级${e.intensity}）`
    marker.on('click', () => { info.setContent(text); info.open(map, marker.getPosition()); try { router.push({ name:'EventDetail', params:{ id: e.id } }) } catch {} })
    overlays.push(marker)
  })
  overlayGroup.addOverlays(overlays)
  if (overlays.length) { try { map.setFitView(overlays) } catch {} }
  log('renderMarkers done', { count: overlays.length })
}

function loadAmapScript(){
  return new Promise<void>((resolve, reject) => {
    try {
      const win: any = window
      if (win.AMap) { resolve(); return }
      if (amapSec) { win._AMapSecurityConfig = { securityJsCode: String(amapSec) } }
      const s = document.createElement('script')
      const key = String(amapKey || '')
      s.src = `https://webapi.amap.com/maps?v=2.0&key=${encodeURIComponent(key)}&plugin=AMap.Scale,AMap.ToolBar`
      s.onload = () => resolve()
      s.onerror = () => reject(new Error('amap script load error'))
      document.head.appendChild(s)
    } catch { reject(new Error('amap script load error')) }
  })
}

async function initLeaflet(){
  try {
    log('initLeaflet start')
    const has = await loadLeaflet()
    if (!has || !mapEl.value) { mapError.value = '地图SDK加载失败'; return }
    const L = (window as any).L
    const c = resolveCenter()
    const centerLatLng = [c[1], c[0]]
    map = L.map(mapEl.value).setView(centerLatLng, 12)
    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', { maxZoom: 19 }).addTo(map)
    events.value.filter(e => String(e.status) !== '已完成').forEach(e => {
      const lat = Number(e.center_latitude)
      const lng = Number(e.center_longitude)
      if (!isFinite(lat) || !isFinite(lng)) return
      const lvl = Number(e.intensity || e.ai_level || 0)
      const color = lvl>=5?'#B00020':lvl>=4?'#E65100':lvl>=3?'#C8A600':'#0D47A1'
      const html = `<div class="pulse-marker" style="--c:${color}"></div>`
      const icon = L.divIcon({ html, className: 'pulse-wrapper', iconSize: [20,20], iconAnchor: [10,10] })
      const m = L.marker([lat, lng], { icon })
      m.bindPopup(`${e.title}（${e.status}，等级${lvl}）`)
      m.on('click', () => { try { router.push({ name:'EventDetail', params:{ id: e.id } }) } catch {} })
      m.addTo(map)
    })
    mapReady.value = true
    mapError.value = null
    log('initLeaflet success')
  } catch { mapError.value = '地图SDK加载失败'; }
}

function loadLeaflet(){
  return new Promise<boolean>((resolve) => {
    const win: any = window
    if (win.L) { resolve(true); return }
    const css = document.createElement('link')
    css.rel = 'stylesheet'
    css.href = 'https://unpkg.com/leaflet@1.9.4/dist/leaflet.css'
    document.head.appendChild(css)
    const s = document.createElement('script')
    s.src = 'https://unpkg.com/leaflet@1.9.4/dist/leaflet.js'
    s.onload = () => resolve(true)
    s.onerror = () => resolve(false)
    document.body.appendChild(s)
  })
}

function computeStats(){
  const statusMap: Record<string,string> = { '已创建待处置': '待确认', '处置进行中': '执行中', '已处置完成待关闭': '已完成', '已关闭并归档': '已完成' }
  const s: Record<string, number> = {}
  events.value.forEach(e => { const k = statusMap[String(e.status)||'']||String(e.status||'未知'); s[k] = (s[k]||0)+1 })
  statusStats.value = s
  renderCharts()
}

onMounted(async () => {
  loading.value = true
  try {
    const u = await listUsers({ page: 1, pageSize: 1, sortBy: 'created_at', sortOrder: 'desc' })
    userTotal.value = u.total
    const ev = await listEvents({ page: 1, pageSize: 100 })
    events.value = ev.items
    log('events fetched', { count: events.value.length })
    computeStats()
    await computeResource()
  } catch {} finally {
    loading.value = false
    initMap()
  }
})

async function computeResource(){
  try {
    const rs = await listTasks({ page: 1, pageSize: 200 } as any)
    const items = rs.items || []
    const statusMap: Record<string, number> = { 出勤: 0, 待命: 0, 维护: 0 }
    items.forEach(t => {
      const st = String(t.status||'')
      if (st.includes('执行中')) statusMap.出勤 = (statusMap.出勤 || 0) + 1
      else if (st.includes('已取消')) statusMap.维护 = (statusMap.维护 || 0) + 1
      else statusMap.待命 = (statusMap.待命 || 0) + 1
    })
    renderResourcePie(statusMap)
  } catch {}
}

async function renderCharts(){
  await ensureEcharts()
  try {
    if (!barEl.value) return
    const chart = echarts.init(barEl.value)
    const buckets = [0,0,0,0]
    events.value.forEach(e => {
      const lvl = Number(e.intensity || e.ai_level || 0)
      if (lvl>=5) buckets[0]++
      else if (lvl>=4) buckets[1]++
      else if (lvl>=3) buckets[2]++
      else buckets[3]++
    })
    chart.setOption({
      grid: { left: 80, right: 20, top: 30, bottom: 20 },
      xAxis: { type: 'value' },
      yAxis: { type: 'category', data: ['特大危急','高度紧急','中度紧急','低度关注'] },
      series: [{ type: 'bar', data: buckets, itemStyle: { color: '#ff6e61' } }]
    })
    await nextTick()
  } catch {}
}

async function renderResourcePie(statusMap: Record<string, number>){
  await ensureEcharts()
  try {
    if (!pieEl.value) return
    const chart = echarts.init(pieEl.value)
    chart.setOption({
      tooltip: { trigger: 'item' },
      series: [{
        type: 'pie', radius: ['50%','70%'],
        data: [
          { name: '出勤', value: statusMap.出勤, itemStyle: { color: '#3BA272' } },
          { name: '待命', value: statusMap.待命, itemStyle: { color: '#4B97E2' } },
          { name: '维护', value: statusMap.维护, itemStyle: { color: '#B0B0B0' } }
        ],
        label: { formatter: '{b}: {c}' }
      }]
    })
    await nextTick()
  } catch {}
}


function ensureEcharts(){
  return new Promise<void>((resolve) => {
    const win: any = window
    if (echarts) { resolve(); return }
    if (win.echarts) { echarts = win.echarts; resolve(); return }
    const s = document.createElement('script')
    s.src = 'https://cdn.jsdelivr.net/npm/echarts@5.5.0/dist/echarts.min.js'
    s.onload = () => { echarts = win.echarts; resolve() }
    s.onerror = () => { resolve() }
    document.head.appendChild(s)
  })
}
</script>

<template>
  <div class="dashboard" v-loading="loading">
    <el-row :gutter="16" class="top-row">
      <el-col :span="8">
        <el-card shadow="hover">
          <div class="metric"><div class="label">用户总数</div><div class="value">{{ userTotal ?? '—' }}</div></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <div class="metric"><div class="label">系统状态</div><div class="value">正常</div></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <div class="metric"><div class="label">快速入口</div><div class="value">请使用左侧导航</div></div>
        </el-card>
      </el-col>
    </el-row>
    <el-row :gutter="16" class="main-row">
      <el-col :span="16">
        <el-card shadow="never" class="map-card">
          <div class="map-wrap">
            <div ref="mapEl" class="map"></div>
            <div v-if="!mapReady" class="map-empty">
              <div>{{ mapError || '地图加载中...' }}</div>
              <pre class="map-log">{{ logs.join('\n') }}</pre>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="never" class="stats-card" ref="statsCardEl">
          <div class="stats-title">灾情上报统计</div>
          <div class="stats-item" v-for="(v,k) in statusStats" :key="k">
            <span class="name">{{ k }}</span>
            <span class="count">{{ v }}</span>
          </div>
          <div class="charts">
            <div class="chart-title">事件严重级分布</div>
            <div ref="barEl" class="chart bar"></div>
            <div class="chart-title" style="margin-top:12px">资源状态</div>
            <div ref="pieEl" class="chart pie"></div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
  
</template>

<style scoped>
.dashboard { padding: 0.5%; --dash-card-h: 600px; }
.top-row { margin-bottom: 12px; }
.main-row { align-items: stretch; }
.metric { display: flex; flex-direction: column; gap: 8px; }
.label { color: #666; }
.value { font-size: 20px; font-weight: 600; }
.map-card { height: var(--dash-card-h); overflow: hidden; }
.map-card :deep(.el-card__body){ height: var(--dash-card-h); padding: 0; }
.map-wrap { position: relative; height: 100%; }
.map { position: absolute; inset: 0; width: 100%; height: 100%; border-radius: 4px; }
.map-empty { position: absolute; inset: 0; display: flex; align-items: center; justify-content: center; color: #999; }
.map-log { position: absolute; left: 6px; right: 6px; bottom: 6px; max-height: 200px; overflow: auto; background: rgba(0,0,0,.04); padding: 6px; font-size: 12px; color: #333; }
.stats-card { height: var(--dash-card-h); display: flex; flex-direction: column; padding: 0; overflow: hidden; }
.stats-card :deep(.el-card__body){ height: var(--dash-card-h); padding: 12px; }
.stats-title { font-weight: 600; margin-bottom: 12px; }
.stats-item { display: flex; justify-content: space-between; padding: 8px 4px; border-bottom: 1px solid #f0f0f0; }
.charts { margin-top: 8px; }
.chart { width: 100%; }
.bar { height: 160px; }
.pie { height: 160px; }
:global(.pulse-marker){ position: relative; width: 22px; height: 22px; border-radius: 50%; background: var(--c); box-shadow: 0 0 14px var(--c); }
:global(.pulse-marker)::after{ content: ""; position: absolute; inset: 0; border-radius: 50%; background: var(--c); opacity: .65; animation: pulse 1.2s ease-out infinite; }
@keyframes pulse { 0%{ transform: scale(1); opacity:.65 } 70%{ transform: scale(2.2); opacity:0 } 100%{ transform: scale(1); opacity:0 } }
</style>
