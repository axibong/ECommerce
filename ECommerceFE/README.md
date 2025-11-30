# 电商数据生成器 - 前端

## 技术栈

- **Vue 3** 
- **Element Plus** 
- **Axios** 
- **Vite** 

## 功能特性

1. **快速生成模式** - 一键生成所有表的数据，自动处理依赖关系
2. **单个表生成** - 针对单个表生成数据，支持自定义字段配置
3. **多张表生成** - 同时配置多个表的数据生成
4. **生成历史** - 记录所有生成操作的历史

## 安装和运行

### 1. 安装依赖

```bash
cd ECommerceFE
npm install
```

### 2. 启动开发服务器

```bash
npm run dev
```

应用将在 `http://localhost:3000` 启动。

## 项目结构

```
ECommerceFE/
├── public/              # 静态资源
├── src/
│   ├── api/            # API 服务
│   │   └── generator.js # 数据生成 API
│   ├── components/     # Vue 组件
│   │   ├── DataGenerator.vue      # 主组件
│   │   ├── QuickGenerate.vue      # 快速生成组件
│   │   ├── SingleTableGenerate.vue # 单个表生成组件
│   │   └── BatchGenerate.vue      # 批量生成组件
│   ├── App.vue         # 根组件
│   └── main.js         # 入口文件
├── index.html          # HTML 模板
├── vite.config.js      # Vite 配置
└── package.json        # 项目配置
```

## API 配置

前端默认通过代理访问后端 API（`http://localhost:8080`），代理配置在 `vite.config.js` 中。

如果需要修改后端地址，请编辑 `vite.config.js` 中的 `proxy` 配置。

## 注意事项

1. 确保后端服务已启动（默认端口 8080）
2. 建议单次生成数量不超过 1000 条，避免超时
4. 生成依赖表的数据时，请确保依赖数据已存在

