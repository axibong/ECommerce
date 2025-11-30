<template>
  <div id="app">
    <el-container>
      <el-header>
        <div class="header-content">
          <h1>电商数据生成器</h1>
          <p class="subtitle">快速生成测试数据，支持自定义配置</p>
        </div>
      </el-header>
      <el-main>
        <DataGenerator />
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import DataGenerator from './components/DataGenerator.vue'
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

#app {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.el-header {
  background: rgba(255, 255, 255, 0.95);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  padding: 0 40px;
}

.header-content h1 {
  color: #303133;
  font-size: 28px;
  font-weight: 600;
  margin-bottom: 5px;
}

.subtitle {
  color: #909399;
  font-size: 14px;
}

.el-main {
  padding: 30px;
  max-width: 1400px;
  margin: 0 auto;
  width: 100%;
}
</style>

