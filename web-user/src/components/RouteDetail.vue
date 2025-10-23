<template>
  <div class="route-detail-container">
    <div id="map" style="width: 75%; height: 600px; float: left;"></div>
    <div class="sidebar">
      <div v-if="selectedPoint">
        <h3>{{ selectedPoint.name }}</h3>
        <div v-if="selectedPoint.img">
          <img :src="selectedPoint.img" alt="标点图片" style="max-width: 200px; max-height: 200px;" />
        </div>
        <div v-else>无图片</div>
      </div>
      <div v-else>点击地图上的标点查看图片</div>
      
      <div v-if="showConfirmButton" class="confirm-section">
        <button @click="confirmSelection" class="confirm-btn">确定选择</button>
      </div>
    </div>
  </div>
  <button v-if="canDelete" @click="deleteRoute" class="delete-btn">删除路线</button>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import L from 'leaflet'
import 'leaflet/dist/leaflet.css'

const props = defineProps({
  kmlName: { type: String, required: false },
  editable: { type: Boolean, default: false }
})

const route = useRoute()
const router = useRouter()

// 优先使用 props 中的 kmlName，如果没有则从路由参数获取
const kmlName = props.kmlName || route.params.kmlName
const routeId = route.query.id || route.params.id
const selectedPoint = ref(null)
const canDelete = ref(false)
const showConfirmButton = ref(false)
const routeData = ref(null)

const emit = defineEmits(['route-updated'])

onMounted(async () => {
  console.log('RouteDetail mounted, kmlName:', kmlName)
  console.log('route.params:', route.params)
  console.log('props:', props)
  
  // 获取用户信息和路线详情
  const userStr = localStorage.getItem('user')
  let currentUserId = null
  if (userStr) {
    const userObj = JSON.parse(userStr)
    currentUserId = userObj.id
  }

  let finalKmlName = kmlName
  let routeDetailData = null

  if (routeId) {
    try {
      const token = localStorage.getItem('token')
      const res = await fetch(`/api/route/detail/${routeId}`, {
        headers: {
          'Authorization': 'Bearer ' + (token || '')
        }
      })
      const data = await res.json()
      if (data.code === 0 && data.data) {
        routeDetailData = data.data
        const routeUserId = data.data.userId
        canDelete.value = currentUserId && routeUserId && (currentUserId === routeUserId)
        
        if (route.query.from === 'newroute') {
          showConfirmButton.value = true
          routeData.value = data.data
        }
        
        // 优先使用 API 返回的 kmlPath
        if (data.data.kmlPath) {
          const pathParts = data.data.kmlPath.split('/')
          finalKmlName = pathParts[pathParts.length - 1]
          console.log('使用 API 返回的 KML 文件名:', finalKmlName)
        }
      }
    } catch (error) {
      console.error('获取路线详情失败:', error)
    }
  }
  
  if (!finalKmlName) {
    console.error('kmlName 未定义，无法加载 KML 文件')
    alert('无法获取 KML 文件名，请检查路由参数')
    return
  }

  const map = L.map('map').setView([39.89945, 116.40969], 10)
  
  L.tileLayer('http://t{s}.tianditu.gov.cn/img_w/wmts?SERVICE=WMTS&REQUEST=GetTile&VERSION=1.0.0&LAYER=img&STYLE=default&TILEMATRIXSET=w&FORMAT=tiles&tk=2d33bf62d50ba34fda877d39f1b71d46&TILECOL={x}&TILEROW={y}&TILEMATRIX={z}', {
    subdomains: [0, 1, 2, 3, 4, 5, 6, 7],
    maxZoom: 18
  }).addTo(map)

  // 加载KML文件
  const kmlUrl = `/uploads/${finalKmlName}`
  console.log('尝试加载 KML 文件:', kmlUrl)
  
  try {
    const response = await fetch(kmlUrl)
    console.log('response:', response)
    if (!response.ok) {
      throw new Error(`HTTP ${response.status}: ${response.statusText}`)
    }
    
    const kmlText = await response.text()
    console.log('KML文件内容前500字符:', kmlText.substring(0, 500))
    
    const parser = new DOMParser()
    const kml = parser.parseFromString(kmlText, "text/xml")
    
    // 检查解析错误
    if (kml.getElementsByTagName('parsererror').length > 0) {
      console.error('XML解析错误:', kml.getElementsByTagName('parsererror')[0].textContent)
      throw new Error('KML文件格式错误')
    }
    
    console.log('KML根元素:', kml.documentElement?.tagName)
    console.log('所有子元素:', Array.from(kml.documentElement?.children || []).map(el => el.tagName))
    
    // 处理路线
    const lineStrings = kml.getElementsByTagName('LineString')
    console.log('lineStrings:', lineStrings)  
    for (let ls of lineStrings) {
      const coordsElement = ls.getElementsByTagName('coordinates')[0]
      if (coordsElement) {
        const coords = coordsElement.textContent.trim().split(/\s+/)
          .map(coord => {
            const [lng, lat] = coord.split(',').map(Number)
            return [lat, lng]
          })
          .filter(coord => !isNaN(coord[0]) && !isNaN(coord[1]))
        
        if (coords.length > 0) {
          L.polyline(coords, {
            color: '#3388ff',
            weight: 5,
            opacity: 0.8
          }).addTo(map)
          
          // 调整视图
          map.fitBounds(L.polyline(coords).getBounds(), { padding: [50, 50] })
        }
      }
    }
    
    // 处理标记点
    const placemarks = kml.getElementsByTagName('Placemark')
    console.log('placemarks:', placemarks)
    for (let pm of placemarks) {
      const name = pm.getElementsByTagName('name')[0]?.textContent || '未知位置'
      const point = pm.getElementsByTagName('Point')[0]
      
      if (point) {
        const coordsElement = point.getElementsByTagName('coordinates')[0]
        console.log('coordsElement:', coordsElement)
        if (coordsElement) {
          const [lng, lat] = coordsElement.textContent.trim().split(',').map(Number)
          
          if (!isNaN(lat) && !isNaN(lng)) {
            // 提取图片
            let img = null
            const desc = pm.getElementsByTagName('description')[0]?.innerHTML
            console.log('desc:', desc)
            if (desc && desc.includes('<img')) {
              const match = desc.match(/<img[^>]*src=['\"]([^'\"]+)['\"][^>]*\/?>/i)
              if (match) img = match[1]
            }
            
            const marker = L.marker([lat, lng], { title: name }).addTo(map)
            marker.on('click', () => {
              selectedPoint.value = { name, img }
            })
          }
        }
      }
    }
  } catch (error) {
    console.error('KML加载失败:', error.message)
    alert(`KML文件加载失败: ${error.message}`)
  }
})

async function deleteRoute() {
  if (!routeId) {
    alert('缺少路线ID，无法删除')
    return
  }
  
  if (!confirm('确定要删除该路线吗？')) return
  
  try {
    const token = localStorage.getItem('token')
    const res = await fetch(`/api/route/delete/${routeId}`, {
      method: 'DELETE',
      headers: {
        'Authorization': 'Bearer ' + (token || '')
      }
    })
    const data = await res.json()
    
    if (data.code === 0) {
      alert('删除成功')
      router.push('/personalcenter')
    } else {
      alert(data.msg || '删除失败')
    }
  } catch (error) {
    console.error('删除路线失败:', error)
    alert('删除失败')
  }
}

function confirmSelection() {
  if (routeData.value) {
    router.push({
      path: '/new-route',
      query: {
        selectedRoute: JSON.stringify(routeData.value)
      }
    })
  } else {
    alert('无法获取路线数据')
  }
}
</script>

<style scoped>
.route-detail-container {
  display: flex;
  flex-direction: row;
}
#map {
  flex: 3;
}
.sidebar {
  flex: 1;
  min-width: 220px;
  max-width: 300px;
  background: #f8fafc;
  padding: 1.5rem;
  border-radius: 12px;
  margin-left: 1.5rem;
  height: 600px;
  overflow-y: auto;
}
.sidebar img {
  border-radius: 8px;
  margin-top: 1rem;
}
.delete-btn {
  margin: 1rem auto;
  display: block;
  background: #f87171;
  color: #fff;
  border: none;
  border-radius: 8px;
  padding: 0.5rem 1.5rem;
  font-size: 1rem;
  cursor: pointer;
}
.confirm-section {
  margin-top: 2rem;
  padding-top: 1rem;
  border-top: 1px solid #e9ecef;
}
.confirm-btn {
  width: 100%;
  padding: 0.75rem;
  background: #28a745;
  color: white;
  border: none;
  border-radius: 6px;
  font-size: 1rem;
  cursor: pointer;
  transition: background-color 0.2s;
}
.confirm-btn:hover {
  background: #218838;
}
</style>