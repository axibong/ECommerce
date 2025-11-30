<template>
  <div class="data-generator">
    <el-card class="main-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span>数据生成工具</span>
        </div>
      </template>

      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <!-- 快速生成标签页 -->
        <el-tab-pane label="快速生成" name="quick">
          <QuickGenerate 
            :tables="tables" 
            @generate="handleQuickGenerate"
            :loading="loading"
          />
        </el-tab-pane>

        <!-- 单个表生成标签页 -->
        <el-tab-pane label="单个表生成" name="single">
          <SingleTableGenerate 
            :tables="tables" 
            @generate="handleSingleGenerate"
            :loading="loading"
          />
        </el-tab-pane>

        <!-- 批量生成标签页 -->
        <el-tab-pane label="批量生成" name="batch">
          <BatchGenerate 
            :tables="tables" 
            @generate="handleBatchGenerate"
            :loading="loading"
          />
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 生成历史/结果展示 -->
    <el-card v-if="generateHistory.length > 0" class="history-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span>生成历史</span>
          <el-button type="text" @click="clearHistory">清空</el-button>
        </div>
      </template>
      <el-timeline>
        <el-timeline-item
          v-for="(item, index) in generateHistory"
          :key="index"
          :timestamp="item.timestamp"
          :type="item.type"
          placement="top"
        >
          <el-card>
            <h4>{{ item.title }}</h4>
            <p>{{ item.message }}</p>
          </el-card>
        </el-timeline-item>
      </el-timeline>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getTables, generateData, batchGenerate, batchGenerateData } from '../api/generator'
import QuickGenerate from './QuickGenerate.vue'
import SingleTableGenerate from './SingleTableGenerate.vue'
import BatchGenerate from './BatchGenerate.vue'

const activeTab = ref('quick')
const tables = ref([])
const loading = ref(false)
const generateHistory = ref([])

// 加载表列表
const loadTables = async () => {
  try {
    const response = await getTables()
    tables.value = response.data || []
  } catch (error) {
    ElMessage.error('加载表列表失败: ' + error.message)
  }
}

// 处理快速生成
const handleQuickGenerate = async (params) => {
  loading.value = true
  try {
    const response = await batchGenerate(params)
    addHistory('success', '快速生成', response.message || '生成成功')
    ElMessage.success('生成成功！')
  } catch (error) {
    addHistory('danger', '快速生成', '生成失败: ' + error.message)
    ElMessage.error('生成失败: ' + error.message)
  } finally {
    loading.value = false
  }
}

// 处理单个表生成
const handleSingleGenerate = async (request) => {
  loading.value = true
  try {
    const response = await generateData(request)
    addHistory('success', `生成 ${request.tableName}`, 
      `成功生成 ${response.data || 0} 条数据`)
    ElMessage.success(`成功生成 ${response.data || 0} 条数据`)
  } catch (error) {
    addHistory('danger', `生成 ${request.tableName}`, '生成失败: ' + error.message)
    ElMessage.error('生成失败: ' + error.message)
  } finally {
    loading.value = false
  }
}

// 处理批量生成
const handleBatchGenerate = async (request) => {
  loading.value = true
  try {
    const response = await batchGenerateData(request)
    addHistory('success', '批量生成', response.message || '生成成功')
    ElMessage.success('批量生成成功！')
  } catch (error) {
    addHistory('danger', '批量生成', '生成失败: ' + error.message)
    ElMessage.error('生成失败: ' + error.message)
  } finally {
    loading.value = false
  }
}

// 添加历史记录
const addHistory = (type, title, message) => {
  generateHistory.value.unshift({
    type,
    title,
    message,
    timestamp: new Date().toLocaleString('zh-CN')
  })
  // 只保留最近20条记录
  if (generateHistory.value.length > 20) {
    generateHistory.value = generateHistory.value.slice(0, 20)
  }
}

// 清空历史
const clearHistory = () => {
  generateHistory.value = []
}

// 标签切换
const handleTabChange = (name) => {
  // 可以在这里添加切换逻辑
}

onMounted(() => {
  loadTables()
})
</script>

<style scoped>
.data-generator {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.main-card {
  background: rgba(255, 255, 255, 0.98);
  border-radius: 12px;
}

.history-card {
  background: rgba(255, 255, 255, 0.98);
  border-radius: 12px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
  font-size: 16px;
}

:deep(.el-tabs__item) {
  font-size: 15px;
  font-weight: 500;
}

:deep(.el-timeline-item__timestamp) {
  color: #909399;
  font-size: 13px;
}
</style>

