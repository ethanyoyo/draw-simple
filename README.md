# Draw Simple - 重构版本

基于 Vue + Element UI 和 Spring Boot 的简化版 draw.io 在线绘图工具。

## 技术栈

### 前端
- Vue 2.7
- Element UI 2.15
- Vue Router
- Vuex
- Axios

### 后端
- Spring Boot 2.7
- Spring Data JPA
- H2 Database
- JWT Authentication

## 项目结构

```
draw-simple/
├── vue-frontend/          # Vue 前端项目
│   ├── src/
│   │   ├── api/          # API 接口封装
│   │   ├── components/   # 公共组件
│   │   ├── router/       # 路由配置
│   │   ├── store/        # Vuex 状态管理
│   │   ├── utils/        # 工具函数
│   │   └── views/        # 页面组件
│   ├── package.json
│   └── vue.config.js
│
├── springboot-backend/    # Spring Boot 后端项目
│   ├── src/main/java/com/drawio/
│   │   ├── config/       # 配置类
│   │   ├── controller/   # REST 控制器
│   │   ├── dto/          # 数据传输对象
│   │   ├── entity/       # JPA 实体
│   │   ├── repository/   # 数据访问层
│   │   └── service/      # 业务逻辑层
│   └── pom.xml
│
└── README.md
```

## 快速开始

### 后端启动

```bash
cd springboot-backend
mvn spring-boot:run
```

后端服务运行在 `http://localhost:8081`

### 前端启动

```bash
cd vue-frontend
npm install
npm run dev
```

前端服务运行在 `http://localhost:8080`

## API 接口

| 方法 | 路径 | 描述 |
|------|------|------|
| GET | `/api/diagrams` | 获取所有图表 |
| GET | `/api/diagrams/{id}` | 获取指定图表 |
| POST | `/api/diagrams` | 创建图表 |
| PUT | `/api/diagrams/{id}` | 更新图表 |
| DELETE | `/api/diagrams/{id}` | 删除图表 |
| GET | `/api/diagrams/search?keyword=` | 搜索图表 |

## 功能特性

- ✅ 拖拽形状到画布
- ✅ 样式配置（颜色、线宽、字体）
- ✅ 属性查看和编辑
- ✅ 图层管理
- ✅ 保存/加载图表
- ✅ 导出功能（PNG/JPEG/SVG/PDF）
- ✅ 缩放控制
- ✅ 中文界面

## 开发分支

- `dev` - 开发分支
- `master` - 主分支

## License

MIT
