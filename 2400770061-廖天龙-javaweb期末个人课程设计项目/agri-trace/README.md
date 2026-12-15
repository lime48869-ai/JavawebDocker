# 农产品质量安全溯源平台（agri-trace）

> 业务主题：贵州山地特色农产品全链路溯源与校园直配联动体系（黔源溯 × 黔鲜校园）

一个项目同时交付三门课程：

| 课程                  | 技术落点                                                                                    |
| ------------------- | --------------------------------------------------------------------------------------- |
| **MVVM 前端框架开发技术**   | Vue3（选项式 API）+ Vite + Vue Router + Vuex + Axios，组件化、路由守卫、作用域插槽、异步组件/Suspense、keep-alive |
| **Java Web 后端开发技术** | Spring Boot 3 + MyBatis-Plus 3.5.5 + MySQL 8 + Redis + JWT + BCrypt，分层架构、Lambda 条件构造器、多表关联、状态机与事务 |
| **Docker 云容器与管理技术** | 多阶段 Dockerfile、Compose 四容器编排、K8s（Deployment/Service/Ingress/ConfigMap/Secret/PVC/HPA）   |

核心业务：企业为每批农产品生成唯一**溯源码**，按「种植 → 采摘 → 加工 → 质检 → 仓储 → 物流 → 销售」在事务中推进批次状态并登记环节流水；监管员可质检、召回；消费者凭码查看全链路时间线（需购买凭证，详见「溯源码访问控制」）。

---

## 当前状态

- [x] 项目设计文档
- [x] 数据库脚本（`sql/01-schema.sql`、`sql/02-data.sql`）
- [x] 后端业务代码（92 个 Java 源文件，`mvn package` 通过）
- [x] 前端业务代码（16 个页面 + 5 个复用组件，`npm run build` 通过）
- [x] Docker / Compose / K8s 部署清单
- [x] 构建、初始化、部署、冒烟测试脚本
- [x] **Compose 四容器已实测**：Nginx → 后端 → MySQL/Redis 全链路通过（登录、批次、公开溯源、看板、状态机 409、图片上传）
- [x] **v1.3 补齐**：溯源码二维码、批次 CSV 导出、看板近 7 日趋势、农户数据权限收窄、演示数据扩充到 20 批次

---

## 快速开始

### 方式一：Docker Compose 一键启动（推荐）

```bash
cd deploy/docker
cp .env.example .env          # 按需修改密码
cd ../..
bash scripts/deploy-compose.sh
```

启动后：

| 入口            | 地址                                       |
| ------------- | ---------------------------------------- |
| 前端            | <http://localhost>                       |
| 接口文档（Knife4j） | <http://localhost/doc.html>              |
| 后端直连          | <http://localhost:18080/api>             |
| 健康检查          | <http://localhost:18080/actuator/health> |

> 端口冲突说明：宿主机 `3306` 常被本机 MySQL 占用、`8080` 可能被 Docker Desktop 占用，  
> 因此 Compose 默认映射为 `3307`（MySQL）与 `18080`（后端），可在 `deploy/docker/.env` 中修改。  
> 容器内部端口始终是 `mysql:3306` / `app:8080`，服务间通信用服务名，不受宿主机映射影响。

MySQL 首次启动会自动执行 `sql/01-schema.sql` 与 `sql/02-data.sql`（挂载到 `/docker-entrypoint-initdb.d`）。

> 初始化脚本按**文件名顺序**执行，因此命名为 `01-schema.sql` / `02-data.sql`；
> 且只有数据卷为空时才会执行。想重新初始化：

```bash
cd deploy/docker && docker compose down -v && docker compose up -d
```

### 方式二：本地开发

```bash
# 1. 初始化数据库（需本机 MySQL 8）
bash scripts/init-db.sh root 127.0.0.1 3306

# 2. 启动后端（默认连 localhost:3306 / root / root，可用环境变量覆盖）
cd trace-server
mvn spring-boot:run

# 3. 启动前端（Vite 代理 /api → localhost:8080）
cd trace-web
npm install
npm run dev
```

前端开发地址：<http://localhost:5173>

> Redis 未启动也不影响运行：`CacheService` 会自动降级为进程内缓存（仅影响缓存命中，不影响业务正确性）。

---

## 演示账号

密码统一为 **123456**。

| 账号               | 角色         | 说明                  |
| ---------------- | ---------- | ------------------- |
| `admin`          | ADMIN      | 用户、品类、全部数据管理        |
| `ent_qiandao`    | ENTERPRISE | 黔道农业：产品、批次、加工/仓储/物流 |
| `ent_duyun`      | ENTERPRISE | 都匀毛尖茶业              |
| `farmer_xiuwen`  | FARMER     | 修文猕猴桃基地负责人          |
| `farmer_panzhou` | FARMER     | 盘州刺梨基地负责人           |
| `reg_gov`        | REGULATOR  | 省监管中心：质检、召回         |
| `consumer`       | CONSUMER   | 普通消费者               |
| `farmer_duyun`   | FARMER     | 都匀毛尖镇茶农合作社     |
| `ent_zunyi`      | ENTERPRISE | 黔北粮油集团（大米/油）  |
| `farmer_meitan`  | FARMER     | 湄潭稻米合作社           |
| `farmer_majiang` | FARMER     | 麻江蓝莓合作社           |
| `reg_zunyi`      | REGULATOR  | 遵义市监管所             |

**演示溯源码**

| 溯源码                 | 场景           |
| ------------------- | ------------ |
| `GZ202609180001231` | 全链路已完成（销售完成） |
| `GZ202609220004565` | 运输中          |
| `GZ202609250007890` | 质检合格待入库      |
| `GZ202610080000344` | 质检不合格已召回     |
| `GZ202610310002133` | 湄潭贡米（加工中）   |
| `GZ202611010002140` | 都匀毛尖冬茶（已售罄）|

> 演示数据规模：12 用户 / 6 基地 / 15 品类 / 11 产品 / 20 批次 / 94 条环节流水 / 14 份质检 / 9 条物流 / 48 条查询日志。

---

## 界面预览

> 截图位于 `docs/screenshots/`，可直接用于三门课程报告与答辩 PPT。公开溯源页已支持溯源码二维码，批次列表支持导出 CSV。

| 公开溯源（免登录） | 数据看板 |
| --------- | ---- |
| 公开溯源      | 数据看板 |

| 批次详情（状态机 + 时间线） | 质检管理（监管员） |
| --------------- | --------- |
| 批次详情            | 质检管理      |

| 产品管理 | 批次列表 |
| ---- | ---- |
| 产品管理 | 批次列表 |

| 登录页 | 品类树 |
| --- | --- |
| 登录  | 品类  |

---

## 目录结构

```
agri-trace/
├── docs/                          # 设计文档 + 页面截图
├── sql/
│   ├── 01-schema.sql              # 9 张表 + 索引 + 外键
│   └── 02-data.sql                # 演示数据（12 用户 / 20 批次 / 94 条流水）
├── trace-server/                  # Spring Boot 3 后端
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/agritrace/
│       │   ├── common/            # Result、PageResult、状态机、用户上下文
│       │   ├── config/            # 拦截器注册、缓存门面、Jackson、OpenAPI
│       │   ├── controller/        # 9 个 REST 控制器
│       │   ├── dto/ vo/ entity/   # 三层对象分离
│       │   ├── exception/         # 业务异常 + 全局异常处理
│       │   ├── interceptor/       # JWT 认证 + 角色授权
│       │   ├── mapper/            # MyBatis-Plus BaseMapper + 自定义 XML 联表映射
│       │   ├── service/impl/      # 业务编排与事务
│       │   └── utils/             # JWT、溯源码生成
│       └── resources/
│           ├── application.yml
│           └── mapper/*.xml       # 9 个 XML（动态 SQL、多表关联）
├── trace-web/                     # Vue3 前端
│   └── src/
│       ├── api/                   # 按模块封装的接口
│       ├── components/            # Pagination / StageTag / SearchForm / TraceTimeline / ImageUpload
│       ├── layout/                # 侧边栏 + 顶栏布局
│       ├── router/                # 路由表 + 全局守卫
│       ├── store/                 # Vuex 登录态
│       ├── utils/                 # Axios 拦截器、常量
│       └── views/                 # 16 个页面
├── deploy/
│   ├── docker/                    # Dockerfile.server / Dockerfile.web / compose / nginx
│   └── k8s/                       # 7 个清单（namespace → ingress）
└── scripts/                       # build / init-db / deploy-compose / deploy-k8s / smoke-test
```

---

## 技术要点

### 1. 批次状态机（后端核心）

```
DRAFT → PLANTED → HARVESTED → PROCESSED → INSPECTED → STORED → SHIPPED → SOLD
                                        ↑
                            必须存在 result=PASS 的质检报告
任意在途 ──监管员召回 / 质检不合格──▶ RECALLED（终态，冻结流转）
```

- 环节只能**顺序推进**，跳跃/回退直接返回 `409`；
- 推进在 `@Transactional` 中同时写 `trace_record` 与更新 `trace_batch`，任一失败整体回滚；
- 推进到 `SHIPPED` 前必须已登记物流；推进到 `INSPECTED` 前必须有合格报告；
- 质检判定 `FAIL` 时**自动召回**批次。

### 2. 溯源码访问控制

溯源码印在包装上并带涂层，只有购买者刮开后才能获得。为避免码被拍照传播后任意查询，
`/api/trace/query/{code}` 只对以下三类请求返回完整履历：

| 来源 | 凭证 | 说明 |
| --- | --- | --- |
| 接入的销售平台后端 | `X-Trace-Service: <共享密钥>` | 服务间受信通道；用户侧是否可查由销售平台校验订单归属 |
| 购买者查询 | `X-Trace-Ticket: <exp>.<hmac>` | 销售平台为「订单中含该溯源码」的用户签发，5 分钟有效 |
| 溯源平台账号 | `Authorization: Bearer <token>` | 仅 ADMIN / REGULATOR，供监管核查 |

其余请求返回 `needProof=true` 与查询指引（提示用户在**其购买商品的销售平台**查看，或刮开包装涂层获取溯源码），
**不下发任何环节、质检、物流数据**，也不暴露该码是否存在。配置项：`trace.access.enabled / secret / ticket-ttl-seconds`
（环境变量 `TRACE_ACCESS_ENABLED`、`TRACE_ACCESS_SECRET`、`TRACE_ACCESS_TTL`）。

### 3. 溯源码生成

格式：`省份前缀(2) + yyyyMMdd(8) + 当日序列(6) + 校验位(1)`，共 17 位。

校验位 = Σ(字符值 × 位置权重) mod 10（0-9 取值 0-9，A-Z 取值 10-35）。  
生成时按当日序列递增，冲突时捕获唯一键异常并重试，保证并发下唯一。

### 4. 安全设计

- BCrypt 加盐哈希，数据库不存明文；
- JWT 无状态认证，拦截器解析后写入 `ThreadLocal`，请求结束清理；
- `@RequireRole` 注解 + 拦截器做角色授权；Service 层再做**数据权限**（企业限本企业批次、农户限本基地）；
- 退出登录把 Token 写入黑名单（Redis，TTL = 剩余有效期）；
- MyBatis-Plus 参数化构造器与自定义 XML 全部使用 `#{}` 预编译，防注入；
- 全局异常处理器区分 400/401/403/404/409/500，不向前端泄露堆栈。

### 5. 前端 MVVM 落点

| 知识点                                   | 实现位置                                                  |
| ------------------------------------- | ----------------------------------------------------- |
| 选项式 API / 生命周期                        | 全部页面（`created` 加载数据）                                  |
| 组件复用 + props/emits                    | `Pagination`、`StageTag`、`SearchForm`、`ImageUpload`    |
| 作用域插槽                                 | `TraceTimeline` 暴露每条环节记录给父组件                          |
| v-model（含带参）                          | 表单、`v-model:page` / `v-model:page-size`               |
| Vuex（State/Getters/Mutations/Actions） | `store/index.js` 登录态                                  |
| 路由守卫                                  | `router/index.js` 白名单 + 登录校验 + 角色校验                   |
| 动态组件 / keep-alive / transition        | `MainLayout` 缓存列表页 + 过渡动画                             |
| 异步组件 / Suspense                       | `BatchDetail` 中 `defineAsyncComponent(TraceTimeline)` |
| Axios 拦截器                             | `utils/request.js` 注入 JWT、解包 Result、401 跳登录           |
| 跨域                                    | 开发 Vite proxy，生产 Nginx 同源反代                           |

### 6. 容器化

- **多阶段构建**：后端 `maven` → `jre-alpine`（非 root 用户）；前端 `node` 构建 → `nginx` 托管；
- **Compose**：自定义 bridge 网络 `agri-net`，服务名互访，`depends_on + healthcheck` 保证启动顺序，三个命名数据卷持久化；
- **K8s**：ConfigMap/Secret 配置外置，PVC 持久化 MySQL 与上传目录，app 双副本 + 滚动更新 + 探针，Ingress 统一入口，HPA 按 CPU 扩缩容。

---

## 接口概览

基础路径 `/api`，认证头 `Authorization: Bearer <token>`，统一返回 `{ code, message, data }`。

| 方法                  | 路径                           | 说明            | 权限               |
| ------------------- | ---------------------------- | ------------- | ---------------- |
| POST                | `/auth/register`             | 注册            | 公开               |
| POST                | `/auth/login`                | 登录            | 公开               |
| GET                 | `/auth/me`                   | 当前用户          | 登录               |
| POST                | `/auth/logout`               | 退出（Token 黑名单） | 登录               |
| GET                 | `/users`                     | 用户分页          | ADMIN            |
| PUT                 | `/users/{id}/status`         | 启用/禁用         | ADMIN            |
| PUT                 | `/users/{id}/reset-password` | 重置密码          | ADMIN            |
| GET/POST/PUT/DELETE | `/bases`                     | 基地 CRUD       | FARMER/ADMIN     |
| GET                 | `/categories/tree`           | 品类树           | 登录               |
| POST/PUT/DELETE     | `/categories`                | 品类维护          | ADMIN            |
| GET                 | `/products`                  | 产品分页（动态条件）    | 登录               |
| POST/PUT/DELETE     | `/products`                  | 产品维护          | ENTERPRISE/ADMIN |
| GET                 | `/batches`                   | 批次分页          | 登录               |
| POST                | `/batches`                   | 创建批次 + 生成溯源码  | ENTERPRISE/ADMIN |
| POST                | `/batches/{id}/advance`      | 推进环节（事务）      | 多角色              |
| POST                | `/batches/{id}/inspections`  | 提交质检          | REGULATOR        |
| POST                | `/batches/{id}/logistics`    | 登记物流          | ENTERPRISE/ADMIN |
| POST                | `/batches/{id}/recall`       | 召回            | REGULATOR        |
| GET                 | `/trace/query/{code}`        | 公开溯源          | 公开               |
| GET                 | `/trace/qrcode/{code}`       | 溯源码二维码 PNG  | 公开               |
| GET                 | `/batches/export`            | 导出批次 CSV      | 登录               |
| GET                 | `/dashboard/overview`        | 看板统计 + 7 日趋势 | 登录             |

在线调试：启动后访问 `/doc.html`（Knife4j）。

---

## 验证与测试

```bash
# 接口冒烟：登录 → 批次 → 公开溯源 → 看板 → 状态机非法推进校验
bash scripts/smoke-test.sh http://localhost:18080
# 也可直接打 Nginx：bash scripts/smoke-test.sh http://localhost
```

**已实测（本机 Docker Desktop 29.9.2 / Compose v5.6.1）**

| 验证项 | 结果 |
|---|---|
| `mvn package` / `npm run build` | 通过（92 个类 / 16 个页面） |
| 四容器状态 | `agri-mysql`、`agri-redis`、`agri-app`、`agri-nginx` 均 healthy |
| MySQL 初始化 | 自动执行 `01-schema.sql` → `02-data.sql`，9 表 + 12 用户 + 20 批次 |
| Nginx 托管前端 | `/` 200，深链接 `/batches/1` 200（history 回退生效） |
| Nginx 反代 API | 登录、批次分页、公开溯源、看板、状态机 409 全部正常 |
| 图片上传链路 | 上传 200 → `/uploads/...` 经 Nginx 访问 200 |
| 浏览器控制台 | 无 error（Playwright + Edge 无头实测） |

> Kubernetes 清单未实跑：需在 Docker Desktop 中启用 Kubernetes（Settings → Kubernetes → Enable），
> 之后执行 `bash scripts/deploy-k8s.sh` 即可。

---

## 常见问题

**1. 后端启动报 `Communications link failure`**  
MySQL 未启动或账号密码不对。检查 `MYSQL_HOST/MYSQL_USER/MYSQL_PASSWORD` 环境变量。

**2. 前端 401 循环跳登录**  
Token 过期或后端重启后密钥变化，清除浏览器 localStorage 后重新登录。

**3. Compose 启动后 app 一直 unhealthy**  
MySQL 初始化脚本首次执行较慢（约 30-60 秒），等待 `docker compose ps` 中 mysql 变为 healthy。

**4. K8s 中 mysql 无表**  
`agri-sql` ConfigMap 未创建。执行 `scripts/deploy-k8s.sh` 会自动用 `sql/` 目录生成。

**5. 接口报 `Table 'agri_trace.trace_batch' doesn't exist`**  
数据库卷已存在但初始化脚本没执行成功。执行 `cd deploy/docker && docker compose down -v && docker compose up -d` 重建数据卷。

**6. 端口被占用（3306 / 8080 / 80）**  
改 `deploy/docker/.env` 里的 `MYSQL_PORT` / `APP_PORT` / `WEB_PORT` 后重新 `docker compose up -d`。

---

## 后续可扩展

- 溯源码二维码生成与扫码入口（ZXing）
- 区块链存证 / 电子签名
- 消息队列异步写入查询日志
- 前端单元测试（Vitest）与后端接口测试（MockMvc）
