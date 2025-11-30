<template>
  <div class="quick-generate">
    <el-alert
      title="快速生成模式"
      description="一键生成所有表的数据，系统会自动处理依赖关系。建议首次使用此模式。"
      type="info"
      :closable="false"
      show-icon
      style="margin-bottom: 20px"
    />

    <el-form :model="form" label-width="140px" label-position="left">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="用户数量">
            <el-input-number
              v-model="form.userCount"
              :min="1"
              :max="1000"
              :step="10"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="分类数量">
            <el-input-number
              v-model="form.categoryCount"
              :min="1"
              :max="100"
              :step="5"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="商品数量">
            <el-input-number
              v-model="form.productCount"
              :min="1"
              :max="1000"
              :step="10"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="地址数量">
            <el-input-number
              v-model="form.addressCount"
              :min="1"
              :max="500"
              :step="10"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="购物车数量">
            <el-input-number
              v-model="form.cartCount"
              :min="1"
              :max="500"
              :step="10"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="订单数量">
            <el-input-number
              v-model="form.orderCount"
              :min="1"
              :max="500"
              :step="10"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="订单详情数量">
            <el-input-number
              v-model="form.orderItemCount"
              :min="1"
              :max="1000"
              :step="10"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="支付记录数量">
            <el-input-number
              v-model="form.paymentCount"
              :min="1"
              :max="500"
              :step="10"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
      </el-row>

      <el-form-item>
        <el-button
          type="primary"
          size="large"
          :loading="loading"
          @click="handleGenerate"
          :icon="Loading"
        >
          开始生成
        </el-button>
        <el-button size="large" @click="resetForm">重置</el-button>
        <el-button size="large" @click="useDefault">使用默认值</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { Loading } from '@element-plus/icons-vue'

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
  userCount: 10,
  categoryCount: 5,
  productCount: 50,
  addressCount: 20,
  cartCount: 30,
  orderCount: 20,
  orderItemCount: 50,
  paymentCount: 20
})

const handleGenerate = () => {
  emit('generate', { ...form.value })
}

const resetForm = () => {
  form.value = {
    userCount: 0,
    categoryCount: 0,
    productCount: 0,
    addressCount: 0,
    cartCount: 0,
    orderCount: 0,
    orderItemCount: 0,
    paymentCount: 0
  }
}

const useDefault = () => {
  form.value = {
    userCount: 10,
    categoryCount: 5,
    productCount: 50,
    addressCount: 20,
    cartCount: 30,
    orderCount: 20,
    orderItemCount: 50,
    paymentCount: 20
  }
}
</script>

<style scoped>
.quick-generate {
  padding: 10px 0;
}
</style>

