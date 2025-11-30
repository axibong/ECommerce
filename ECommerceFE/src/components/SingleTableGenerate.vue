<template>
  <div class="single-generate">
    <el-alert
      title="单个表生成模式"
      description="针对单个表生成数据，支持自定义字段配置。注意：生成依赖表的数据时，请确保依赖数据已存在。"
      type="warning"
      :closable="false"
      show-icon
      style="margin-bottom: 20px"
    />

    <el-form :model="form" label-width="140px" label-position="left">
      <el-form-item label="选择表" required>
        <el-select
          v-model="form.tableName"
          placeholder="请选择要生成数据的表"
          style="width: 100%"
          filterable
          @change="handleTableChange"
        >
          <el-option
            v-for="table in tables"
            :key="table"
            :label="getTableLabel(table)"
            :value="table"
          />
        </el-select>
      </el-form-item>

      <!-- 依赖关系提示 -->
      <el-form-item v-if="form.tableName && dependencies.length > 0">
        <el-alert
          :title="`依赖关系提示`"
          type="warning"
          :closable="false"
          show-icon
        >
          <template #default>
            <div class="dependency-info">
              <p><strong>当前表：</strong>{{ getTableLabel(form.tableName) }}</p>
              <p><strong>依赖表：</strong></p>
              <ul class="dependency-list">
                <li v-for="dep in dependencies" :key="dep">
                  <el-tag type="warning" size="small">{{ getTableLabel(dep) }}</el-tag>
                </li>
              </ul>
              <p class="dependency-tip">⚠️ 请确保以上依赖表的数据已存在，否则生成可能失败！</p>
            </div>
          </template>
        </el-alert>
      </el-form-item>

      <el-form-item v-if="form.tableName && dependencies.length === 0">
        <el-alert
          title="无依赖关系"
          description="此表没有依赖关系，可以直接生成数据。"
          type="success"
          :closable="false"
          show-icon
        />
      </el-form-item>

      <el-form-item label="生成数量" required>
        <el-input-number
          v-model="form.count"
          :min="1"
          :max="1000"
          :step="10"
          style="width: 100%"
        />
        <div class="form-tip">建议单次生成数量不超过1000条</div>
      </el-form-item>

      <el-form-item>
        <el-checkbox v-model="showAdvanced">高级配置（字段自定义）</el-checkbox>
      </el-form-item>

      <el-collapse-transition>
        <div v-show="showAdvanced">
          <el-divider content-position="left">字段配置</el-divider>
          <div class="fields-config">
            <el-alert
              title="字段配置说明"
              type="info"
              :closable="false"
              style="margin-bottom: 15px"
            >
              <template #default>
                <div style="font-size: 12px; line-height: 1.6">
                  <p><strong>类型说明：</strong></p>
                  <ul style="margin: 5px 0; padding-left: 20px">
                    <li><strong>random</strong>: 随机生成（支持：chinese_name, phone, email, address, date, datetime, number, price）</li>
                    <li><strong>fixed</strong>: 固定值</li>
                  </ul>
                </div>
              </template>
            </el-alert>

            <div
              v-for="(field, index) in fieldConfigs"
              :key="index"
              class="field-item"
            >
              <el-row :gutter="10" align="middle">
                <el-col :span="6">
                  <el-select
                    v-model="field.name"
                    placeholder="选择字段"
                    style="width: 100%"
                    filterable
                    clearable
                    @change="handleFieldChange(index)"
                  >
                    <el-option
                      v-for="f in availableFields"
                      :key="f.name"
                      :label="`${f.label} (${f.name})`"
                      :value="f.name"
                      :disabled="isFieldSelected(f.name, index)"
                    />
                  </el-select>
                </el-col>
                <el-col :span="6">
                  <el-select
                    v-model="field.type"
                    placeholder="类型"
                    style="width: 100%"
                    @change="handleTypeChange(index)"
                  >
                    <el-option label="random" value="RANDOM" />
                    <el-option label="fixed" value="FIXED" />
                  </el-select>
                </el-col>
                <el-col :span="8">
                  <el-select
                    v-if="field.type === 'RANDOM'"
                    v-model="field.value"
                    placeholder="选择随机类型"
                    style="width: 100%"
                    filterable
                    clearable
                  >
                    <el-option
                      v-for="rt in randomTypes"
                      :key="rt.value"
                      :label="rt.label"
                      :value="rt.value"
                    />
                  </el-select>
                  <el-input
                    v-else
                    v-model="field.value"
                    placeholder="输入固定值"
                    clearable
                  />
                </el-col>
                <el-col :span="4">
                  <el-button
                    type="danger"
                    :icon="Delete"
                    circle
                    @click="removeField(index)"
                  />
                </el-col>
              </el-row>
            </div>

            <el-button
              type="primary"
              :icon="Plus"
              text
              @click="addField"
              style="margin-top: 10px"
            >
              添加字段配置
            </el-button>
          </div>
        </div>
      </el-collapse-transition>

      <el-form-item style="margin-top: 20px">
        <el-button
          type="primary"
          size="large"
          :loading="loading"
          @click="handleGenerate"
          :icon="Loading"
          :disabled="!form.tableName || !form.count"
        >
          开始生成
        </el-button>
        <el-button size="large" @click="resetForm">重置</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { Loading, Plus, Delete } from '@element-plus/icons-vue'
import { 
  getDependencies, 
  getTableFields, 
  TABLE_LABELS,
  RANDOM_TYPES
} from '../utils/tableConfig'

const props = defineProps({
  tables: {
    type: Array,
    default: () => []
  },
  loading: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['generate'])

const form = ref({
  tableName: '',
  count: 10
})

const showAdvanced = ref(false)
const fieldConfigs = ref([])

// 依赖关系
const dependencies = computed(() => {
  if (!form.value.tableName) return []
  return getDependencies(form.value.tableName)
})

// 可用字段列表
const availableFields = computed(() => {
  if (!form.value.tableName) return []
  return getTableFields(form.value.tableName)
})

// 随机类型选项
const randomTypes = computed(() => RANDOM_TYPES)

const getTableLabel = (table) => {
  return `${TABLE_LABELS[table] || table} (${table})`
}

// 检查字段是否已被选择（排除当前索引）
const isFieldSelected = (fieldName, currentIndex) => {
  return fieldConfigs.value.some((field, index) => 
    index !== currentIndex && field.name === fieldName
  )
}

// 表变化时重置字段配置
const handleTableChange = () => {
  fieldConfigs.value = []
  showAdvanced.value = false
}

// 字段变化时重置值
const handleFieldChange = (index) => {
  const field = fieldConfigs.value[index]
  if (field.name) {
    // 可以根据字段类型自动设置合适的随机类型
    field.value = ''
  }
}

// 类型变化时重置值
const handleTypeChange = (index) => {
  fieldConfigs.value[index].value = ''
}

const addField = () => {
  fieldConfigs.value.push({
    name: '',
    type: 'RANDOM',
    value: ''
  })
}

const removeField = (index) => {
  fieldConfigs.value.splice(index, 1)
}

const handleGenerate = () => {
  if (!form.value.tableName) {
    return
  }

  const request = {
    tableName: form.value.tableName,
    count: form.value.count
  }

  // 如果有字段配置，添加到请求中
  if (fieldConfigs.value.length > 0) {
    const fields = {}
    fieldConfigs.value.forEach(field => {
      if (field.name && field.type && field.value) {
        fields[field.name] = {
          type: field.type,
          value: field.value
        }
      }
    })
    if (Object.keys(fields).length > 0) {
      request.fields = fields
    }
  }

  emit('generate', request)
}

const resetForm = () => {
  form.value = {
    tableName: '',
    count: 10
  }
  fieldConfigs.value = []
  showAdvanced.value = false
}

// 监听表名变化，更新可用字段
watch(() => form.value.tableName, () => {
  if (showAdvanced.value && fieldConfigs.value.length > 0) {
    // 清空已配置的字段（因为表变了）
    fieldConfigs.value = []
  }
})
</script>

<style scoped>
.single-generate {
  padding: 10px 0;
}

.form-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 5px;
}

.fields-config {
  padding: 15px;
  background: #f5f7fa;
  border-radius: 4px;
}

.field-item {
  margin-bottom: 10px;
}

.dependency-info {
  font-size: 13px;
  line-height: 1.8;
}

.dependency-list {
  margin: 8px 0;
  padding-left: 20px;
}

.dependency-list li {
  margin: 5px 0;
}

.dependency-tip {
  margin-top: 10px;
  color: #e6a23c;
  font-weight: 500;
}

:deep(.el-divider__text) {
  background-color: #f5f7fa;
}
</style>

