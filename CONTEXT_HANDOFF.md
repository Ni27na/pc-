# 项目上下文交接文档

## 项目：生活记账本（BookKeeper）

### 技术栈
- 后端：Spring Boot 3 + MyBatis-Plus + MySQL 8 + JWT
- 前端：UniApp (Vue 3 + Vite) + Pinia + ucharts
- 跨平台目标：Android + iOS + 微信小程序 + H5(公众号)

### 当前进度

#### ✅ 已完成：后端全部代码（Module 0）
后端位于 `backend/` 目录，共25个Java文件 + 配置文件，完整可运行。

**项目结构：**
```
backend/src/main/java/com/bookkeeper/
├── BookKeeperApplication.java          # Spring Boot 启动类
├── entity/                             # JPA实体（4个）
│   ├── User.java                       # 用户（id,username,password,nickname,avatar,createTime,updateTime,deleted）
│   ├── Category.java                   # 分类（id,name,icon,type[1支出2收入],userId,sortOrder）
│   ├── Record.java                     # 记账记录（id,userId,categoryId,amount,type,recordDate,remark）
│   └── Budget.java                     # 预算（id,userId,month,amount）
├── dto/                                # 请求DTO（3个）
│   ├── LoginDTO.java                   # {username, password}
│   ├── RegisterDTO.java                # {username, password, nickname}
│   └── RecordDTO.java                  # {categoryId, amount, type, recordDate, remark}
├── common/Result.java                  # 统一响应 {code, message, data}
├── mapper/                             # MyBatis-Plus Mapper（4个）
│   ├── UserMapper.java
│   ├── CategoryMapper.java
│   ├── RecordMapper.java               # 含2个自定义SQL：sumByCategory, sumByDay
│   └── BudgetMapper.java
├── service/                            # 业务层（4个）
│   ├── UserService.java                # register, login, getUserInfo, updateUserInfo
│   ├── RecordService.java              # addRecord, updateRecord, deleteRecord, getRecordList, getOverview, statsByCategory, statsByDay
│   ├── CategoryService.java            # getDefaultCategories, getUserCategories, addCategory, deleteCategory
│   └── BudgetService.java              # setBudget, getBudget
├── controller/                         # 控制器（4个，共17个API）
│   ├── UserController.java             # /api/user/*
│   ├── RecordController.java           # /api/record/*
│   ├── CategoryController.java         # /api/category/*
│   └── BudgetController.java           # /api/budget/*
├── config/
│   ├── CorsConfig.java                 # 跨域允许所有来源
│   ├── JwtInterceptor.java             # JWT验证拦截器
│   ├── WebMvcConfig.java               # 拦截器注册（放行login/register/category/default）
│   └── MybatisPlusConfig.java          # 分页插件
└── utils/JwtUtil.java                  # JWT生成/解析/验证

backend/src/main/resources/
├── application.yml                     # 端口8080, MySQL bookkeeper库, JWT密钥配置
└── schema.sql                          # 建表SQL + 20条默认分类数据（13支出+7收入）
```

**API清单（17个）：**
| 方法 | 路径 | 需登录 |
|------|------|--------|
| POST | /api/user/register | ❌ |
| POST | /api/user/login | ❌ |
| GET | /api/user/info | ✅ |
| PUT | /api/user/info | ✅ |
| GET | /api/category/default | ❌ |
| GET | /api/category/list?type= | ✅ |
| POST | /api/category/add | ✅ |
| DELETE | /api/category/{id} | ✅ |
| POST | /api/record/add | ✅ |
| PUT | /api/record/{id} | ✅ |
| DELETE | /api/record/{id} | ✅ |
| GET | /api/record/list?type=&month=&page=&size= | ✅ |
| GET | /api/record/overview | ✅ |
| GET | /api/record/stats/category?type=&month= | ✅ |
| GET | /api/record/stats/day?type=&month= | ✅ |
| POST | /api/budget/set | ✅ |
| GET | /api/budget?month= | ✅ |

**JWT机制：** 登录返回token → 前端存localStorage → 请求头 Authorization: Bearer {token} → JwtInterceptor验证 → userId存request属性

#### ❌ 未完成：前端 + 环境部署（Module 1-6）

### 待完成模块

**Module 1：环境搭建**
- 安装 JDK 17+, MySQL 8.0, Node.js 16+
- 执行 schema.sql 初始化数据库
- 修改 application.yml 中的数据库密码
- `cd backend && mvn spring-boot:run` 启动后端验证

**Module 2：UniApp 前端项目搭建**
- `npx degit dcloudio/uni-preset-vue#vite-ts frontend`
- 安装 pinia, uview-plus, @qiun/ucharts
- 创建目录结构：pages/, api/, store/, components/, utils/
- 配置 pages.json（4个TabBar页 + 登录页）
- 封装 api/request.js（BASE_URL=http://localhost:8080, 自动带Token, 401跳登录）
- 封装 api/user.js, record.js, category.js, budget.js
- 创建 store/user.js（Pinia, token/userInfo持久化到uni.storage）

**Module 3：用户模块**
- pages/login/index.vue：登录注册页（渐变背景, 圆角卡片, 登录/注册切换）
- pages/mine/index.vue：我的页（头像+昵称, 功能列表, 退出登录）
- App.vue onLaunch 检查Token未登录跳登录页

**Module 4：记账模块（核心）**
- pages/index/index.vue：首页概览（今日/本月收支卡片, 最近5条记录, 快速记账入口）
- pages/record/index.vue：记账页（支出/收入Tab, 金额输入, 分类宫格选择, 日期, 备注, 保存）
- pages/record-detail/index.vue：记录详情/编辑/删除
- components/RecordItem.vue：记录列表项组件
- components/CategoryPicker.vue：分类选择器组件
- 主题色：#FF6B6B(支出), #4ECB73(收入)

**Module 5：统计模块**
- pages/stats/index.vue：统计页（月份切换, 支出/收入Tab, 饼图, 分类排行, 预算进度条）
- 使用 @qiun/ucharts 绘制饼图
- 预算设置弹窗

**Module 6：多端适配**
- H5: npm run build:h5
- 微信小程序: npm run build:mp-weixin（需appid+HTTPS备案域名）
- Android/iOS: HBuilderX云打包

### 关键设计决策
- 数据库4张表：user, category, record, budget
- 分类分系统默认（userId=NULL）和用户自定义
- 记录type字段：1=支出, 2=收入
- 逻辑删除：deleted字段（MyBatis-Plus @TableLogic）
- 统计SQL在RecordMapper中用@Select注解实现
- 分页使用MyBatis-Plus Page插件

### 详细开发指南
参见 `MODULE_GUIDE.md`，包含每个模块的完整步骤、核心代码示例、样式规范、验证标准。