# 基于微信小程序的新能源充电站管理平台

本项目按照《开发指导书》完整实现，包含三个子项目：

- `charging-station-server`：SpringBoot 后端服务，提供管理端和小程序端 REST API
- `charging-station-admin`：Vue3 + Element Plus 管理端后台
- `charging-station-miniapp`：微信原生小程序用户端
- `database/charging_station.sql`：MySQL 建库建表与初始化数据脚本

## 技术栈

### 后端
- SpringBoot 3.2.0
- JDK 17
- MyBatis-Plus 3.5.5
- MySQL 8.0
- Knife4j (Swagger) 4.4.0
- JWT 0.12.3
- OkHttp 4.12.0

### 管理端
- Vue 3.4
- Element Plus 2.5
- Pinia 2.1
- Vue Router 4.2
- ECharts 5.4
- Vite 5.0

### 小程序
- 微信原生小程序
- 微信开发者工具

## 功能模块

### 管理端
- 数据统计（ECharts 图表）
- 充电站管理（增删改查）
- 充电桩管理
- 订单管理
- 用户管理
- 故障反馈处理
- 公告管理

### 小程序端
- 用户登录（手机号+验证码）
- 附近充电站列表
- 充电站详情
- 扫码充电
- 充电中状态实时显示
- 订单记录
- 账户充值
- AI 智能客服
- 故障反馈
- 系统公告
- 个人中心

### AI 客服
- 集成 OpenAI API
- 支持多轮对话
- 对话历史记录

## 环境要求

- JDK 17+
- Maven 3.8+
- Node.js 18+
- MySQL 8.0
- 微信开发者工具

## 快速启动

### 1. 数据库初始化

```bash
mysql -u root -p < database/charging_station.sql
```

### 2. 启动后端

```bash
cd charging-station-server
mvn spring-boot:run
```

后端默认地址：`http://localhost:8080/api`
接口文档：`http://localhost:8080/api/doc.html`

### 3. 启动管理端

```bash
cd charging-station-admin
npm install
npm run dev
```

管理端默认地址：`http://localhost:5173`

### 4. 导入小程序

使用微信开发者工具导入 `charging-station-miniapp` 目录。

## 默认账号

- 管理端：
  - 用户名：`admin`
  - 密码：`admin123`

- 小程序：
  - 手机号：`13800000001`
  - 验证码：`123456`

## API 接口

### 用户认证
| 接口 | 方法 | 路径 | 描述 |
|------|------|------|------|
| 管理员登录 | POST | /api/admin/auth/login | 管理员登录 |
| 用户登录 | POST | /api/miniapp/user/login | 小程序用户登录 |

### 充电站
| 接口 | 方法 | 路径 | 描述 |
|------|------|------|------|
| 站点列表 | GET | /api/admin/station/list | 管理端站点列表 |
| 新增站点 | POST | /api/admin/station | 新增充电站 |
| 编辑站点 | PUT | /api/admin/station | 编辑充电站 |
| 删除站点 | DELETE | /api/admin/station/{id} | 删除充电站 |
| 附近站点 | GET | /api/miniapp/station/nearby | 获取附近站点 |
| 站点详情 | GET | /api/miniapp/station/{id} | 站点详情 |

### 订单
| 接口 | 方法 | 路径 | 描述 |
|------|------|------|------|
| 订单列表 | GET | /api/admin/order/list | 管理端订单列表 |
| 订单统计 | GET | /api/admin/order/statistics | 订单统计数据 |
| 开始充电 | POST | /api/miniapp/order/start | 启动充电 |
| 停止充电 | POST | /api/miniapp/order/stop | 停止充电 |
| 充电状态 | GET | /api/miniapp/order/charging-status | 实时状态 |
| 我的订单 | GET | /api/miniapp/order/list | 用户订单列表 |

### AI 客服
| 接口 | 方法 | 路径 | 描述 |
|------|------|------|------|
| AI对话 | POST | /api/miniapp/ai/chat | AI客服对话 |

## 项目结构

```
charging-station/
├── charging-station-server/     # SpringBoot 后端
│   ├── src/main/java/com/charging/
│   │   ├── ChargingApplication.java
│   │   ├── common/               # 通用类
│   │   ├── config/               # 配置类
│   │   ├── controller/           # 控制器
│   │   ├── entity/               # 实体类
│   │   ├── mapper/               # Mapper接口
│   │   ├── service/              # 服务层
│   │   ├── interceptor/          # 拦截器
│   │   └── utils/                # 工具类
│   ├── src/main/resources/
│   │   └── application.yml       # 配置文件
│   └── pom.xml                   # Maven配置
├── charging-station-admin/      # Vue3 管理端
│   ├── src/
│   │   ├── api/                  # API接口
│   │   ├── router/               # 路由
│   │   ├── stores/               # Pinia状态
│   │   └── views/                # 页面
│   ├── package.json
│   └── vite.config.js
├── charging-station-miniapp/    # 微信小程序
│   ├── pages/                    # 页面
│   ├── utils/                    # 工具
│   ├── app.js
│   ├── app.json
│   └── app.wxss
├── database/
│   └── charging_station.sql     # 数据库脚本
└── README.md
```

## 配置说明

### 后端配置
编辑 `charging-station-server/src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/charging_station
    username: root
    password: your_password

jwt:
  secret: your-secret-key

ai:
  api-key: your-openai-api-key
  api-url: https://api.openai.com/v1/chat/completions
```

### 管理端配置
编辑 `charging-station-admin/vite.config.js`：

```javascript
server: {
  proxy: {
    '/api': {
      target: 'http://localhost:8080',
      changeOrigin: true
    }
  }
}
```

### 小程序配置
编辑 `charging-station-miniapp/utils/request.js`：

```javascript
const BASE_URL = 'http://localhost:8080/api'
```

## 常见问题

### Maven 依赖下载慢
配置阿里云镜像，编辑 `~/.m2/settings.xml`：

```xml
<mirrors>
  <mirror>
    <id>aliyunmaven</id>
    <mirrorOf>central</mirrorOf>
    <name>阿里云公共仓库</name>
    <url>https://maven.aliyun.com/repository/public</url>
  </mirror>
</mirrors>
```

### MySQL 连接失败
- 检查 MySQL 服务是否启动
- 检查用户名密码是否正确
- 检查数据库 `charging_station` 是否已创建

### 跨域错误
后端已配置 CORS，如仍有问题请检查：
- 后端是否正常运行
- 管理端代理配置是否正确

### 小程序请求失败
- 确保后端已启动
- 在微信开发者工具中关闭合法域名校验（开发环境）
- 检查 `request.js` 中的 `BASE_URL` 是否正确

## 部署上线

### 后端部署
```bash
cd charging-station-server
mvn clean package -DskipTests
java -jar target/charging-station-server-1.0.0.jar
```

### 管理端部署
```bash
cd charging-station-admin
npm run build
# 将 dist 目录部署到 Nginx
```

### 小程序发布
1. 在微信开发者工具中点击"上传"
2. 登录微信公众平台提交审核
3. 审核通过后发布

## 测试

### 后端接口测试
1. 启动 SpringBoot 应用
2. 访问 `http://localhost:8080/api/doc.html`
3. 在 Knife4j 界面中测试接口

### 单元测试
```bash
cd charging-station-server
mvn test
```

## 许可证

MIT License
