<template>
  <Layout>
    <div class="submit-repair">
      <div class="page-header">
        <h2>📝 提交报修申请</h2>
      </div>

      <el-card shadow="never">
        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-width="100px"
          label-position="right"
          size="large"
          style="max-width: 700px"
        >
          <el-form-item label="报修标题" prop="title">
            <el-input v-model="form.title" placeholder="请简要描述问题，如：水龙头损坏" />
          </el-form-item>

          <el-form-item label="所在位置" prop="location">
            <el-input v-model="form.location" placeholder="如：北区宿舍A栋301室" />
          </el-form-item>

          <el-form-item label="详细描述" prop="description">
            <el-input
              v-model="form.description"
              type="textarea"
              :rows="4"
              placeholder="请详细描述故障情况，便于维修员提前准备工具"
            />
          </el-form-item>

          <el-form-item label="图片链接" prop="imageUrl">
            <el-input v-model="form.imageUrl" placeholder="可选，图片的URL地址" />
          </el-form-item>

          <el-form-item>
            <el-button type="primary" :loading="submitting" @click="handleSubmit">
              提交报修
            </el-button>
            <el-button @click="$router.back()">取消</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>
  </Layout>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { createOrder } from '../../api'
import { ElMessage } from 'element-plus'
import Layout from '../../components/Layout.vue'

const router = useRouter()
const formRef = ref(null)
const submitting = ref(false)

const form = reactive({
  title: '',
  location: '',
  description: '',
  imageUrl: ''
})

const rules = {
  title: [{ required: true, message: '请输入报修标题', trigger: 'blur' }],
  location: [{ required: true, message: '请输入位置信息', trigger: 'blur' }],
  description: [{ required: true, message: '请输入详细描述', trigger: 'blur' }]
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    await createOrder({
      title: form.title,
      location: form.location,
      description: form.description,
      imageUrl: form.imageUrl || null
    })
    ElMessage.success('报修申请已提交')
    router.push('/student/orders')
  } catch (e) {
    // 错误已在拦截器处理
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.submit-repair {
  max-width: 900px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 24px;
}

.page-header h2 {
  font-size: 20px;
  color: #303133;
}
</style>
