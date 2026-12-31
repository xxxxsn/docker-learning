# 常用容器脚本库（25 个企业级中间件，模块化可扩展）

这里按**“一个中间件一个独立目录”**的方式组织本地开发常用容器脚本。平时开发哪个项目需要哪些中间件，就进对应目录执行一条 `docker compose up -d`，不需要一次把所有中间件全开起来占内存。

> 所有 25 套服务的默认宿主机端口经过统一规划，**互不冲突**，可按需任意组合同时启动。

## 1. 首次使用准备（仅需一次）

所有容器默认加入同一个外部共享网络 **`dev-net`**，这样不同目录启动的容器（例如 `dev-xxl-job` 连 `dev-mysql`、`dev-gitea` 给 `dev-jenkins` 发 Webhook、`dev-open-webui` 连 `dev-ollama`）都可以**直接用容器名互通**。

```powershell
# 创建共享自定义网络 dev-net（执行一次即可）
docker network create dev-net
```

> **提示**：如果你只想临时单独跑某个服务而不建 `dev-net`，打开该服务 `docker-compose.yml`，将末尾 `networks:` 下的 `external: true` 注释掉即可。

## 2. 已内置服务总览（按 6 大场景分类）

### 一、基础数据库与缓存

| 目录 | 容器名 | 默认镜像 | 默认宿主机端口 | 默认账号 / 密码 | 使用场景与说明 |
|---|---|---|---|---|---|
| [mysql](mysql/docker-compose.yml) | `dev-mysql` | `mysql:8.0` | `3306` | `root` / `root123456` | 关系型数据库（附 UTF8MB4 与东八区 `my.cnf`） |
| [postgresql](postgresql/docker-compose.yml) | `dev-postgres` | `postgres:16-alpine` | `5432` | `postgres` / `postgres123456` | 关系型数据库；改 `.env` 可一键切 `pgvector/pgvector:pg16` |
| [redis](redis/docker-compose.yml) | `dev-redis` | `redis:7-alpine` | `6379` | 密码 `123456` | 缓存、分布式锁、会话（附 AOF 持久化 `redis.conf`） |
| [mongodb](mongodb/docker-compose.yml) | `dev-mongodb` | `mongo:7` | `27017` | `admin` / `admin123456` | 文档型数据库（JSON / 动态结构数据） |

### 二、网关、对象存储与全文搜索

| 目录 | 容器名 | 默认镜像 | 默认宿主机端口 | 默认账号 / 密码 | 使用场景与说明 |
|---|---|---|---|---|---|
| [nginx](nginx/docker-compose.yml) | `dev-nginx` | `nginx:1.27-alpine` | `8080` | 无 | 静态资源托管、反向代理（附 `default.conf` 与首页） |
| [minio](minio/docker-compose.yml) | `dev-minio` | `cgr.dev/chainguard/minio:latest` | `9000`(API) / `9001`(UI) | `minioadmin` / `minioadmin123` | S3 兼容对象存储（Chainguard distroless 替代原 `minio/minio`） |
| [elasticsearch](elasticsearch/docker-compose.yml) | `dev-elasticsearch` / `dev-kibana` | `elasticsearch:8.17.0` / `kibana:8.17.0` | `9200` / `5601`(UI) | 无（本地关认证） | 全文检索与日志分析（堆内存限 512MB，Kibana 中文） |

### 三、消息队列与微服务治理

| 目录 | 容器名 | 默认镜像 | 默认宿主机端口 | 默认账号 / 密码 | 使用场景与说明 |
|---|---|---|---|---|---|
| [rabbitmq](rabbitmq/docker-compose.yml) | `dev-rabbitmq` | `rabbitmq:3.13-management-alpine` | `5672` / `15672`(UI) | `admin` / `admin123456` | 通用消息队列、异步解耦（带 Web 管理后台） |
| [kafka](kafka/docker-compose.yml) | `dev-kafka` | `apache/kafka:3.9.0` | `9092` | 无 | 高吞吐消息队列（KRaft 单机免 ZK；容器内用 `29092`） |
| [rocketmq](rocketmq/docker-compose.yml) | `dev-rmqnamesrv` / `dev-rmqbroker` / `dev-rmqdashboard` | `apache/rocketmq:5.3.1` | `9876` / `10909` / `10911` / `8085`(UI) | 无 | 事务/延迟/顺序消息（附 `conf/broker.conf`，容器内注意改 `brokerIP1`） |
| [nacos](nacos/docker-compose.yml) | `dev-nacos` | `nacos/nacos-server:v2.4.3` | `8848` / `9848` | 单机默认免登（可配鉴权） | Spring Cloud Alibaba 注册中心与配置中心 |
| [sentinel](sentinel/docker-compose.yml) | `dev-sentinel` | `bladex/sentinel-dashboard:1.8.8` | `8858` | `sentinel` / `sentinel` | 微服务限流、熔断、降级控制台 |
| [seata](seata/docker-compose.yml) | `dev-seata` | `apache/seata-server:2.2.0` | `8091`(TC) / `7091`(UI) | `seata` / `seata` | 分布式事务协调器（默认 `file` 模式开箱即用，可切 `db`） |
| [xxl-job](xxl-job/docker-compose.yml) | `dev-xxl-job` | `xuxueli/xxl-job-admin:2.4.2` | `8082` | `admin` / `123456` | 分布式定时任务调度中心（**需先在 `dev-mysql` 导表**） |

### 四、可观测性监控与链路追踪

| 目录 | 容器名 | 默认镜像 | 默认宿主机端口 | 默认账号 / 密码 | 使用场景与说明 |
|---|---|---|---|---|---|
| [prometheus-grafana](prometheus-grafana/docker-compose.yml) | `dev-prometheus` / `dev-grafana` | `prom/prometheus:v2.55.1` / `grafana:11.3.0` | `9090` / `3000`(UI) | `admin` / `admin123456` | 指标采集与监控大盘（已自动预置 Prometheus 数据源） |
| [skywalking](skywalking/docker-compose.yml) | `dev-skywalking-oap` / `dev-skywalking-ui` | `apache/skywalking-*:10.1.0` | `11800`(gRPC) / `12800` / `8086`(UI) | 无 | 全链路追踪、服务拓扑、慢接口/SQL 定位（默认 H2 存储，可切 ES） |

### 五、AI 大模型与向量数据库

| 目录 | 容器名 | 默认镜像 | 默认宿主机端口 | 默认账号 / 密码 | 使用场景与说明 |
|---|---|---|---|---|---|
| [ollama](ollama/docker-compose.yml) | `dev-ollama` | `ollama/ollama:latest` | `11434` | 无 | 本地大模型推理服务（适配 Spring AI，含可选 GPU 注释） |
| [open-webui](open-webui/docker-compose.yml) | `dev-open-webui` | `ghcr.io/open-webui/open-webui:main` | `3002` | 首次访问自行注册管理员 | 本地大模型类 ChatGPT 网页界面（默认直连 `dev-ollama:11434`） |
| [qdrant](qdrant/docker-compose.yml) | `dev-qdrant` | `qdrant/qdrant:v1.12.5` | `6333`(HTTP) / `6334`(gRPC) | 无 | 轻量向量数据库（自带 Dashboard，Spring AI 默认用 `6334`） |
| [milvus](milvus/docker-compose.yml) | `dev-milvus` / `dev-milvus-attu` 等 | `milvusdb/milvus:v2.4.15` / `zilliz/attu:v2.4.9` | `19530`(gRPC) / `9091` / `8087`(UI) | 无 | 生产级 RAG 向量库（内置专用 etcd/MinIO 不占宿主机端口） |

### 六、CI/CD 研发效能与本地辅助工具

| 目录 | 容器名 | 默认镜像 | 默认宿主机端口 | 默认账号 / 密码 | 使用场景与说明 |
|---|---|---|---|---|---|
| [jenkins](jenkins/docker-compose.yml) | `dev-jenkins` | `jenkins/jenkins:lts-jdk17` | `8088`(UI) / `50000` | 启动后读取容器内初始密码 | CI/CD 自动化构建、打镜像与部署（附可选 `docker.sock` 注释） |
| [gitea](gitea/docker-compose.yml) | `dev-gitea` | `gitea/gitea:1.22.6` | `3001`(HTTP) / `2222`(SSH) | 首次访问向导创建 | 轻量自建 Git（内置 SQLite，已放行向 `dev-jenkins` 发 Webhook） |
| [sonarqube](sonarqube/docker-compose.yml) | `dev-sonarqube` | `sonarqube:10.7-community` | `9002` | `admin` / `admin` | 代码静态质量与安全扫描（附 Maven 扫描命令与 WSL2 提示） |
| [nexus](nexus/docker-compose.yml) | `dev-nexus` | `sonatype/nexus3:3.75.1` | `8089`(UI/Maven) / `8090`(Docker) | 启动后读取 `admin.password` | 私有 Maven / Docker 制品库 |
| [mailpit](mailpit/docker-compose.yml) | `dev-mailpit` | `axllent/mailpit:v1.21` | `1025`(SMTP) / `8025`(UI) | 无 | 本地模拟邮件服务器（截获注册验证码/告警邮件，不会真发出去） |

## 3. 通用启停命令

进入任意服务目录（例如 `containers\mysql`）：

```powershell
# 启动服务（首次运行不创建 .env 也能直接启动，会使用 ${VAR:-默认值}）
docker compose up -d

# 如需自定义端口、密码或镜像标签：先复制 .env.example 为 .env 并修改，再执行 up -d
Copy-Item .env.example .env
docker compose up -d

# 查看状态与健康检查结果
docker compose ps

# 实时查看日志
docker compose logs -f --tail 100

# 停止并移除容器（默认保留命名卷数据，下次启动数据仍在）
docker compose down

# 校验 docker-compose.yml 语法是否正确
docker compose config --quiet
```

## 4. 常见企业联动组合速查（基于 `dev-net`）

不需要同时启动 25 个服务，按当前学习/开发场景只开对应组合即可：

### 组合 A：Spring AI 本地 RAG 开发套
- **启动目录**：`ollama` → `open-webui` → `qdrant`（或 `milvus` / `postgresql` 切 `pgvector`）
- **联动地址**：
  - Open WebUI 已自动连接 `http://dev-ollama:11434`，浏览器访问 `http://localhost:3002` 即可聊天。
  - 宿主机 Spring AI 应用连接：Ollama `http://localhost:11434`、Qdrant `localhost:6334`、Milvus `localhost:19530`。
  - 拉取本地模型：`docker exec -it dev-ollama ollama pull qwen2.5:7b`

### 组合 B：Spring Cloud Alibaba 微服务治理套
- **启动目录**：`mysql` → `redis` → `nacos` → `sentinel` → `seata` → `rocketmq`（需要定时任务再起 `xxl-job`）
- **注意事项**：
  - `xxl-job` 启动前必须先在 `dev-mysql` 导入官方 `tables_xxl_job.sql`。
  - `rocketmq` 若业务服务也在容器内运行，将 `rocketmq/conf/broker.conf` 的 `brokerIP1` 从 `127.0.0.1` 改为 `dev-rmqbroker`。
  - `seata` 默认 `file` 模式单机练习零依赖；连库持久化时切换 `db` 模式并导入 Seata SQL。

### 组合 C：CI/CD 自动化流水线套
- **启动目录**：`gitea` → `jenkins`（可选加 `sonarqube` 做代码扫描、`nexus` 做 Maven/Docker 私服）
- **联动地址（容器间互访）**：
  - Gitea 仓库（供 Jenkins 拉代码）：`http://dev-gitea:3000/<用户>/<仓库>.git`
  - Gitea Webhook 触发 Jenkins：`http://dev-jenkins:8080/...`（`gitea` 已配置 `ALLOWED_HOST_LIST` 放行）
  - Jenkins 构建时调用 Nexus 私服：`http://dev-nexus:8081/repository/maven-public/`
  - Jenkins 触发 SonarQube 扫描：`http://dev-sonarqube:9000`（宿主机 Maven 扫描用 `http://localhost:9002`）

### 组合 D：可观测性与排障套
- **启动目录**：`prometheus-grafana` + `skywalking`（想持久化链路数据可先起 `elasticsearch`）
- **联动要点**：
  - Grafana 访问 `http://localhost:3000`（已自动注册 `http://dev-prometheus:9090` 数据源）。
  - 在 `prometheus-grafana/conf/prometheus.yml` 取消注释 `spring-boot-app` 任务即可抓取宿主机 `host.docker.internal:8080/actuator/prometheus`。
  - Spring Boot JVM 挂载 SkyWalking Agent 时，上报地址填 `127.0.0.1:11800`，去 `http://localhost:8086` 看调用链。

## 5. 后期扩展规范：3 步新增常用容器

以后需要新增 **ClickHouse、Keycloak、Loki + Promtail、Zipkin、ZooKeeper、Harbor** 等组件时，遵循以下统一约定即可无缝扩充：

### 步骤 1：复制模板目录
```powershell
# 以新增 clickhouse 为例，目录名统一使用全小写
Copy-Item -Recurse E:\Project\docker-learning\containers\_template E:\Project\docker-learning\containers\clickhouse
```

### 步骤 2：修改配置（遵守 4 条约定）
编辑新目录中的 `docker-compose.yml` 与 `.env.example`：
1. **语法约定**：使用 Compose V2 写法，不写已废弃的顶层 `version:` 字段。
2. **变量约定**：所有可调项（端口、密码、镜像版本、数据库名）都写成 `${VAR:-默认值}`，保证**开箱即用**且 `.env` 可随时覆盖。
3. **命名与网络约定**：容器名统一以 `dev-<服务名>` 命名，卷名以 `<服务名>_data` 命名，默认加入外部共享网络 `dev-net`，并确保默认宿主机端口不与现有 25 个服务冲突。
4. **注释与文件约定**：顶部注明服务用途、默认端口、默认账号密码、常用命令与接入示例；若通过 Bind Mount 挂载单个配置文件，务必先在目录内创建该文件，防止 Windows 下 Docker 自动建出同名文件夹。

### 步骤 3：校验并登记索引
```powershell
# 校验 YAML 与 Compose 语法（无需拉镜像或启动容器）
cd E:\Project\docker-learning\containers\clickhouse
docker compose config --quiet
```
验证通过后，在本文档第 2 节的分类表格中追加一行（顺便同步更新 [../DOCKER_LEARNING_GUIDE.md](../DOCKER_LEARNING_GUIDE.md) 第 6.1 节与 [../README.md](../README.md) 目录树）。
