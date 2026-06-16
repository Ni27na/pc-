# 生活记账本 - 项目启动指南

## 环境要求

| 工具 | 版本要求 | 下载地址 |
|------|---------|---------|
| JDK | 17+ | https://adoptium.net/ |
| Maven | 3.8+ | https://maven.apache.org/download.cgi |
| MySQL | 8.0+ | https://dev.mysql.com/downloads/mysql/ |
| Node.js | 18+ | https://nodejs.org/ |
| 微信开发者工具 | 最新稳定版 | https://developers.weixin.qq.com/miniprogram/dev/devtools/download.html |

---

## 🚀 一键启动（推荐）

双击项目根目录下的 **`start.bat`**，脚本会自动完成：

1. ✅ 检查环境依赖（Java、Maven、Node.js、MySQL）
2. ✅ 备份现有数据库数据到 `backup/` 目录
3. ✅ 初始化数据库（创建表、插入默认分类，**不会删除已有数据**）
4. ✅ 启动后端服务（新窗口运行 Spring Boot）
5. ✅ 构建前端（微信小程序）

### 自定义参数

如果你的 MySQL 密码不是 `1234`，在命令行中运行：

```bash
start.bat -MysqlPassword "你的密码"
```

其他参数：
```bash
start.bat -MysqlUser root -MysqlPassword 1234 -MysqlHost localhost -MysqlPort 3306
start.bat -SkipBackup    # 跳过备份
start.bat -SkipFrontend  # 跳过前端构建
```

---

## 💾 数据备份

双击 **`backup.bat`** 可随时手动备份数据，备份文件保存在 `backup/` 目录下：

- `bookkeeper_full_时间戳.sql` — SQL 完整备份（可用 mysql 命令恢复）
- `bookkeeper_data_时间戳.txt` — 可读的 TXT 文本备份

> 每次启动时也会自动备份，保留最近 10 份备份文件

### 从备份恢复数据

```bash
# 从 SQL 备份恢复
mysql -u root -p bookkeeper < backup/bookkeeper_full_20260617_013000.sql
```

---

## 📖 手动启动步骤

如果一键脚本无法运行，可按以下步骤手动操作：

### 一、数据库准备

#### 1. 启动 MySQL 服务

#### 2. 初始化数据库

```bash
mysql -u root -p < scripts/init-safe.sql
```

> 此脚本使用 `CREATE TABLE IF NOT EXISTS` 和 `INSERT IGNORE`，**不会删除已有数据**

#### 3. 确认数据库连接信息

配置文件：`backend/src/main/resources/application.yml`

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/bookkeeper?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai&createDatabaseIfNotExist=true
    username: root
    password: 1234    # ← 改成你的 MySQL 密码
```

### 二、启动后端

```bash
cd backend
mvn spring-boot:run
```

验证：浏览器访问 http://localhost:8081/api/category/list?type=1 返回 JSON 即成功

### 三、构建前端

```bash
cd frontend
npm install
npm run build:mp-weixin
```

### 四、微信开发者工具运行

1. 导入项目目录：`C:\Users\m1370\Desktop\ttl`
2. 点击 **详情 → 本地设置** → 勾选 ✅ **「不校验合法域名」**
3. 点击 **编译** 运行

---

## 📁 项目结构

```
ttl/
├── start.bat              ← 一键启动（双击运行）
├── backup.bat             ← 数据备份（双击运行）
├── project.config.json    ← 微信小程序项目配置
├── backend/               ← Spring Boot 后端
│   └── src/main/
│       ├── java/com/bookkeeper/
│       │   ├── controller/   控制器
│       │   ├── service/      服务层
│       │   ├── mapper/       数据访问层
│       │   ├── entity/       实体类
│       │   ├── config/       配置类
│       │   └── dto/          数据传输对象
│       └── resources/
│           ├── application.yml   配置文件
│           └── schema.sql        建表脚本
├── frontend/              ← UniApp 前端
│   └── src/
│       ├── api/           接口请求
│       ├── pages/         页面
│       ├── components/    组件
│       ├── store/         状态管理
│       └── utils/         工具函数
├── scripts/               ← 脚本目录
│   ├── start.ps1          启动脚本（PowerShell）
│   ├── backup.ps1         备份脚本（PowerShell）
│   └── init-safe.sql      安全初始化SQL
└── backup/                ← 备份文件存放目录（自动创建）
```

---

## ❓ 常见问题

### Q: 双击 start.bat 闪退
**A:** 右键 start.bat → 「以管理员身份运行」，或在 cmd 中手动运行查看错误信息

### Q: 后端启动报错 `Communications link failure`
**A:** MySQL 服务未启动或密码不对。检查 MySQL 服务状态，确认密码与 `application.yml` 中一致

### Q: 微信开发者工具报 `ERR_CONNECTION_REFUSED`
**A:** 后端未启动。先运行 `start.bat` 或手动 `cd backend && mvn spring-boot:run`

### Q: 微信开发者工具报 `Error: timeout`
**A:** 确保后端已启动且运行在 8081 端口，然后在微信开发者工具中点击「编译」刷新

### Q: 如何修改后端端口？
**A:** 修改 `application.yml` 中的 `server.port`，同时修改 `frontend/src/api/request.js` 中的 `BASE_URL`

### Q: 数据库密码不是 1234 怎么办？
**A:** 运行 `start.bat -MysqlPassword "你的密码"`，脚本会自动更新配置文件