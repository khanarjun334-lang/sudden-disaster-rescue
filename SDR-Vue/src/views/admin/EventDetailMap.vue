<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import AMapLoader from '@amap/amap-jsapi-loader'
import { listEvents } from '@/api/eventService'

const route = useRoute()
const router = useRouter()
const id = Number(route.params.id)
const event = ref<any>(null)
const loading = ref(false)
const mapEl = ref<HTMLDivElement | null>(null)
const mediaList = ref<string[]>([])
let map: any = null
const mapEngine = (localStorage.getItem('MAP_ENGINE') || (import.meta as any).env?.VITE_MAP_ENGINE || 'auto')
const amapKey = (import.meta as any).env?.VITE_AMAP_KEY || localStorage.getItem('AMAP_KEY')
const amapSec = (import.meta as any).env?.VITE_AMAP_SEC || localStorage.getItem('AMAP_SEC')

function pickMedia(v: any): string[]{
  if (!v) return []
  if (Array.isArray(v)) return v.filter(Boolean).map(String)
  try { const j = JSON.parse(String(v)); return Array.isArray(j)?j.filter(Boolean).map(String):Object.values(j||{}) as any }
  catch{}
  return String(v).split(/[\s,\n]+/).filter(Boolean)
}

async function initMap(){
  if (!mapEl.value || !event.value) return
  const c = [Number(event.value.center_longitude), Number(event.value.center_latitude)]
  if (String(mapEngine).toLowerCase()==='leaflet') { await initLeaflet(c); return }
  try {
    const win: any = window
    if (amapSec) win._AMapSecurityConfig = { securityJsCode: String(amapSec) }
    const AMap: any = await AMapLoader.load({ key: String(amapKey||''), version: '2.0', plugins: ['AMap.Scale','AMap.ToolBar','AMap.Circle'] })
    map = new AMap.Map(mapEl.value, { viewMode: '2D', zoom: 13, center: c, resizeEnable: true })
    map.addControl(new AMap.Scale())
    map.addControl(new AMap.ToolBar())
    const marker = new AMap.Marker({ position: c, title: event.value.title })
    map.add(marker)
    const r = Number(event.value.alert_radius_m || 0)
    if (r>0) { const circle = new AMap.Circle({ center: c, radius: r, strokeColor:'#4B97E2', fillColor:'#4B97E2', fillOpacity:.1 }); map.add(circle) }
  } catch { await initLeaflet(c) }
}

async function initLeaflet(c: [number, number]){
  const load = await loadLeaflet()
  if (!load || !mapEl.value) return
  const L = (window as any).L
  const latlng = [c[1], c[0]]
  map = L.map(mapEl.value).setView(latlng, 13)
  L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', { maxZoom: 19 }).addTo(map)
  const marker = L.circleMarker(latlng, { radius: 8, color:'#4B97E2', fillColor:'#4B97E2', fillOpacity:.8 })
  marker.addTo(map)
  const r = Number(event.value.alert_radius_m || 0)
  if (r>0) L.circle(latlng, { radius: r, color:'#4B97E2' }).addTo(map)
}

function loadLeaflet(){
  return new Promise<boolean>((resolve)=>{
    const win: any = window
    if (win.L) { resolve(true); return }
    const css = document.createElement('link'); css.rel='stylesheet'; css.href='https://unpkg.com/leaflet@1.9.4/dist/leaflet.css'; document.head.appendChild(css)
    const s = document.createElement('script'); s.src='https://unpkg.com/leaflet@1.9.4/dist/leaflet.js'; s.onload=()=>resolve(true); s.onerror=()=>resolve(false); document.body.appendChild(s)
  })
}

onMounted(async ()=>{
  loading.value = true
  try {
    const { items } = await listEvents({} as any)
    event.value = items.find(x=>Number(x.id)===id)
    mediaList.value = pickMedia(event.value?.media_merged_urls)
  } catch {} finally {
    loading.value = false
    initMap()
  }
})

function goBack(){ router.back() }
</script>

<template>
  <div class="detail-page" v-loading="loading">
    <el-row :gutter="16" class="main-row">
      <el-col :span="16">
        <el-card shadow="never" class="map-card">
          <div class="map-wrap">
            <div ref="mapEl" class="map"></div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="never" class="side-card">
          <div class="title">{{ event?.title || '—' }}</div>
          <div class="info">等级：{{ event?.ai_level ?? '—' }} ｜ 强度：{{ event?.intensity ?? '—' }} ｜ 状态：{{ event?.status ?? '—' }}</div>
          <div class="sub">位置：{{ event ? `${event.center_latitude}, ${event.center_longitude}` : '—' }}</div>
          <div class="sub">警戒半径：{{ event?.alert_radius_m ?? '—' }}m</div>
          <div class="media-title">多媒体资源</div>
          <div class="media-list">
            <template v-if="mediaList.length">
              <template v-for="src in mediaList" :key="src">
                <template v-if="/\.(png|jpg|jpeg|gif|webp|bmp)$/i.test(src)">
                  <img :src="src" class="img" />
                </template>
                <template v-else-if="/\.(mp4|webm|ogg)$/i.test(src)">
                  <video :src="src" class="video" controls />
                </template>
                <template v-else>
                  <a :href="src" target="_blank">{{ src }}</a>
                </template>
              </template>
            </template>
            <template v-else>
              <el-empty description="暂无媒体" />
            </template>
          </div>
          <div class="action-bar">
            <el-button @click="goBack">返回</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.detail-page { padding: 12px; }
.main-row { align-items: stretch; }
.map-card { height: 600px; }
.map-card :deep(.el-card__body){ height: 600px; padding: 0; }
.map-wrap { position: relative; height: 100%; }
.map { position: absolute; inset: 0; width: 100%; height: 100%; }
.side-card { height: 600px; display: flex; flex-direction: column; }
.side-card :deep(.el-card__body){ height: 600px; display: flex; flex-direction: column; }
.title { font-weight: 600; margin-bottom: 8px; }
.info { color: #666; margin-bottom: 4px; }
.sub { color: #666; margin-bottom: 4px; }
.media-title { font-weight: 600; margin: 12px 0 8px; }
.media-list { display: flex; flex-wrap: wrap; gap: 10px; }
.img { width: 160px; height: 120px; object-fit: cover; border: 1px solid #eee; border-radius: 6px; }
.video { width: 220px; height: 140px; border: 1px solid #eee; border-radius: 6px; }
.action-bar { margin-top: auto; display: flex; justify-content: flex-end; }
</style>
