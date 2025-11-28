# SDR-Vue - 突发灾害救援系统管理后台

## 项目简介

SDR-Vue 是突发灾害救援系统的管理后台前端项目，基于 **Vue 3 + TypeScript + Vite** 构建。项目使用了 Element Plus 作为 UI 组件库，Pinia 进行状态管理，ECharts 进行数据可视化展示。主要用于管理员对灾害事件、救援任务、人员物资等进行综合管理和调度。

## 技术栈

- **核心框架**: Vue 3, TypeScript
- **构建工具**: Vite
- **UI 组件库**: Element Plus
- **状态管理**: Pinia
- **路由管理**: Vue Router
- **HTTP 请求**: Axios
- **图表库**: ECharts
- **地图服务**: AMap (高德地图)
- **工具库**: Day.js, PapaParse, Crypto-JS

## 目录结构

```
SDR-Vue/
├── public/              # 静态资源
├── src/
│   ├── api/             # API 接口封装
│   ├── components/      # 公共组件
│   ├── modules/         # 业务模块 (如 Auth, Common)
│   ├── router/          # 路由配置
│   ├── stores/          # Pinia 状态管理
│   ├── styles/          # 全局样式
│   ├── types/           # TypeScript 类型定义
│   ├── utils/           # 工具函数 (CSV处理, 验证等)
│   ├── views/           # 页面视图 (Admin, Dashboard 等)
│   ├── App.vue          # 根组件
│   └── main.ts          # 入口文件
├── .env                 # 环境变量配置
├── index.html           # HTML 模板
├── package.json         # 项目依赖与脚本
├── tsconfig.json        # TypeScript 配置
└── vite.config.ts       # Vite 配置
```

## 环境要求

- Node.js: `^20.19.0` 或 `>=22.12.0`
- npm / yarn / pnpm

## 快速开始

### 1. 安装依赖

```bash
npm install
```

### 2. 启动开发服务器

```bash
npm run dev
```
启动后访问控制台输出的地址 (通常为 `http://localhost:5173`)。

### 3. 构建生产版本

```bash
npm run build
```
构建产物将输出到 `dist` 目录。

### 4. 代码检查与修复

```bash
# 运行类型检查
npm run type-check

# 运行 Lint 检查
npm run lint

# 自动修复 Lint 问题
npm run lint:fix
```

## 环境变量

请参考 `.env` 文件配置后端 API 地址和其他全局变量。

## 贡献指南

1. Fork 本仓库
2. 新建 feature 分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 提交 Pull Request
