<template>
  <div class="batch-generate">
    <el-alert
      title="批量生成模式"
      description="可以同时配置多个表的数据生成，系统会自动处理依赖关系和生成顺序。"
      type="success"
      :closable="false"
      show-icon
      style="margin-bottom: 20px"
    />

    <div class="batch-config">
      <div
        v-for="(item, index) in batchItems"
        :key="index"
        class="batch-item"
      >
        <el-card shadow="hover">
          <template #header>
            <div class="item-header">
              <span>配置 {{ index + 1 }}</span>
              <el-button
                type="danger"
                :icon="Delete"
                text
                @click="removeItem(index)"
                :disabled="batchItems.length === 1"
              >
                删除
              </el-button>
            </div>
          </template>

          <el-form :model="item" label-width="100px" label-position="left">
            <el-form-item label="选择表" required>
              <el-select
                v-model="item.tableName"
                placeholder="请选择表"
                style="width: 100%"
                filterable
                @change="handleTableChange(index)"
              >
                <el-option
                  v-for="table in tables"
                  :key="table"
                  :label="getTableLabel(table)"
                  :value="table"
                />
              </el-select>
            </el-form-item>

            <el-form-item label="生成数量" required>
              <el-input-number
                v-model="item.count"
                :min="1"
                :max="1000"
                :step="10"
                style="width: 100%"
              />
            </el-form-item>

            <el-form-item>
              <el-checkbox v-model="item.showAdvanced" @change="handleAdvancedChange(index)">
                高级配置（字段自定义）
              </el-checkbox>
            </el-form-item>

            <el-collapse-transition>
              <div v-show="item.showAdvanced">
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
                    v-for="(field, fieldIndex) in item.fieldConfigs"
                    :key="fieldIndex"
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
                          @change="handleFieldChange(index, fieldIndex)"
                        >
                          <el-option
                            v-for="f in getAvailableFields(item.tableName)"
                            :key="f.name"
                            :label="`${f.label} (${f.name})`"
                            :value="f.name"
                            :disabled="isFieldSelected(f.name, index, fieldIndex)"
                          />
                        </el-select>
                      </el-col>
                      <el-col :span="6">
                        <el-select
                          v-model="field.type"
                          placeholder="类型"
                          style="width: 100%"
                          @change="handleTypeChange(index, fieldIndex)"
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
                          @click="removeField(index, fieldIndex)"
                        />
                      </el-col>
                    </el-row>
                  </div>

                  <el-button
                    type="primary"
                    :icon="Plus"
                    text
                    @click="addField(index)"
                    style="margin-top: 10px"
                  >
                    添加字段配置
                  </el-button>
                </div>
              </div>
            </el-collapse-transition>
          </el-form>
        </el-card>
      </div>

      <el-button
        type="primary"
        :icon="Plus"
        @click="addItem"
        style="width: 100%; margin-top: 15px"
      >
        添加表配置
      </el-button>
    </div>

    <el-form-item style="margin-top: 30px">
      <el-button
        type="primary"
        size="large"
        :loading="loading"
        @click="handleGenerate"
        :icon="Loading"
        :disabled="!isValid"
      >
        开始批量生成
      </el-button>
      <el-button size="large" @click="resetForm">重置</el-button>
      <el-button size="large" @click="addAllTables">添加所有表</el-button>
    </el-form-item>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { Loading, Plus, Delete } from '@element-plus/icons-vue'
import { 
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

const batchItems = ref([
  {
    tableName: '',
    count: 10,
    showAdvanced: false,
    fieldConfigs: []
  }
])

const randomTypes = computed(() => RANDOM_TYPES)

const getTableLabel = (table) => {
  return `${TABLE_LABELS[table] || table} (${table})`
}

// 获取可用字段列表
const getAvailableFields = (tableName) => {
  if (!tableName) return []
  return getTableFields(tableName)
}

// 检查字段是否已被选择（排除当前索引）
const isFieldSelected = (fieldName, itemIndex, fieldIndex) => {
  const item = batchItems.value[itemIndex]
  if (!item || !item.fieldConfigs) return false
  return item.fieldConfigs.some((field, index) => 
    index !== fieldIndex && field.name === fieldName
  )
}

// 表变化时重置字段配置
const handleTableChange = (index) => {
  const item = batchItems.value[index]
  if (item.showAdvanced && item.fieldConfigs && item.fieldConfigs.length > 0) {
    item.fieldConfigs = []
  }
}

// 高级配置变化
const handleAdvancedChange = (index) => {
  const item = batchItems.value[index]
  if (item.showAdvanced && (!item.fieldConfigs || item.fieldConfigs.length === 0)) {
    item.fieldConfigs = []
  }
}

// 字段变化
const handleFieldChange = (itemIndex, fieldIndex) => {
  const item = batchItems.value[itemIndex]
  if (item.fieldConfigs && item.fieldConfigs[fieldIndex]) {
    item.fieldConfigs[fieldIndex].value = ''
  }
}

// 类型变化
const handleTypeChange = (itemIndex, fieldIndex) => {
  const item = batchItems.value[itemIndex]
  if (item.fieldConfigs && item.fieldConfigs[fieldIndex]) {
    item.fieldConfigs[fieldIndex].value = ''
  }
}

// 添加字段配置
const addField = (index) => {
  const item = batchItems.value[index]
  if (!item.fieldConfigs) {
    item.fieldConfigs = []
  }
  item.fieldConfigs.push({
    name: '',
    type: 'RANDOM',
    value: ''
  })
}

// 删除字段配置
const removeField = (itemIndex, fieldIndex) => {
  const item = batchItems.value[itemIndex]
  if (item.fieldConfigs) {
    item.fieldConfigs.splice(fieldIndex, 1)
  }
}

const isValid = computed(() => {
  return batchItems.value.every(
    item => item.tableName && item.count > 0
  )
})

const addItem = () => {
  batchItems.value.push({
    tableName: '',
    count: 10,
    showAdvanced: false,
    fieldConfigs: []
  })
}

const removeItem = (index) => {
  if (batchItems.value.length > 1) {
    batchItems.value.splice(index, 1)
  }
}

const addAllTables = () => {
  const defaultCounts = {
    users: 10,
    categories: 5,
    products: 50,
    addresses: 20,
    cart: 30,
    orders: 20,
    order_items: 50,
    payments: 20
  }

  batchItems.value = props.tables.map(table => ({
    tableName: table,
    count: defaultCounts[table] || 10,
    showAdvanced: false,
    fieldConfigs: []
  }))
}

const handleGenerate = () => {
  if (!isValid.value) {
    return
  }

  const request = {
    requests: batchItems.value.map(item => {
      const req = {
        tableName: item.tableName,
        count: item.count
      }
      
      // 如果有字段配置，添加到请求中
      if (item.showAdvanced && item.fieldConfigs && item.fieldConfigs.length > 0) {
        const fields = {}
        item.fieldConfigs.forEach(field => {
          if (field.name && field.type && field.value) {
            fields[field.name] = {
              type: field.type,
              value: field.value
            }
          }
        })
        if (Object.keys(fields).length > 0) {
          req.fields = fields
        }
      }
      
      return req
    }),
    autoGenerateDependencies: true,
    autoSortByDependency: true
  }

  emit('generate', request)
}

const resetForm = () => {
  batchItems.value = [
    {
      tableName: '',
      count: 10,
      showAdvanced: false,
      fieldConfigs: []
    }
  ]
}
</script>

<style scoped>
.batch-generate {
  padding: 10px 0;
}

.batch-config {
  margin-bottom: 20px;
}

.batch-item {
  margin-bottom: 15px;
}

.item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
}

.fields-config {
  padding: 15px;
  background: #f5f7fa;
  border-radius: 4px;
}

.field-item {
  margin-bottom: 10px;
}

:deep(.el-divider__text) {
  background-color: #f5f7fa;
}
</style>

