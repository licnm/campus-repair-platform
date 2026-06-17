<template>
  <Layout>
    <div class="order-detail" v-loading="loading">
      <div class="page-header">
        <el-button @click="$router.back()" :icon="'ArrowLeft'">返回</el-button>
        <h2>报修单详情</h2>
      </div>

      <template v-if="order">
        <!-- 报修信息卡片 -->
        <el-card class="info-card" shadow="never">
          <template #header>
            <div class="card-header">
              <span>报修信息</span>
              <el-tag :type="getStatusType(order.status)">{{ getStatusName(order.status) }}</el-tag>
            </div>
          </template>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="标题">{{ order.title }}</el-descriptions-item>
            <el-descriptions-item label="位置">{{ order.location }}</el-descriptions-item>
            <el-descriptions-item label="报修人">{{ order.student?.name }}</el-descriptions-item>
            <el-descriptions-item label="维修员">{{ order.repairer?.name || '未分配' }}</el-descriptions-item>
            <el-descriptions-item label="创建时间">{{ formatTime(order.createdAt) }}</el-descriptions-item>
            <el-descriptions-item label="更新时间">{{ formatTime(order.updatedAt) }}</el-descriptions-item>
            <el-descriptions-item label="详细描述" :span="2">{{ order.description }}</el-descriptions-item>
          </el-descriptions>
        </el-card>

        <!-- 维修日志时间线 -->
        <el-card class="log-card" shadow="never" v-if="logs.length">
          <template #header><span>维修日志</span></template>
          <el-timeline>
            <el-timeline-item
              v-for="log in logs"
              :key="log.id"
              :timestamp="formatTime(log.createdAt)"
              placement="top"
            >
              <p>{{ log.content }}</p>
              <small v-if="log.operator">操作人：{{ log.operator.name }}</small>
            </el-timeline-item>
          </el-timeline>
        </el-card>

        <!-- 操作区域 -->
        <el-card class="action-card" shadow="never">
          <!-- 评价表单 -->
          <div v-if="order.status === 'PENDING_RATE'" class="rate-section">
            <h3>请对本次维修服务进行评价</h3>
            <el-form :model="rateForm" label-width="80px">
              <el-form-item label="评分">
                <el-rate v-model="rateForm.score" :max="5" show-score />
              </el-form-item>
              <el-form-item label="评价内容">
                <el-input v-model="rateForm.comment" type="textarea" :rows="3" placeholder="请分享您的评价（可选）" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" :loading="rating" @click="handleRate">提交评价</el-button>
              </el-form-item>
            </el-form>
          </div>

          <!-- 取消按钮 -->
          <div v-else-if="canCancel" class="cancel-section">
            <el-button type="danger" plain @click="handleCancel">取消报修</el-button>
          </div>

          <!-- 已完成 -->
          <div v-else-if="order.status === 'COMPLETED'" class="completed-section">
            <el-result icon="success" title="维修已完成" :sub-title="ratingInfo" />
          </div>

          <!-- 已取消 -->
          <div v-else-if="order.status === 'CANCELLED'" class="cancelled-section">
            <el-result icon="info" title="报修已取消" />
          </div>
        </el-card>
      </template>
    </div>
  </Layout>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getOrderDetail, cancelOrder, rateOrder } from '../../api'
import { ElMessage, ElMessageBox } from 'element-plus'
import Layout from '../../components/Layout.vue'

const route = useRoute()
const router = useRouter()
const loading = ref(true)
const rating = ref(false)

const order = ref(null)
const logs = ref([])
const orderRating = ref(null)

const rateForm = reactive({
  score: 5,
  comment: ''
})

const canCancel = computed(() => {
  const status = order.value?.status
  return status === 'PENDING_ASSIGN' || status === 'PENDING_ACCEPT'
})

const ratingInfo = computed(() => {
  if (orderRating.value) {
    return `评分：${orderRating.value.score}分${orderRating.value.comment ? ' - ' + orderRating.value.comment : ''}`
  }
  return '感谢您的耐心等待'
})

onMounted(async () => {
  try {
    const res = await getOrderDetail(route.params.id)
    order.value = res.data.order
    logs.value = res.data.logs || []
    orderRating.value = res.data.rating
  } catch (e) {
    router.back()
  } finally {
    loading.value = false
  }
})

async function handleRate() {
  if (!rateForm.score) {
    ElMessage.warning('请选择评分')
    return
  }
  rating.value = true
  try {
    await rateOrder(route.params.id, {
      score: rateForm.score,
      comment: rateForm.comment
    })
    ElMessage.success('评价成功')
    // 刷新页面
    const res = await getOrderDetail(route.params.id)
    order.value = res.data.order
    logs.value = res.data.logs || []
    orderRating.value = res.data.rating
  } catch (e) {
    // 错误已在拦截器处理
  } finally {
    rating.value = false
  }
}

async function handleCancel() {
  try {
    await ElMessageBox.confirm('确定要取消该报修单吗？', '确认取消', {
      confirmButtonText: '确定',
      cancelButtonText: '返回',
      type: 'warning'
    })
    await cancelOrder(route.params.id)
    ElMessage.success('已取消报修')
    const res = await getOrderDetail(route.params.id)
    order.value = res.data.order
    logs.value = res.data.logs || []
  } catch {}
}

function getStatusType(status) {
  const map = {
    PENDING_ASSIGN: 'warning',
    PENDING_ACCEPT: 'info',
    REPAIRING: 'primary',
    PENDING_RATE: 'success',
    COMPLETED: '',
    CANCELLED: 'danger'
  }
  return map[status] || 'info'
}

function getStatusName(status) {
  const map = {
    PENDING_ASSIGN: '待分配',
    PENDING_ACCEPT: '待接单',
    REPAIRING: '维修中',
    PENDING_RATE: '待评价',
    COMPLETED: '已完成',
    CANCELLED: '已取消'
  }
  return map[status] || status
}

function formatTime(time) {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN')
}
</script>

<style scoped>
.order-detail {
  max-width: 900px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
}

.page-header h2 {
  font-size: 20px;
  color: #303133;
}

.info-card, .log-card, .action-card {
  margin-bottom: 16px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.rate-section h3 {
  margin-bottom: 16px;
  color: #303133;
}

.cancel-section, .completed-section, .cancelled-section {
  padding: 20px 0;
  text-align: center;
}

.log-card p {
  margin: 0;
  color: #303133;
}

.log-card small {
  color: #909399;
}
</style>
