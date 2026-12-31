<div align="center">

# 🐳 Docker Learning

**面向 Java / Spring Boot / Spring AI 开发者的 Docker 从入门到实战手册与 25 套企业级容器脚本库**

[![CI Validate](https://github.com/xxxxsn/docker-learning/actions/workflows/validate.yml/badge.svg)](https://github.com/xxxxsn/docker-learning/actions/workflows/validate.yml)
![Docker Compose V2](https://img.shields.io/badge/Docker%20Compose-V2-2496ED?style=flat-square&logo=docker&logoColor=white)
![Enterprise Stacks](https://img.shields.io/badge/Container%20Stacks-25-2ea44f?style=flat-square)
![Conflict-Free Ports](https://img.shields.io/badge/Default%20Ports-43%20Conflict--Free-blue?style=flat-square)
![Stack](https://img.shields.io/badge/Focus-Java%20%C2%B7%20Spring%20Boot%20%C2%B7%20Spring%20AI-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![Platform](https://img.shields.io/badge/Docs-Windows%20PowerShell%20%2F%20WSL2-0078D4?style=flat-square)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow?style=flat-square)](LICENSE)

[核心亮点](#核心亮点) · [快速开始](#快速开始) · [学习路线](#两周学习路线) · [速查与避坑卡](DOCKER_CHEATSHEET.md) · [常用容器库](#25-套常用容器速查矩阵) · [企业联动组合](#4-套企业高频联动组合) · [目录结构](#目录结构) · [自定义扩展](#如何扩展新容器)

</div>

---

## 核心亮点

- **零冗余工程负担**：不需要写一堆业务子模块，聚焦**核心命令 + `Dockerfile` + `docker-compose.yml`** 串起 80% 日常开发与部署场景。
- **逐行中文注释 + 真实场景**：所有命令与脚本都写清**解决什么问题、参数怎么用、常见坑在哪**，照着敲就能上手。
- **25 套开箱即用的中间件脚本**：按“一个中间件一个独立目录”组织，**43 个默认宿主机端口互不冲突**，统一加入共享网络 `dev-net` 并使用 `${VAR:-默认值}`——不建 `.env` 也能直接启动，想改端口/密码只需复制 `.env.example` 为 `.env`。
- **3 步轻松扩展**：内置 `containers/_template/` 标准脚手架，后续新增任意中间件只需复制、改变量、校验并登记索引。

---

## 快速开始

```powershell
# 1. 克隆仓库并进入目录
git clone git@github.com:xxxxsn/docker-learning.git
cd docker-learning

# 2. 验证 Docker Desktop 与 Compose V2 是否就绪
docker version
docker compose version

# 3. 创建本地开发共享网络（仅需执行一次，containers/ 下所有容器默认加入此网络）
docker network create dev-net

# 4. 按需启动任意常用容器（示例：Redis）
cd containers/redis
docker compose up -d
docker compose ps
```

如需自定义端口、密码或镜像标签（例如把 PostgreSQL 一键切换到 `pgvector/pgvector:pg16`），在对应服务目录下执行：

```powershell
Copy-Item .env.example .env
# 编辑 .env 后重新启动（.env 已被根 .gitignore 忽略，不会误提交密码）
docker compose up -d
```

> [!TIP]
> 文档中的多行命令默认采用 **Windows PowerShell** 反引号 `` ` `` 换行；如果你使用 **Linux / macOS Bash** 或 **Git Bash**，将 `` ` `` 替换为反斜杠 `\` 即可。

---

## 两周学习路线

```mermaid
flowchart LR
    P1["阶段一 (第1~2天)<br/>基础命令与中间件"] --> P2["阶段二 (第3~4天)<br/>数据卷与自定义网络"]
    P2 --> P3["阶段三 (第5~8天)<br/>Dockerfile 多阶段构建"]
    P3 --> P4["阶段四 (第9~12天)<br/>Compose 多容器编排"]
    P4 --> P5["阶段五 (第13~14天)<br/>排障 · 清理 · 镜像分发"]
    P5 --> P6["工具箱实战<br/>25 套容器与联动组合"]
```

建议每天投入 1~2 小时，按顺序阅读主文档 [DOCKER_LEARNING_GUIDE.md](DOCKER_LEARNING_GUIDE.md) 并完成打卡：

- [ ] **阶段一（第 1~2 天）**：前言 & 第 1 章 — 环境验证、3 个核心概念（Image / Container / Registry 类比 Java）、基础命令，跑起 Nginx 与 Redis
- [ ] **阶段二（第 3~4 天）**：第 2 章 — Named Volume vs Bind Mount 持久化实验、自定义网络 `dev-net` 容器名互通
- [ ] **阶段三（第 5~8 天）**：第 3 章 — `Dockerfile` 核心指令、分层缓存、基础版与多阶段构建优化版
  - 对照示例：[dockerfile-v1-basic/Dockerfile](examples/dockerfile-v1-basic/Dockerfile) · [dockerfile-v2-multistage/Dockerfile](examples/dockerfile-v2-multistage/Dockerfile) · [.dockerignore](examples/dockerfile-v2-multistage/.dockerignore)
- [ ] **阶段四（第 9~12 天）**：第 4 章 — `docker-compose.yml` 编排、`depends_on` + `healthcheck` 启动顺序控制
  - 对照示例：[compose-springboot-stack/docker-compose.yml](examples/compose-springboot-stack/docker-compose.yml) · [内置 Spring Boot 3 Demo](examples/compose-springboot-stack/app/pom.xml) · [nginx/default.conf](examples/compose-springboot-stack/nginx/default.conf)
- [ ] **阶段五（第 13~14 天）**：第 5 章 — 排障四板斧、常见故障清单、磁盘清理、仓库推送与离线 `save` / `load`（配套 [DOCKER_CHEATSHEET.md](DOCKER_CHEATSHEET.md) 一页纸速查与 WSL2 避坑）
- [ ] **附录工具箱**：第 6 章 — 熟悉并按需扩展 [containers/README.md](containers/README.md) 中的 25 套企业常用容器脚本

---

## 25 套常用容器速查矩阵

所有服务默认宿主机端口经过统一规划，**0 端口冲突**，且全部通过 `docker compose config --quiet` 静态语法校验。

| 分类 | 服务（点击查看脚本） | 默认宿主机端口 | 一句话场景说明 |
|---|---|---|---|
| **基础数据库与缓存** | [mysql](containers/mysql/docker-compose.yml) | `3306` | MySQL 8.0，附 UTF8MB4 与东八区 `my.cnf` |
| | [postgresql](containers/postgresql/docker-compose.yml) | `5432` | PostgreSQL 16，改 `.env` 可一键切 `pgvector/pgvector:pg16` |
| | [redis](containers/redis/docker-compose.yml) | `6379` | Redis 7 Alpine，附 AOF 持久化 `redis.conf` |
| | [mongodb](containers/mongodb/docker-compose.yml) | `27017` | MongoDB 7 文档数据库，带 `mongosh` 健康检查 |
| **网关 / 存储 / 搜索** | [nginx](containers/nginx/docker-compose.yml) | `8080` | Nginx 1.27，附 `default.conf` 反代注释与静态测试首页 |
| | [minio](containers/minio/docker-compose.yml) | `9000` / `9001`(UI) | S3 兼容对象存储，本地调试文件上传/OSS |
| | [elasticsearch](containers/elasticsearch/docker-compose.yml) | `9200` / `5601`(UI) | ES 8.17 + 中文 Kibana（单机、限堆 512MB） |
| **消息与微服务治理** | [rabbitmq](containers/rabbitmq/docker-compose.yml) | `5672` / `15672`(UI) | RabbitMQ 3.13 Management 消息队列 |
| | [kafka](containers/kafka/docker-compose.yml) | `9092` | Kafka 3.9 KRaft 单机模式，免 ZooKeeper |
| | [rocketmq](containers/rocketmq/docker-compose.yml) | `9876` / `10909` / `10911` / `8085`(UI) | RocketMQ 5.3 + Dashboard，附 `broker.conf` |
| | [nacos](containers/nacos/docker-compose.yml) | `8848` / `9848` | Nacos 2.4 单机注册与配置中心 |
| | [sentinel](containers/sentinel/docker-compose.yml) | `8858` | Sentinel 1.8.8 限流、熔断、降级控制台 |
| | [seata](containers/seata/docker-compose.yml) | `8091`(TC) / `7091`(UI) | Seata 2.2 分布式事务协调器（默认 `file` 模式） |
| | [xxl-job](containers/xxl-job/docker-compose.yml) | `8082` | XXL-JOB 2.4.2 分布式定时任务调度（需先在 MySQL 导表） |
| **可观测性监控** | [prometheus-grafana](containers/prometheus-grafana/docker-compose.yml) | `9090` / `3000`(UI) | Prometheus + Grafana，已自动预置数据源 |
| | [skywalking](containers/skywalking/docker-compose.yml) | `11800` / `12800` / `8086`(UI) | SkyWalking 10.1 链路追踪（默认 H2，可切 ES） |
| **AI 大模型与向量库** | [ollama](containers/ollama/docker-compose.yml) | `11434` | Ollama 本地大模型推理服务（含可选 GPU 注释） |
| | [open-webui](containers/open-webui/docker-compose.yml) | `3002` | 类 ChatGPT 网页界面，默认直连 `dev-ollama` |
| | [qdrant](containers/qdrant/docker-compose.yml) | `6333` / `6334`(gRPC) | 轻量向量库 + Web Dashboard，适配 Spring AI RAG |
| | [milvus](containers/milvus/docker-compose.yml) | `19530` / `9091` / `8087`(UI) | 生产级 RAG 向量库 + Attu（内置依赖不占宿主端口） |
| **CI/CD 与研发工具** | [jenkins](containers/jenkins/docker-compose.yml) | `8088`(UI) / `50000` | Jenkins LTS 持续集成与部署（附可选 `docker.sock`） |
| | [gitea](containers/gitea/docker-compose.yml) | `3001` / `2222`(SSH) | 轻量自建 Git（内置 SQLite，放行 `dev-jenkins` Webhook） |
| | [sonarqube](containers/sonarqube/docker-compose.yml) | `9002` | SonarQube 10.7 代码质量与安全扫描 |
| | [nexus](containers/nexus/docker-compose.yml) | `8089` / `8090`(Docker) | Nexus 3.75 私有 Maven / Docker 制品库 |
| | [mailpit](containers/mailpit/docker-compose.yml) | `1025`(SMTP) / `8025`(UI) | 本地模拟邮件服务器，拦截测试邮件到网页收件箱 |

> 完整默认账号密码、配置文件说明、Spring Boot / Spring AI 接入参数请查阅 **[containers/README.md](containers/README.md)**。

---

## 4 套企业高频联动组合

不需要同时启动 25 个服务，按当前开发场景开启对应组合即可（通过 `dev-net` 容器名直接互通）：

| 联动场景 | 推荐启动顺序 | 关键联动说明 |
|---|---|---|
| **Spring AI 本地 RAG 套** | `ollama` → `open-webui` → `qdrant`（或 `milvus`） | Open WebUI 自动连接 `dev-ollama:11434`；Spring AI 接 `localhost:6334` / `19530` |
| **Spring Cloud Alibaba 微服务套** | `mysql` → `redis` → `nacos` → `sentinel` → `seata` → `rocketmq`（按需加 `xxl-job`） | `xxl-job` 需先导表；纯容器内联调时调整 `brokerIP1` 与 `SEATA_IP` |
| **CI/CD 自动化流水线套** | `gitea` → `jenkins`（可选加 `sonarqube`、`nexus`） | `gitea` 已放行向 `dev-jenkins` 发 Webhook；Jenkins 可直连 `dev-nexus:8081` |
| **可观测性与排障套** | `prometheus-grafana` + `skywalking`（可选先起 `elasticsearch`） | Grafana 自动挂好 Prometheus 数据源；Java Agent 上报 `127.0.0.1:11800` |

详细联动地址与接入示例见 [containers/README.md](containers/README.md#4-常见企业联动组合速查基于-dev-net)。

---

## 目录结构

```text
docker-learning/
├── .gitattributes                    # 强制 LF 换行符，避免 Windows CRLF 弄坏容器脚本
├── .gitignore                        # 忽略 .env、target/、data/、logs/ 等文件
├── LICENSE                           # MIT 开源许可证
├── .github/workflows/validate.yml    # GitHub Actions：Compose 语法 + 端口 + 链接 + Maven 编译校验
├── README.md                         # 仓库首页导览（当前文件）
├── DOCKER_LEARNING_GUIDE.md          # 6 章完整自学主文档（命令 + 脚本 + 注释 + 踩坑）
├── DOCKER_CHEATSHEET.md              # 一页纸速查卡 & Windows/WSL2 7 大避坑清单
├── examples/                         # 配合主文档实操的示例文件
│   ├── dockerfile-v1-basic/          # 第 3 章：基础版 Spring Boot Dockerfile
│   ├── dockerfile-v2-multistage/     # 第 3 章：多阶段构建优化版 Dockerfile + .dockerignore
│   └── compose-springboot-stack/     # 第 4 章：Nginx + Spring Boot 3 Demo + MySQL + Redis 四件套
│       └── app/                      # 内置极简 Spring Boot 项目（/hello、/db、/redis）
└── containers/                       # 第 6 章：25 套常用中间件 Compose 脚本库
    ├── README.md                     # 分类详情、联动组合与扩展规范
    ├── _template/                    # 新增容器的标准复制模板
    └── ...                           # 展开下方查看全部 25 个服务目录
```

<details>
<summary>展开查看 <code>containers/</code> 全部 25 个服务目录</summary>

```text
containers/
├── mysql/                # [数据库/缓存] MySQL 8.0（含 conf/my.cnf）
├── postgresql/           # [数据库/缓存] PostgreSQL 16（支持切 pgvector）
├── redis/                # [数据库/缓存] Redis 7（含 conf/redis.conf）
├── mongodb/              # [数据库/缓存] MongoDB 7
├── nginx/                # [网关/存储/搜索] Nginx 1.27（含 conf/default.conf + html/index.html）
├── minio/                # [网关/存储/搜索] MinIO 对象存储
├── elasticsearch/        # [网关/存储/搜索] Elasticsearch 8.17 + Kibana
├── rabbitmq/             # [消息/微服务] RabbitMQ 3.13（含 Web 控制台）
├── kafka/                # [消息/微服务] Kafka 3.9（KRaft 单机模式）
├── rocketmq/             # [消息/微服务] RocketMQ 5.3 + Dashboard（含 conf/broker.conf）
├── nacos/                # [消息/微服务] Nacos 2.4 单机版
├── sentinel/             # [消息/微服务] Sentinel 1.8.8 控制台
├── seata/                # [消息/微服务] Seata 2.2 分布式事务协调器
├── xxl-job/              # [消息/微服务] XXL-JOB 2.4.2 分布式任务调度
├── prometheus-grafana/   # [可观测性] Prometheus + Grafana（含抓取配置与自动数据源）
├── skywalking/           # [可观测性] SkyWalking 10.1（OAP + UI）
├── ollama/               # [AI/向量库] Ollama 本地大模型
├── open-webui/           # [AI/向量库] Open WebUI 网页对话界面
├── qdrant/               # [AI/向量库] Qdrant 向量数据库
├── milvus/               # [AI/向量库] Milvus 2.4 Standalone + Attu
├── jenkins/              # [CI/CD/工具] Jenkins LTS
├── gitea/                # [CI/CD/工具] Gitea 1.22
├── sonarqube/            # [CI/CD/工具] SonarQube 10.7 Community
├── nexus/                # [CI/CD/工具] Nexus 3.75 私有制品库
└── mailpit/              # [CI/CD/工具] Mailpit 1.21 本地模拟邮件服务器
```

</details>

---

## 如何扩展新容器

以后遇到 **ClickHouse、Keycloak、Loki + Promtail、Zipkin、ZooKeeper、Harbor** 等新组件，按 3 步扩充即可：

1. **复制模板**：`Copy-Item -Recurse containers\_template containers\<服务名>`
2. **修改配置**：按 `# TODO:` 提示替换镜像、端口（避免与现有 43 个端口冲突）、环境变量、挂载卷与健康检查，保持 `${VAR:-默认值}` 与 `dev-net` 网络约定。
3. **校验并登记**：运行 `docker compose config --quiet` 校验语法通过后，补充到 [containers/README.md](containers/README.md) 索引表和本文件表格中。

> [!CAUTION]
> 本仓库所有默认账号密码及简化配置（如 Elasticsearch 默认关闭 xpack 认证、Nacos 默认免登录、Seata 默认 `file` 存储、Jenkins 可选 `docker.sock` 挂载注释）**仅限受信任的本地学习环境使用**。部署到测试或生产服务器前，务必修改强密码并开启对应安全认证与网络隔离。

---

## License

本项目采用 [MIT License](LICENSE) 开源许可。
