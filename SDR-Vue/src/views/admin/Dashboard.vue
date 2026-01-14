<script setup lang="ts">
import { ref, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import http from '@/api/http'
import AMapLoader from '@amap/amap-jsapi-loader'
let echarts: any = null

const loading = ref(false)
const dashStats = ref<any>({})
const userTotal = ref<number | null>(null)
const totalReports = ref<number>(0)
const totalEvents = ref<number>(0)
const totalTasks = ref<number>(0)
const events = ref<any[]>([])
const reportsByStatus = ref<Record<string, number>>({})
const eventsByStatus = ref<Record<string, number>>({})
const tasksByStatus = ref<Record<string, number>>({})
const eventsByIntensity = ref<Record<string, number>>({})
const recentReports = ref<any[]>([])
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

async function fetchDashboardStats() {
  try {
    // 确保token已设置
    const token = localStorage.getItem('satoken')
    if (!token) {
      log('fetchDashboardStats: no token found')
      return
    }
    
    log('fetchDashboardStats: token found', { tokenLength: token.length })
    
    // 使用http模块而不是axios，确保使用正确的拦截器
    const response = await http.get('/dashboard/stats')
    log('fetchDashboardStats: response received', { code: response.data?.code })
    
    if (response.data && response.data.code === 200) {
      dashStats.value = response.data.data
      userTotal.value = dashStats.value.totalUsers || 0
      totalReports.value = dashStats.value.totalReports || 0
      totalEvents.value = dashStats.value.totalEvents || 0
      totalTasks.value = dashStats.value.totalTasks || 0
      reportsByStatus.value = dashStats.value.reportsByStatus || {}
      eventsByStatus.value = dashStats.value.eventsByStatus || {}
      tasksByStatus.value = dashStats.value.tasksByStatus || {}
      eventsByIntensity.value = dashStats.value.eventsByIntensity || {}
      events.value = dashStats.value.activeEvents || []
      recentReports.value = dashStats.value.recentReports || []
      log('dashboard stats fetched', { totalUsers: userTotal.value, totalReports: totalReports.value })
    } else if (response.data && response.data.code === 401) {
      log('fetchDashboardStats: unauthorized, redirecting to login')
      router.push('/login')
    }
  } catch (error: any) {
    log('fetchDashboardStats error', { message: String(error), status: error?.response?.status })
    if (error?.response?.status === 401) {
      log('fetchDashboardStats: 401 error, redirecting to login')
      router.push('/login')
    }
  }
}

function resolveCenter(){
  const actives = events.value.filter(e => String(e.status) !== '已完成')
  if (actives.length){
    const e = actives[0]
    const lat = Number(e.latitude) || 21.479
    const lng = Number(e.longitude) || 109.119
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
    const lat = Number(e.latitude)
    const lng = Number(e.longitude)
    if (!isFinite(lat) || !isFinite(lng)) return
    const lvl = Number(e.intensity || e.aiLevel || 0)
    const color = lvl>=5?'#B00020':lvl>=4?'#E65100':lvl>=3?'#C8A600':'#0D47A1'
    const content = `<div class="pulse-marker" style="--c:${color}"></div>`
    const marker = new AMap.Marker({ position: [lng, lat], title: e.title, content, offset: new (window as any).AMap.Pixel(-10, -10) })
    const info = new AMap.InfoWindow({ offset: new AMap.Pixel(0, -30) })
    const text = `${e.title}（${e.status}，等级${e.intensity}）`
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
      const lat = Number(e.latitude)
      const lng = Number(e.longitude)
      if (!isFinite(lat) || !isFinite(lng)) return
      const lvl = Number(e.intensity || e.aiLevel || 0)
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
  // Stats are now fetched from API, just render charts
  renderCharts()
}

onMounted(async () => {
  loading.value = true
  try {
    // 等待一小段时间，确保token已经设置到localStorage和axios
    await new Promise(resolve => setTimeout(resolve, 100))
    await fetchDashboardStats()
    computeStats()
  } catch (error) {
    log('onMounted error', { message: String(error) })
  } finally {
    loading.value = false
    initMap()
  }
})

async function renderCharts(){
  await ensureEcharts()
  try {
    // 事件强度分布柱状图
    if (barEl.value) {
      const chart = echarts.init(barEl.value)
      const intensityData = [
        eventsByIntensity.value['特大危急'] || 0,
        eventsByIntensity.value['高度紧急'] || 0,
        eventsByIntensity.value['中度紧急'] || 0,
        eventsByIntensity.value['低度关注'] || 0
      ]
      chart.setOption({
        grid: { left: 80, right: 20, top: 30, bottom: 20 },
        xAxis: { type: 'value' },
        yAxis: { type: 'category', data: ['特大危急','高度紧急','中度紧急','低度关注'] },
        series: [{ type: 'bar', data: intensityData, itemStyle: { color: '#ff6e61' } }]
      })
    }
    
    // 上报状态饼图
    if (pieEl.value) {
      const chart = echarts.init(pieEl.value)
      const pieData = Object.entries(reportsByStatus.value).map(([name, value]) => ({ name, value }))
      chart.setOption({
        tooltip: { trigger: 'item' },
        legend: { orient: 'vertical', left: 'left' },
        series: [{
          type: 'pie',
          radius: '50%',
          data: pieData,
          emphasis: {
            itemStyle: {
              shadowBlur: 10,
              shadowOffsetX: 0,
              shadowColor: 'rgba(0, 0, 0, 0.5)'
            }
          }
        }]
      })
    }
    
    await nextTick()
  } catch (error) {
    log('renderCharts error', { message: String(error) })
  }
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

function formatTime(timeStr: string) {
  if (!timeStr) return ''
  try {
    const date = new Date(timeStr)
    const now = new Date()
    const diff = now.getTime() - date.getTime()
    const minutes = Math.floor(diff / 60000)
    const hours = Math.floor(diff / 3600000)
    const days = Math.floor(diff / 86400000)
    
    if (minutes < 1) return '刚刚'
    if (minutes < 60) return `${minutes}分钟前`
    if (hours < 24) return `${hours}小时前`
    if (days < 7) return `${days}天前`
    
    return date.toLocaleDateString('zh-CN')
  } catch {
    return timeStr
  }
}
</script>

<template>
  <div class="dashboard" v-loading="loading">
    <el-row :gutter="16" class="top-row">
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="metric"><div class="label">用户总数</div><div class="value">{{ userTotal ?? '—' }}</div></div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="metric"><div class="label">灾情上报</div><div class="value">{{ totalReports }}</div></div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="metric"><div class="label">灾情事件</div><div class="value">{{ totalEvents }}</div></div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="metric"><div class="label">救援任务</div><div class="value">{{ totalTasks }}</div></div>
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
          <div class="stats-title">事件状态统计</div>
          <div class="stats-item" v-for="(v,k) in eventsByStatus" :key="k">
            <span class="name">{{ k }}</span>
            <span class="count">{{ v }}</span>
          </div>
          <div class="stats-title" style="margin-top: 16px;">任务状态统计</div>
          <div class="stats-item" v-for="(v,k) in tasksByStatus" :key="k">
            <span class="name">{{ k }}</span>
            <span class="count">{{ v }}</span>
          </div>
          <div class="charts">
            <div class="chart-title">事件严重级分布</div>
            <div ref="barEl" class="chart bar"></div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <el-row :gutter="16" class="bottom-row">
      <el-col :span="12">
        <el-card shadow="never">
          <div class="chart-title">上报状态分布</div>
          <div ref="pieEl" class="chart pie"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never">
          <div class="chart-title">最近上报</div>
          <div class="recent-list">
            <div v-for="report in recentReports" :key="report.id" class="recent-item">
              <div class="recent-title">{{ report.title }}</div>
              <div class="recent-meta">
                <span class="recent-status">{{ report.status }}</span>
                <span class="recent-level">等级{{ report.level }}</span>
                <span class="recent-time">{{ formatTime(report.createdAt) }}</span>
              </div>
            </div>
            <div v-if="recentReports.length === 0" class="empty-text">暂无上报记录</div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
  
</template>

<style scoped>
.dashboard { padding: 0.5%; --dash-card-h: 600px; }
.top-row { margin-bottom: 12px; }
.main-row { align-items: stretch; margin-bottom: 12px; }
.bottom-row { align-items: stretch; }
.metric { display: flex; flex-direction: column; gap: 8px; }
.label { color: #666; font-size: 14px; }
.value { font-size: 24px; font-weight: 600; color: #409eff; }
.map-card { height: var(--dash-card-h); overflow: hidden; }
.map-card :deep(.el-card__body){ height: var(--dash-card-h); padding: 0; }
.map-wrap { position: relative; height: 100%; }
.map { position: absolute; inset: 0; width: 100%; height: 100%; border-radius: 4px; }
.map-empty { position: absolute; inset: 0; display: flex; align-items: center; justify-content: center; color: #999; }
.map-log { position: absolute; left: 6px; right: 6px; bottom: 6px; max-height: 200px; overflow: auto; background: rgba(0,0,0,.04); padding: 6px; font-size: 12px; color: #333; }
.stats-card { height: var(--dash-card-h); display: flex; flex-direction: column; padding: 0; overflow: hidden; }
.stats-card :deep(.el-card__body){ height: var(--dash-card-h); padding: 12px; overflow-y: auto; }
.stats-title { font-weight: 600; margin-bottom: 12px; font-size: 15px; }
.stats-item { display: flex; justify-content: space-between; padding: 8px 4px; border-bottom: 1px solid #f0f0f0; }
.stats-item .name { color: #666; }
.stats-item .count { font-weight: 600; color: #409eff; }
.charts { margin-top: 16px; }
.chart { width: 100%; }
.bar { height: 160px; }
.pie { height: 300px; }
.chart-title { font-weight: 600; margin-bottom: 12px; font-size: 15px; }
.recent-list { max-height: 350px; overflow-y: auto; }
.recent-item { padding: 12px 0; border-bottom: 1px solid #f0f0f0; }
.recent-item:last-child { border-bottom: none; }
.recent-title { font-size: 14px; margin-bottom: 6px; color: #333; }
.recent-meta { display: flex; gap: 12px; font-size: 12px; color: #999; }
.recent-status { color: #409eff; }
.recent-level { color: #e6a23c; }
.empty-text { text-align: center; padding: 40px 0; color: #999; }
:global(.pulse-marker){ position: relative; width: 22px; height: 22px; border-radius: 50%; background: var(--c); box-shadow: 0 0 14px var(--c); }
:global(.pulse-marker)::after{ content: ""; position: absolute; inset: 0; border-radius: 50%; background: var(--c); opacity: .65; animation: pulse 1.2s ease-out infinite; }
@keyframes pulse { 0%{ transform: scale(1); opacity:.65 } 70%{ transform: scale(2.2); opacity:0 } 100%{ transform: scale(1); opacity:0 } }
</style>
