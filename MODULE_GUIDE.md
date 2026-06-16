# 🧮 生活记账本 — 模块拆解与开发指南

## 项目概述

跨平台记账应用，支持 Android + iOS + 微信小程序 + H5(公众号)。

| 层级 | 技术 |
|------|------|
| 前端 | UniApp (Vue 3) |
| 后端 | Spring Boot 3 + MyBatis-Plus |
| 数据库 | MySQL 8.0 |
| 鉴权 | JWT |

---

## ✅ 已完成：后端模块（Module 0）

后端所有代码已编写完成，位于 `backend/` 目录：

```
backend/src/main/java/com/bookkeeper/
├── BookKeeperApplication.java          # 启动类
├── entity/                             # 实体类
│   ├── User.java                       # 用户
│   ├── Category.java                   # 分类
│   ├── Record.java                     # 记账记录
│   └── Budget.java                     # 预算
├── dto/                                # 数据传输对象
│   ├── LoginDTO.java                   # 登录请求
│   ├── RegisterDTO.java                # 注册请求
│   └── RecordDTO.java                  # 记账请求
├── common/                             # 公共类
│   └── Result.java                     # 统一响应
├── mapper/                             # 数据访问层
│   ├── UserMapper.java
│   ├── CategoryMapper.java
│   ├── RecordMapper.java               # 含自定义统计SQL
│   └── BudgetMapper.java
├── service/                            # 业务逻辑层
│   ├── UserService.java                # 注册/登录/用户信息
│   ├── RecordService.java              # 记账CRUD/概览/统计
│   ├── CategoryService.java            # 分类管理
│   └── BudgetService.java              # 预算管理
├── controller/                         # 控制器层
│   ├── UserController.java             # /api/user/*
│   ├── RecordController.java           # /api/record/*
│   ├── CategoryController.java         # /api/category/*
│   └── BudgetController.java           # /api/budget/*
├── config/                             # 配置类
│   ├── CorsConfig.java                 # 跨域配置
│   ├── JwtInterceptor.java             # JWT拦截器
│   ├── WebMvcConfig.java               # 拦截器注册
│   └── MybatisPlusConfig.java          # 分页插件
└── utils/                              # 工具类
    └── JwtUtil.java                    # JWT生成/验证

backend/src/main/resources/
├── application.yml                     # 应用配置
└── schema.sql                          # 数据库初始化脚本
```

### 后端 API 接口清单

| 方法 | 路径 | 说明 | 需登录 |
|------|------|------|--------|
| POST | /api/user/register | 用户注册 | ❌ |
| POST | /api/user/login | 用户登录 | ❌ |
| GET | /api/user/info | 获取用户信息 | ✅ |
| PUT | /api/user/info | 更新用户信息 | ✅ |
| GET | /api/category/default | 获取默认分类 | ❌ |
| GET | /api/category/list | 获取用户分类 | ✅ |
| POST | /api/category/add | 添加自定义分类 | ✅ |
| DELETE | /api/category/{id} | 删除分类 | ✅ |
| POST | /api/record/add | 添加记账记录 | ✅ |
| PUT | /api/record/{id} | 更新记账记录 | ✅ |
| DELETE | /api/record/{id} | 删除记账记录 | ✅ |
| GET | /api/record/list | 分页查询记录 | ✅ |
| GET | /api/record/overview | 首页概览数据 | ✅ |
| GET | /api/record/stats/category | 按分类统计 | ✅ |
| GET | /api/record/stats/day | 按日统计趋势 | ✅ |
| POST | /api/budget/set | 设置月度预算 | ✅ |
| GET | /api/budget?month=2024-01 | 获取月度预算 | ✅ |

---

## 📋 剩余模块拆解

以下将剩余工作拆分为 **5 个独立模块**，每个模块可独立开发，按顺序执行。

---

## 🔷 Module 1：环境搭建与后端启动

### 目标
安装必要软件，初始化数据库，确保后端可正常运行。

### 步骤

1. **安装 JDK 17+**
   - 下载：https://adoptium.net/
   - 配置 JAVA_HOME 环境变量

2. **安装 MySQL 8.0**
   - 下载：https://dev.mysql.com/downloads/mysql/
   - 启动 MySQL 服务
   - 执行 `backend/src/main/resources/schema.sql` 初始化数据库：
     ```bash
     mysql -u root -p < backend/src/main/resources/schema.sql
     ```

3. **修改数据库配置**
   - 编辑 `backend/src/main/resources/application.yml`
   - 修改 MySQL 用户名和密码：
     ```yaml
     spring:
       datasource:
         username: root        # 改为你的用户名
         password: 123456      # 改为你的密码
     ```

4. **启动后端**
   ```bash
   cd backend
   mvn spring-boot:run
   ```
   - 启动成功后访问：http://localhost:8080/api/category/default
   - 应返回默认分类的 JSON 数据

5. **安装 Node.js 16+**
   - 下载：https://nodejs.org/

### 验证标准
- 后端启动无报错
- 访问 API 返回 JSON 数据

---

## 🔷 Module 2：UniApp 前端项目搭建

### 目标
创建 UniApp 项目，配置基础框架、路由、请求封装、状态管理。

### 步骤

1. **创建 UniApp 项目**（使用 Vue 3 + Vite）
   ```bash
   npx degit dcloudio/uni-preset-vue#vite-ts frontend
   cd frontend
   npm install
   ```

2. **安装依赖**
   ```bash
   # UI 组件库
   npm install uview-plus
   
   # 状态管理
   npm install pinia
   
   # 图表库（用于统计页面）
   npm install @qiun/ucharts
   ```

3. **项目目录结构**
   ```
   frontend/src/
   ├── pages/                    # 页面
   │   ├── index/                # 首页（概览）
   │   ├── login/                # 登录注册
   │   ├── record/               # 记账页
   │   ├── record-detail/        # 记录详情/编辑
   │   ├── stats/                # 统计页
   │   └── mine/                 # 我的
   ├── components/               # 公共组件
   │   ├── RecordItem.vue        # 记录列表项
   │   └── CategoryPicker.vue    # 分类选择器
   ├── api/                      # 接口封装
   │   ├── request.js            # 请求基础封装（含Token拦截）
   │   ├── user.js               # 用户接口
   │   ├── record.js             # 记账接口
   │   ├── category.js           # 分类接口
   │   └── budget.js             # 预算接口
   ├── store/                    # Pinia 状态管理
   │   └── user.js               # 用户状态（Token/用户信息）
   ├── static/                   # 静态资源
   ├── utils/                    # 工具函数
   │   └── format.js             # 日期/金额格式化
   ├── App.vue                   # 根组件
   ├── main.js                   # 入口文件
   ├── manifest.json             # 应用配置
   ├── pages.json                # 页面路由配置
   └── uni.scss                  # 全局样式变量
   ```

4. **核心文件说明**

   **pages.json** — 页面路由与 TabBar 配置：
   ```json
   {
     "pages": [
       { "path": "pages/index/index", "style": { "navigationBarTitleText": "首页" } },
       { "path": "pages/record/index", "style": { "navigationBarTitleText": "记账" } },
       { "path": "pages/stats/index", "style": { "navigationBarTitleText": "统计" } },
       { "path": "pages/mine/index", "style": { "navigationBarTitleText": "我的" } },
       { "path": "pages/login/index", "style": { "navigationBarTitleText": "登录" } }
     ],
     "tabBar": {
       "color": "#999",
       "selectedColor": "#FF6B6B",
       "list": [
         { "pagePath": "pages/index/index", "text": "首页", "iconPath": "static/tab/home.png", "selectedIconPath": "static/tab/home-active.png" },
         { "pagePath": "pages/record/index", "text": "记账", "iconPath": "static/tab/add.png", "selectedIconPath": "static/tab/add-active.png" },
         { "pagePath": "pages/stats/index", "text": "统计", "iconPath": "static/tab/chart.png", "selectedIconPath": "static/tab/chart-active.png" },
         { "pagePath": "pages/mine/index", "text": "我的", "iconPath": "static/tab/user.png", "selectedIconPath": "static/tab/user-active.png" }
       ]
     },
     "globalStyle": {
       "navigationBarTextStyle": "black",
       "navigationBarTitleText": "生活记账本",
       "navigationBarBackgroundColor": "#FFFFFF",
       "backgroundColor": "#F5F5F5"
     }
   }
   ```

   **api/request.js** — 请求封装（关键文件）：
   ```javascript
   const BASE_URL = 'http://localhost:8080'
   
   const request = (options) => {
     return new Promise((resolve, reject) => {
       uni.request({
         url: BASE_URL + options.url,
         method: options.method || 'GET',
         data: options.data || {},
         header: {
           'Content-Type': 'application/json',
           'Authorization': uni.getStorageSync('token') ? 'Bearer ' + uni.getStorageSync('token') : ''
         },
         success: (res) => {
           if (res.statusCode === 401) {
             // Token 过期，跳转登录
             uni.removeStorageSync('token')
             uni.reLaunch({ url: '/pages/login/index' })
             reject(new Error('未登录'))
             return
           }
           if (res.data.code === 200) {
             resolve(res.data)
           } else {
             uni.showToast({ title: res.data.message, icon: 'none' })
             reject(res.data)
           }
         },
         fail: (err) => {
           uni.showToast({ title: '网络错误', icon: 'none' })
           reject(err)
         }
       })
     })
   }
   
   export default request
   ```

   **api/record.js** — 记账接口封装示例：
   ```javascript
   import request from './request'
   
   // 添加记录
   export const addRecord = (data) => request({ url: '/api/record/add', method: 'POST', data })
   
   // 获取记录列表
   export const getRecordList = (params) => request({ url: '/api/record/list', method: 'GET', data: params })
   
   // 获取概览
   export const getOverview = () => request({ url: '/api/record/overview', method: 'GET' })
   
   // 删除记录
   export const deleteRecord = (id) => request({ url: `/api/record/${id}`, method: 'DELETE' })
   
   // 按分类统计
   export const statsByCategory = (params) => request({ url: '/api/record/stats/category', method: 'GET', data: params })
   
   // 按日统计
   export const statsByDay = (params) => request({ url: '/api/record/stats/day', method: 'GET', data: params })
   ```

   **store/user.js** — 用户状态管理：
   ```javascript
   import { defineStore } from 'pinia'
   
   export const useUserStore = defineStore('user', {
     state: () => ({
       token: uni.getStorageSync('token') || '',
       userInfo: JSON.parse(uni.getStorageSync('userInfo') || '{}')
     }),
     getters: {
       isLoggedIn: (state) => !!state.token
     },
     actions: {
       setLoginData(data) {
         this.token = data.token
         this.userInfo = { userId: data.userId, username: data.username, nickname: data.nickname, avatar: data.avatar }
         uni.setStorageSync('token', data.token)
         uni.setStorageSync('userInfo', JSON.stringify(this.userInfo))
       },
       logout() {
         this.token = ''
         this.userInfo = {}
         uni.removeStorageSync('token')
         uni.removeStorageSync('userInfo')
         uni.reLaunch({ url: '/pages/login/index' })
       }
     }
   })
   ```

### 验证标准
- `npm run dev:h5` 可正常启动
- 页面路由跳转正常
- TabBar 显示正确

---

## 🔷 Module 3：用户模块（登录/注册）

### 目标
实现用户注册、登录、个人信息展示与修改。

### 页面清单

1. **pages/login/index.vue** — 登录注册页
   - 顶部：应用 Logo + 名称
   - 中部：用户名/密码输入框
   - 底部：登录/注册切换按钮
   - 登录成功后跳转首页
   - 样式：渐变背景、圆角卡片、主题色 #FF6B6B

2. **pages/mine/index.vue** — 我的页面
   - 顶部：头像 + 昵称 + 用户名
   - 中部：功能列表（修改昵称、关于我们、退出登录）
   - 退出登录调用 `store.logout()`

### 接口对接
- `POST /api/user/register` → 注册
- `POST /api/user/login` → 登录，存储 Token
- `GET /api/user/info` → 获取用户信息
- `PUT /api/user/info` → 修改昵称/头像

### 关键逻辑
- App.vue 的 `onLaunch` 中检查 Token，未登录跳转登录页
- 所有 API 请求自动携带 Token（request.js 已处理）
- 401 响应自动跳转登录页

### 验证标准
- 注册新用户成功
- 登录后 Token 存储到本地
- 我的页面显示用户信息
- 退出登录后跳转登录页

---

## 🔷 Module 4：记账模块（核心功能）

### 目标
实现记账记录的添加、编辑、删除、列表查询，分类选择。

### 页面清单

1. **pages/index/index.vue** — 首页概览
   - 顶部卡片：今日支出/收入、本月支出/收入
   - 中部：快速记账按钮（浮动按钮或中部入口）
   - 下部：最近5条记录列表
   - 接口：`GET /api/record/overview`

2. **pages/record/index.vue** — 记账页（核心页面）
   - 顶部：支出/收入 Tab 切换
   - 金额输入区：大字体显示金额
   - 分类选择区：宫格布局，显示图标+名称
   - 日期选择：默认今天，可修改
   - 备注输入：可选
   - 保存按钮
   - 接口：`POST /api/record/add`、`GET /api/category/list`

3. **pages/record-detail/index.vue** — 记录详情/编辑
   - 显示记录详情
   - 支持编辑和删除
   - 接口：`PUT /api/record/{id}`、`DELETE /api/record/{id}`

### 组件清单

1. **components/RecordItem.vue** — 记录列表项
   - Props: record (对象)
   - 显示：分类图标 + 分类名 + 备注 + 金额（支出红色/收入绿色）
   - 点击跳转详情页

2. **components/CategoryPicker.vue** — 分类选择器
   - Props: type (1支出/2收入)
   - 宫格布局，选中高亮
   - 接口：`GET /api/category/list?type=1`

### 样式要点
- 主题色：#FF6B6B（支出）、#4ECB73（收入）
- 金额字体：DIN Alternate 或等宽字体
- 分类宫格：4列，每项居中，图标40rpx
- 记账页金额区：大字体 80rpx

### 验证标准
- 可添加支出/收入记录
- 首页概览数据正确
- 记录列表按日期倒序
- 可编辑和删除记录
- 分类选择正常

---

## 🔷 Module 5：统计模块（数据可视化）

### 目标
实现按分类的饼图统计和按日的趋势折线图，预算管理。

### 页面清单

1. **pages/stats/index.vue** — 统计页
   - 顶部：月份选择器（左右切换）
   - 支出/收入 Tab 切换
   - 中部：饼图（按分类统计）
   - 下部：分类排行列表（分类名 + 金额 + 占比%）
   - 底部：月度预算进度条
   - 接口：
     - `GET /api/record/stats/category?type=1&month=2024-01`
     - `GET /api/budget?month=2024-01`

2. **预算设置弹窗**（在统计页内）
   - 输入月度预算金额
   - 接口：`POST /api/budget/set`

### 图表实现
使用 `@qiun/ucharts`（UniApp 专用图表库）：

```vue
<template>
  <qiun-ucharts type="pie" :opts="chartOpts" :chartData="chartData" />
</template>

<script setup>
import { ref } from 'vue'
import { statsByCategory } from '@/api/record'

const chartData = ref({})
const chartOpts = { color: ['#FF6B6B','#FFB347','#87CEEB','#98D8C8','#DDA0DD','#F0E68C','#FF69B4','#90EE90','#FFA07A','#20B2AA','#778899','#B0C4DE'] }

const loadChart = async (type, month) => {
  const res = await statsByCategory({ type, month })
  chartData.value = {
    series: res.data.map(item => ({
      name: item.categoryName,
      data: Number(item.totalAmount)
    }))
  }
}
</script>
```

### 样式要点
- 饼图区域：白色卡片，圆角 20rpx，阴影
- 排行列表：每项显示色块 + 分类名 + 金额 + 百分比条
- 预算进度条：线性渐变，超支变红

### 验证标准
- 饼图正确显示各分类占比
- 月份切换数据更新
- 排行列表与饼图数据一致
- 预算设置和显示正常

---

## ✅ 已完成：Module 6 — 多端适配与发布

### 目标
适配各端差异，完成打包发布。

### 已实现的适配功能

1. **平台工具模块** (`utils/platform.js`)
   - `getPlatform()` — 条件编译获取当前平台
   - `isWechatMiniProgram()` / `isH5()` / `isApp()` — 平台判断
   - `getSystemInfo()` — 跨平台系统信息获取
   - `getSafeAreaInfo()` — 安全区域信息（含微信胶囊按钮计算）
   - `getCanvasContext()` — Canvas 2D 适配（微信小程序使用新 API）
   - `drawRoundRect()` / `drawText()` / `canvasDraw()` — Canvas 绘制兼容
   - `rpxToPx()` — rpx 转 px 精确计算
   - `getPlatformStyles()` — 平台特定样式对象
   - `getBaseUrl()` — 各平台网络请求基础 URL

2. **微信小程序 Canvas 2D 适配** (`pages/stats/index.vue`)
   - 使用 `<canvas type="2d">` 新 API
   - 通过 `uni.createSelectorQuery().fields({ node: true })` 获取 Canvas 节点
   - DPR 缩放处理，确保高清显示
   - H5 端使用旧版 `uni.createCanvasContext` API
   - 条件编译自动切换绘制逻辑

3. **条件编译** (`api/request.js`)
   - H5: `BASE_URL = '/api'`（通过 vite proxy 代理）
   - 微信小程序: `BASE_URL = 'https://your-domain.com/api'`（需 HTTPS）
   - APP: `BASE_URL = 'http://10.0.2.2:8080/api'`（模拟器地址）

4. **安全区域适配**（所有页面）
   - 微信小程序: `env(safe-area-inset-bottom)` / `env(safe-area-inset-top)`
   - APP: `constant(safe-area-inset-bottom)`
   - H5: 固定 padding
   - 登录页状态栏占位（微信小程序自定义导航栏）

5. **manifest.json 增强**
   - 微信小程序 appid 配置
   - H5 路由模式（hash）和标题
   - APP 启动图和权限配置

6. **全局样式适配** (`App.vue` / `uni.scss`)
   - 跨平台全局样式重置
   - 安全区域 CSS 变量
   - 图表颜色变量
   - TabBar 高度和间距变量

### 各端构建命令

1. **H5 端（公众号）**
   ```bash
   npx uni build -p h5
   ```
   - 输出目录：`dist/build/h5`
   - 部署到服务器即可
   - 请求通过 vite proxy 代理到后端

2. **微信小程序**
   ```bash
   npx uni build -p mp-weixin
   ```
   - 输出目录：`dist/build/mp-weixin`
   - 使用微信开发者工具打开该目录
   - 需在 `manifest.json` 配置 appid
   - 域名需备案 + HTTPS

3. **Android App**
   ```bash
   npx uni build -p app
   ```
   - 使用 HBuilderX 云打包
   - 配置签名证书

4. **iOS App**
   - 需要 Apple 开发者账号
   - 使用 HBuilderX 云打包

### 适配注意事项
- 状态栏高度：`uni.getSystemInfoSync().statusBarHeight`
- 安全区域：底部 TabBar 适配 iPhone X+
- 网络请求：小程序要求 HTTPS
- 图片路径：小程序不支持 `static/` 以外的本地图片
- Canvas：微信小程序使用 Canvas 2D API，其他平台使用旧 API

---

## 🎨 全局样式变量（uni.scss）

```scss
// 主题色
$primary-color: #FF6B6B;       // 支出色/主色
$income-color: #4ECB73;        // 收入色
$bg-color: #F5F5F5;            // 背景色
$card-bg: #FFFFFF;             // 卡片背景
$text-color: #333333;          // 主文字
$text-secondary: #999999;      // 次要文字
$border-color: #EEEEEE;        // 边框色

// 圆角
$radius-sm: 12rpx;
$radius-md: 20rpx;
$radius-lg: 32rpx;

// 阴影
$shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.06);
```

---

## 📌 开发顺序建议

```
Module 1 (环境) → Module 2 (前端框架) → Module 3 (登录注册) → Module 4 (记账核心) → Module 5 (统计图表) → Module 6 (多端适配)
```

每个模块完成后都应独立测试验证，确保功能正常再进入下一模块。

---

## ⚡ 快速启动命令

```bash
# 1. 初始化数据库
mysql -u root -p < backend/src/main/resources/schema.sql

# 2. 启动后端
cd backend && mvn spring-boot:run

# 3. 创建前端项目（Module 2 执行）
npx degit dcloudio/uni-preset-vue#vite-ts frontend
cd frontend && npm install

# 4. 启动前端 H5 开发模式
npm run dev:h5