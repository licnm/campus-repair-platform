<template>
  <Layout>
    <div class="dashboard">
      <div class="page-header">
        <h2>📊 数据统计看板</h2>
      </div>

      <div v-loading="loading">
        <!-- 统计卡片 -->
        <el-row :gutter="16" class="stats-row">
          <el-col :xs="12" :sm="8" :md="8" v-for="card in statCards" :key="card.title">
            <el-card shadow="hover" class="stat-card" :style="{ borderTop: '3px solid ' + card.color }">
              <div class="stat-content">
                <div class="stat-icon">{{ card.icon }}</div>
                <div class="stat-info">
                  <div class="stat-value">{{ card.value }}</div>
                  <div class="stat-title">{{ card.title }}</div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <!-- 图表 -->
        <el-row :gutter="16">
          <el-col :xs="24" :md="12">
            <el-card shadow="never" class="chart-card">
              <template #header>报修单状态分布</template>
              <div ref="pieChartRef" style="height: 350px"></div>
            </el-card>
          </el-col>
          <el-col :xs="24" :md="12">
            <el-card shadow="never" class="chart-card">
              <template #header>维修员工作量统计</template>
              <div ref="barChartRef" style="height: 350px"></div>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </div>
  </Layout>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { getStats } from '../../api'
import * as echarts from 'echarts'
import Layout from '../../components/Layout.vue'

const loading = ref(true)
const pieChartRef = ref(null)
const barChartRef = ref(null)

const statCards = reactive([
  { title: '用户总数', value: 0, icon: '👥', color: '#409EFF' },
  { title: '报修单总数', value: 0, icon: '📋', color: '#67C23A' },
  { title: '待处理', value: 0, icon: '⏳', color: '#E6A23C' },
  { title: '维修中', value: 0, icon: '🔧', color: '#409EFF' },
  { title: '已完成', value: 0, icon: '✅', color: '#67C23A' }
])

onMounted(async () => {
  try {
    const res = await getStats()
    const data = res.data

    // 更新统计卡片
    statCards[0].value = data.dashboard.totalUsers || 0
    statCards[1].value = data.dashboard.totalOrders || 0
    statCards[2].value = data.dashboard.pendingOrders || 0
    statCards[3].value = data.dashboard.repairingOrders || 0
    statCards[4].value = data.dashboard.completedOrders || 0

    await nextTick()

    // 饼图
    if (pieChartRef.value) {
      const pieChart = echarts.init(pieChartRef.value)
      pieChart.setOption({
        tooltip: { trigger: 'item' },
        legend: { bottom: '0%' },
        series: [{
          name: '报修单状态',
          type: 'pie',
          radius: ['40%', '70%'],
          avoidLabelOverlap: false,
          label: { show: true, formatter: '{b}: {c}' },
          data: (data.statusDistribution || []).map(item => ({
            name: item.name,
            value: item.value
          }))
        }]
      })
    }

    // 柱状图
    if (barChartRef.value) {
      const barChart = echarts.init(barChartRef.value)
      const repairerData = data.repairerStats || []
      barChart.setOption({
        tooltip: { trigger: 'axis' },
        xAxis: {
          type: 'category',
          data: repairerData.map(item => item.name)
        },
        yAxis: { type: 'value', name: '完成数量' },
        series: [{
          name: '完成数量',
          type: 'bar',
          data: repairerData.map(item => item.value),
          itemStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: '#83bff6' },
              { offset: 1, color: '#409EFF' }
            ])
          }
        }]
      })
    }
  } catch (e) {
    // 错误已在拦截器处理
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.dashboard {
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 24px;
}

.page-header h2 {
  font-size: 20px;
  color: #303133;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  margin-bottom: 16px;
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  font-size: 36px;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
}

.stat-title {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.chart-card {
  margin-bottom: 16px;
}
</style>
