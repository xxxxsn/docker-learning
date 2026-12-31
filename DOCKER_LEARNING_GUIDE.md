# Docker 从入门到实战学习文档（Java / Spring 开发者版）

> **环境约定**：本文档示例默认在 **Windows PowerShell + Docker Desktop（WSL2 后端）** 下编写和测试。
>
> **换行符提示**：
> - **Windows PowerShell** 多行命令使用反引号 `` ` `` 换行（本文档默认写法）。
> - **Linux / macOS Bash**（以及 Git Bash）多行命令使用反斜杠 `\` 换行。
> - 如果你不想换行，也可以直接把命令合并成一行运行。

---

## 目录

- [前言：环境准备与核心概念](#前言环境准备与核心概念)
- [第 1 章：核心基础命令——用容器快速跑起中间件](#第-1-章核心基础命令用容器快速跑起中间件)
- [第 2 章：数据持久化（Volume）与容器网络（Network）](#第-2-章数据持久化volume与容器网络network)
- [第 3 章：编写 Dockerfile——打包自己的 Spring Boot 应用](#第-3-章编写-dockerfile打包自己的-spring-boot-应用)
- [第 4 章：Docker Compose 多容器编排——一键启停整套环境](#第-4-章docker-compose-多容器编排一键启停整套环境)
- [第 5 章：日常排障、资源清理与镜像分发](#第-5-章日常排障资源清理与镜像分发)
- [第 6 章：常用容器脚本速查与扩展指南](#第-6-章常用容器脚本速查与扩展指南)

---

## 前言：环境准备与核心概念

### 0.1 环境验证

**使用场景**：安装好 Docker Desktop 后（确认 Settings → General 已勾选 *Use the WSL 2 based engine*），先验证 Docker 客户端、服务端和 Compose 插件是否都正常工作。

```powershell
# 查看 Docker 客户端与服务端（Engine）版本；能同时看到 Client 和 Server 说明守护进程已启动
docker version

# 查看 Docker Compose V2 版本（现代写法是 "docker compose"，中间是空格不是短横线）
docker compose version

# 查看 Docker 详细运行信息（包括镜像加速器、存储驱动、WSL2 内存等）
docker info

# 运行官方最小测试镜像：会自动拉取 hello-world 镜像、创建容器并打印欢迎语后退出
docker run --rm hello-world
```

**常见踩坑**：
- 报错 `error during connect ... dockerDesktopLinuxEngine`：说明 Docker Desktop 还没有启动完成，打开桌面应用等待左下角变绿。
- 国内拉取镜像慢或超时：在 Docker Desktop → **Settings → Docker Engine** 中配置可用的镜像加速地址（`"registry-mirrors": [...]`），然后点击 *Apply & Restart*。

### 0.2 只记 3 个核心概念（用 Java 类比理解）

| Docker 概念 | 英文 | Java 类比 | 作用说明 |
|---|---|---|---|
| **镜像** | Image | 编译好的 `.class` / 安装包 | 只读模板，包含运行程序所需的代码、JRE、依赖库和环境变量 |
| **容器** | Container | `new` 出来的对象实例 | 镜像运行后的独立进程；同一个镜像可以启动多个互不干扰的容器 |
| **仓库** | Registry | Maven 中央仓库 / 私服 | 存放和分发镜像的地方，如 Docker Hub、阿里云 ACR、公司 Harbor |

一句话串起来：从 **Registry** 拉取 **Image**（`docker pull`），再基于它启动 **Container**（`docker run`）。

---

## 第 1 章：核心基础命令——用容器快速跑起中间件

### 1.1 镜像管理（`pull` / `images` / `rmi` / `tag`）

**使用场景**：本地还没有某个中间件镜像、想确认已下载镜像的体积与版本、清理老旧无用镜像，或者推送私服前给镜像打别名标签。

```powershell
# 从仓库拉取指定版本镜像；强烈建议写明标签（如 7-alpine），避免 latest 版本变化导致环境不一致
docker pull redis:7-alpine

# 列出本地已有的所有镜像（包含仓库名、标签、Image ID、创建时间和体积）
docker images

# 按仓库名过滤本地镜像
docker images redis

# 给镜像打一个新标签（不会复制文件，只是新增一个指向同一 Image ID 的别名，常用于推送私服前）
docker tag redis:7-alpine my-registry.example.com/infra/redis:7-alpine

# 删除指定镜像（如果仍有容器在使用该镜像，会报错拒绝删除；加 -f 可强制删除标签）
docker rmi my-registry.example.com/infra/redis:7-alpine
```

### 1.2 容器生命周期管理（`run` / `ps` / `stop` / `start` / `rm`）

**使用场景**：日常快速启停单个中间件、测试某个端口服务、查看容器运行状态以及销毁测试容器。

#### `docker run` 最常用参数全解

```powershell
# 启动一个可从浏览器访问的 Nginx 容器（PowerShell 使用 ` 换行）
docker run `
  -d `                          # detached 模式：在后台运行，不霸占当前终端
  --name my-nginx `             # 指定容器名称；不写时 Docker 会随机起一个英文名
  -p 8080:80 `                  # 端口映射：宿主机端口:容器内端口（浏览器访问 localhost:8080 -> 容器 80）
  --restart unless-stopped `    # 重启策略：异常退出或 Docker 重启时自动拉起（除非你手动 stop）
  nginx:1.27-alpine             # 使用的镜像名称:标签
```

其他高频参数说明：
- `-e KEY=VALUE`：向容器传入环境变量，例如 `-e MYSQL_ROOT_PASSWORD=root123456`。
- `-v 宿主/卷名:容器路径`：挂载数据卷或配置文件（第 2 章详解）。
- `--network dev-net`：加入自定义网络（第 2 章详解）。
- `--rm`：容器停止后**自动删除**，非常适合临时跑测试命令或一次性工具容器（注意：不能和 `--restart` 同时使用）。

#### 查看、启停与删除容器

```powershell
# 查看当前【正在运行】的容器
docker ps

# 查看【所有】容器（包含已停止、启动失败退出的容器，排障必用）
docker ps -a

# 停止、启动、重启容器（支持容器名或容器 ID 前几位）
docker stop my-nginx
docker start my-nginx
docker restart my-nginx

# 删除已停止的容器
docker rm my-nginx

# 强制停止并删除正在运行的容器（练习清理时常用，生产环境慎用）
docker rm -f my-nginx
```

**常见踩坑**：
- `port is already allocated`：宿主机端口被其他程序或另一个容器占用了，换一个宿主机端口（改冒号**左边**，例如 `-p 8081:80`）。
- `The container name "/my-nginx" is already in use`：同名容器还存在（可能是停止状态），用 `docker ps -a` 确认后先 `docker rm my-nginx`。

### 1.3 日志查看、进入容器与文件拷贝（`logs` / `exec` / `cp`）

**使用场景**：容器启动后连不上或秒退，查看报错日志；需要进容器内用客户端命令调试（如 `redis-cli`、`mysql`）或检查配置文件是否挂载正确；临时从宿主机和容器之间拷文件。

```powershell
# 查看容器最后 100 行日志，并持续实时追踪新日志（按 Ctrl+C 退出追踪，不会停止容器）
docker logs -f --tail 100 my-nginx

# 查看带时间戳的日志（定位报错时间点很实用）
docker logs -t --tail 50 my-nginx

# 以交互式终端进入正在运行的容器内部执行命令
# -i: 保持标准输入打开  -t: 分配伪终端
# Alpine 精简镜像通常没有 bash，改用 sh 即可
docker exec -it my-nginx sh

# 不进入交互终端，直接在宿主机执行容器内的一条命令（适合脚本或快速检查）
docker exec my-nginx ls -la /etc/nginx/conf.d

# 在宿主机与容器之间复制文件（方向取决于路径顺序）
docker cp my-nginx:/etc/nginx/conf.d/default.conf .\default.conf.bak
docker cp .\default.conf.bak my-nginx:/tmp/default.conf
```

### 1.4 本章实战：一条命令跑起 Nginx 和 Redis 并验证

**使用场景**：刚学完基础命令，立即动手体验“无需本机安装环境，10 秒启动并验证两个中间件”。

```powershell
# 1. 启动 Nginx，映射到宿主机 8080 端口
docker run -d --name demo-nginx -p 8080:80 nginx:1.27-alpine

# 2. 启动 Redis（Alpine 轻量版），设置访问密码为 123456
docker run -d --name demo-redis -p 6379:6379 redis:7-alpine redis-server --requirepass 123456

# 3. 验证 Nginx：浏览器打开 http://localhost:8080，或在 PowerShell 发起请求
curl.exe -I http://localhost:8080

# 4. 验证 Redis：通过容器内自带的 redis-cli 执行 PING，预期返回 PONG
docker exec -it demo-redis redis-cli -a 123456 ping

# 5. 练习结束后清理这两个临时容器
docker rm -f demo-nginx demo-redis
```

---

## 第 2 章：数据持久化（Volume）与容器网络（Network）

### 2.1 容器删除为什么会丢数据？

Docker 镜像是只读层叠加而成的，容器启动时会在最上面加一层**可写层（Writable Layer）**。数据库写入的数据、日志、临时文件默认都写在可写层里。**一旦执行 `docker rm` 删除容器，这层可写层也跟着被销毁**，数据就会永久丢失。

解决办法就是**挂载（Mount）**：把容器内需要保存数据的目录映射到容器外部。

### 2.2 Named Volume vs Bind Mount 怎么选？

| 挂载方式 | 命令写法 | 数据存放位置 | 适用场景 |
|---|---|---|---|
| **命名卷（Named Volume）** | `-v mysql_data:/var/lib/mysql` | 由 Docker 托管的内部目录 | **数据库数据文件**（MySQL / PostgreSQL / Redis / MinIO），性能好、跨平台、无需关心宿主机路径权限 |
| **绑定挂载（Bind Mount）** | `-v D:\conf\my.cnf:/etc/mysql/conf.d/my.cnf:ro` | 你指定的宿主机真实路径 | **配置文件**（加 `:ro` 只读更安全）、前端静态页面、开发时实时同步的源码或日志 |

**常见踩坑**：在 Windows 下使用 Bind Mount 挂载**单个文件**时，如果宿主机该文件还不存在，Docker 会自动帮你创建一个**同名文件夹**，导致容器报错 `Is a directory`。因此挂载单文件前，务必先确保该文件真实存在！

### 2.3 数据卷命令与 MySQL 持久化验证实验

**使用场景**：用一次“删容器重建”的真实实验，彻底验证命名卷能让 MySQL 数据不丢失。

```powershell
# 查看所有数据卷
docker volume ls

# 手动创建一个命名卷（不手动建也可以，docker run -v 命名卷名:... 时会自动创建）
docker volume create demo-mysql-data

# 1. 启动 MySQL 8 容器，将容器内数据目录 /var/lib/mysql 挂载到命名卷 demo-mysql-data
docker run -d `
  --name demo-mysql `
  -p 3306:3306 `
  -e MYSQL_ROOT_PASSWORD=root123456 `
  -e MYSQL_DATABASE=demo_db `
  -v demo-mysql-data:/var/lib/mysql `
  mysql:8.0

# 等待约 15~20 秒让 MySQL 完成首次初始化，可查看日志确认出现 "ready for connections"
docker logs --tail 30 demo-mysql

# 2. 进入 MySQL 创建一张测试表并插入一条数据
docker exec -it demo-mysql mysql -uroot -proot123456 -D demo_db -e `
  "CREATE TABLE IF NOT EXISTS note (id INT PRIMARY KEY, content VARCHAR(100)); INSERT INTO note VALUES (1, '容器删了我也还在');"

# 3. 模拟故障或升级：彻底删除容器！
docker rm -f demo-mysql

# 4. 用同一个命名卷 demo-mysql-data 重新创建容器
docker run -d `
  --name demo-mysql `
  -p 3306:3306 `
  -e MYSQL_ROOT_PASSWORD=root123456 `
  -v demo-mysql-data:/var/lib/mysql `
  mysql:8.0

# 等待约 10 秒后查询，预期依然能查到 "容器删了我也还在"
docker exec -it demo-mysql mysql -uroot -proot123456 -D demo_db -e "SELECT * FROM note;"

# 5. 查看命名卷详情（可以看到实际管理元数据）
docker volume inspect demo-mysql-data

# 6. 实验完清理（删容器不会删卷；确认不要数据时再执行 volume rm）
docker rm -f demo-mysql
docker volume rm demo-mysql-data
```

### 2.4 容器网络与 `dev-net` 自定义桥接网络

**使用场景**：多个容器之间需要互相通信（例如 Spring Boot 容器连接 MySQL、Redis 容器；Nginx 容器反向代理 Spring Boot 容器）。

**核心结论（必记）**：
- Docker 默认的 `bridge` 网络**不支持通过容器名互访**，只能查容器 IP（但容器重启后 IP 会变，非常不可靠）。
- **自定义桥接网络**（例如我们统一建一个 `dev-net`）内置了 DNS 服务：**同一个自定义网络中的容器，可以直接把对方的“容器名”或 Compose“服务名”当作主机名访问**！
- **从容器内访问宿主机上的服务**（例如你在 IDEA 里直接跑 Spring Boot，想连容器里的 Nginx 反向代理过来）：在 Docker Desktop 中使用特殊域名 `host.docker.internal`。

```powershell
# 创建全局本地开发共享网络（只需执行一次，第 6 章 containers/ 下所有脚本默认复用此网络）
docker network create dev-net

# 查看所有网络
docker network ls

# 查看 dev-net 中当前接入了哪些容器及各自的 IP
docker network inspect dev-net
```

### 2.5 本章实战：两个容器在 `dev-net` 中按容器名互通

**使用场景**：直观验证“自定义网络里不用写死 IP，直接用容器名即可访问”。

```powershell
# 确保 dev-net 已存在
docker network inspect dev-net 2>$null | Out-Null; if ($LASTEXITCODE -ne 0) { docker network create dev-net }

# 1. 启动一个后端 Nginx 容器并加入 dev-net，容器名为 web-a
docker run -d --name web-a --network dev-net nginx:1.27-alpine

# 2. 启动一个临时客户端容器同样加入 dev-net，用容器名 web-a 直接请求它的 80 端口
# --rm 表示命令执行完后自动删除这个临时容器
docker run --rm --network dev-net curlimages/curl:8.11.1 -s -I http://web-a

# 3. 预期看到 HTTP/1.1 200 OK —— 说明容器名自动解析成功！

# 4. 清理测试容器
docker rm -f web-a
```

---

## 第 3 章：编写 `Dockerfile`——打包自己的 Spring Boot 应用

### 3.1 常用指令速查与使用场景

| 指令 | 作用 | 使用场景与注意点 |
|---|---|---|
| `FROM` | 指定基础镜像 | 必须放在第一行；Java 17 运行优先用 `eclipse-temurin:17-jre` 或 `17-jre-alpine` |
| `WORKDIR` | 设置容器内工作目录 | 不存在会自动创建；后续 `COPY`、`RUN`、`CMD` 都基于该目录执行 |
| `COPY` | 复制本地文件到镜像 | **推荐**，语义简单透明，如 `COPY target/*.jar /app/app.jar` |
| `ADD` | 类似 `COPY`，但支持自动解压 tar 和下载 URL | 除非明确需要自动解压本地压缩包，否则优先用 `COPY` |
| `RUN` | **构建镜像时**执行命令 | 如安装系统包 `apk add`、执行 `mvn package`；每条 `RUN` 会生成一层 |
| `ENV` | 设置镜像环境变量（运行期也生效） | 如 `TZ=Asia/Shanghai`、`JAVA_OPTS="-XX:MaxRAMPercentage=75.0"` |
| `ARG` | 仅**构建阶段**有效的变量 | 如 `ARG JAR_FILE=target/*.jar`，避免把敏感信息写入运行期环境 |
| `EXPOSE` | 声明容器服务监听端口 | **仅作文档声明**，不会真的映射端口；实际映射仍靠 `docker run -p` |
| `ENTRYPOINT` | 容器启动时的主入口命令 | 固定执行程序本身（例如 `java -jar`），不容易被 `docker run` 后面的参数覆盖 |
| `CMD` | 容器启动时的默认命令或参数 | 可被 `docker run <image> <新命令>` 覆盖，常与 `ENTRYPOINT` 配合传默认参数 |
| `USER` | 指定运行容器的用户 | 生产环境避免以 `root` 身份跑 Java 进程，降低安全风险 |
| `HEALTHCHECK` | 定义容器内部健康检查 | 可让 Docker / Compose 感知应用是否真正可用 |

### 3.2 镜像分层与缓存优化原则

**使用场景**：修改一行 Controller 代码后重新打包镜像，不希望每次都重新下载一遍几百 MB 的 Maven 依赖。

Docker 构建时会逐行执行 `Dockerfile` 并缓存每一层。**一旦某一行发生变化，它和它后面的所有层都会失效重跑**。

因此黄金原则是：**变化频率低的操作放前面，变化频率高的操作放后面**。
- 先 `COPY pom.xml .` 再 `RUN mvn dependency:go-offline -B`（只要依赖没改，这一层永远命中缓存！）。
- 再 `COPY src ./src` 然后 `RUN mvn clean package -DskipTests -B`（改业务代码时只重跑这一层）。

### 3.3 实战 v1：基础版 Spring Boot `Dockerfile`

**使用场景**：你已经在本地用 IDEA 或 Maven 打好了 jar 包（例如 `target/demo-0.0.1-SNAPSHOT.jar`），想用最简单直接的方式把它装进容器运行。

完整文件已放在：[examples/dockerfile-v1-basic/Dockerfile](examples/dockerfile-v1-basic/Dockerfile)

```dockerfile
# 第一步：选择带 Java 17 运行时（JRE）的官方镜像，无需完整 JDK 减小体积
FROM eclipse-temurin:17-jre

# 第二步：设置时区为上海，避免日志和业务时间差 8 小时
ENV TZ=Asia/Shanghai

# 第三步：设置容器内工作目录
WORKDIR /app

# 第四步：将本地打包好的 jar 复制到容器内，统一重命名为 app.jar
COPY target/*.jar app.jar

# 第五步：声明容器默认监听 8080 端口（仅作声明，映射仍需 -p）
EXPOSE 8080

# 第六步：允许运行时通过 -e JAVA_OPTS=... 覆盖 JVM 参数
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75.0"

# 第七步：使用 sh -c 以便正确展开 $JAVA_OPTS 环境变量并启动 Spring Boot
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]
```

**构建与运行命令**（在你的 Spring Boot 项目根目录下执行，假设已将上述 `Dockerfile` 复制过去）：

```powershell
# 1. 先在本地打包 Spring Boot 项目（跳过测试加快演示）
mvn clean package -DskipTests

# 2. 构建镜像（-t 指定镜像名:标签，最后的 "." 表示构建上下文为当前目录）
docker build -t my-springboot:v1 .

# 3. 启动容器并映射到宿主机 8080 端口
# 若需连 dev-net 中的 MySQL/Redis，加上 --network dev-net 和对应的 -e 环境变量即可
docker run -d `
  --name my-app-v1 `
  -p 8080:8080 `
  -e SPRING_PROFILES_ACTIVE=prod `
  my-springboot:v1

# 4. 查看启动日志
docker logs -f --tail 50 my-app-v1
```

### 3.4 实战 v2：多阶段构建优化版 `Dockerfile` + `.dockerignore`

**使用场景**：CI/CD 流水线或服务器上**没有预装 Maven 和 JDK**，只需拉取源码就能直接 `docker build` 出体积更小、安全性更高、自带依赖缓存的生产级镜像。

完整文件已放在：
- [examples/dockerfile-v2-multistage/Dockerfile](examples/dockerfile-v2-multistage/Dockerfile)
- [examples/dockerfile-v2-multistage/.dockerignore](examples/dockerfile-v2-multistage/.dockerignore)

```dockerfile
# ==================== 阶段 1：构建阶段（包含 Maven 和 JDK，最终不会进入运行镜像） ====================
FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /build

# 优先单独复制 pom.xml 并预下载依赖：利用镜像分层缓存，只要依赖不变就不会重复下载
COPY pom.xml .
RUN mvn dependency:go-offline -B

# 再复制源码并打包（修改 Java 代码时只重新执行这一步）
COPY src ./src
RUN mvn clean package -DskipTests -B

# ==================== 阶段 2：运行阶段（仅保留轻量 Alpine JRE 和最终 jar） ====================
FROM eclipse-temurin:17-jre-alpine

# Alpine 默认不含完整时区数据，手动安装 tzdata 并设置上海时区
ENV TZ=Asia/Shanghai
RUN apk add --no-cache tzdata && \
    cp /usr/share/zoneinfo/Asia/Shanghai /etc/localtime && \
    echo "Asia/Shanghai" > /etc/timezone

# 创建非 root 普通用户，遵循最小权限原则，提高容器安全性
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

WORKDIR /app

# 只从 builder 阶段复制打包产物 jar，Maven 和源码统统丢弃
COPY --from=builder --chown=appuser:appgroup /build/target/*.jar app.jar

# 切换为非 root 用户运行 Java 进程
USER appuser

EXPOSE 8080

# 容器感知内存配置：最多使用容器内存限制的 75%，避免写死 -Xmx 导致 OOM Killed
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75.0 -Dfile.encoding=UTF-8"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]
```

**为什么要配 `.dockerignore`？**
执行 `docker build .` 时，Docker 会把当前目录下的所有文件打包发送给 Docker Engine（构建上下文）。如果不忽略 `.git/`、`target/`、`.idea/`、`*.log` 等目录，不仅构建变慢，还可能把本地 `.env` 敏感配置误打进镜像！

**构建与对比体积**：

```powershell
# 构建 v2 多阶段镜像
docker build -t my-springboot:v2 .

# 对比 v1 与 v2 镜像体积和层数
docker images my-springboot
```

---

## 第 4 章：Docker Compose 多容器编排——一键启停整套环境

### 4.1 为什么要用 Compose？

当项目同时需要 **Spring Boot + MySQL + Redis + Nginx** 时，手动敲 4 条超长的 `docker run` 命令既容易写错参数，也没法保证启动顺序。

`Docker Compose` 让你用**一份声明式的 `docker-compose.yml` 文件**描述整套服务，做到：**一条命令全部拉起，一条命令全部停掉**。

### 4.2 `docker-compose.yml` 核心字段说明

| 字段 | 作用说明 |
|---|---|
| `services:` | 定义所有容器服务，每个子键（如 `mysql`、`redis`、`app`）就是一个服务名，也是网络内默认主机名 |
| `image:` / `build:` | `image` 直接用现成镜像；`build` 指定 `Dockerfile` 所在目录现场构建 |
| `container_name:` | 显式指定容器名，方便 `docker logs` / `docker exec` |
| `ports:` | 端口映射列表，格式 `"宿主机端口:容器端口"` |
| `environment:` / `env_file:` | 注入环境变量，推荐配合 `${VAR:-默认值}` 和 `.env` 文件避免写死密码 |
| `volumes:` | 挂载命名卷或配置文件（命名卷需在文件顶层 `volumes:` 声明） |
| `networks:` | 加入指定网络（Compose 默认自动创建一个隔离网络，也可显式声明） |
| `healthcheck:` | 定义容器内部健康检查命令与重试策略 |
| `depends_on:` | 控制启动依赖；配合 `condition: service_healthy` 可解决 **Spring Boot 启动比 MySQL 快导致刚启动就连库失败** 的经典问题！ |
| `restart:` | 重启策略，开发环境常用 `unless-stopped` |

> **版本语法提示**：现代 Docker Compose V2 已废弃文件顶层的 `version: "3.8"` 字段，直接从 `services:` 开始写即可，避免控制台出现 obsolete 警告。

### 4.3 常用 Compose 命令（必须在含 `docker-compose.yml` 的目录执行）

```powershell
# 一键后台启动所有服务（首次会自动拉镜像、建网络、建卷）
docker compose up -d

# 修改了 Dockerfile 或业务代码后，重新构建并平滑重启变更的服务
docker compose up -d --build

# 仅查看当前编排项目下各服务的运行状态与健康状态（healthy / starting）
docker compose ps

# 实时追踪所有服务（或指定服务如 app）的合并日志
docker compose logs -f --tail 100
docker compose logs -f app

# 进入编排中的某个服务容器（直接写服务名即可，不必记完整 container_name）
docker compose exec mysql mysql -uroot -proot123456
docker compose exec redis redis-cli -a 123456 ping

# 停止并移除容器和网络（默认【保留】命名卷数据，安全常用）
docker compose down

# 【危险提示】加 -v 会连同命名卷里的数据库数据一起彻底删除！仅在你想重置全部数据时使用
# docker compose down -v
```

### 4.4 本章综合实战：Spring Boot + MySQL 8 + Redis 7 + Nginx 四件套

**使用场景**：用一份编排文件还原接近真实项目的完整部署拓扑：
- 外部浏览器访问 `http://localhost:8080`（默认 `NGINX_PORT=8080`）→ 进入 **Nginx**。
- Nginx 通过自定义网络 `app-net` 将请求反向代理到 `http://app:8080`（**Spring Boot**）。
- Spring Boot 等 MySQL、Redis 都变成 `healthy` 后再启动，通过服务名 `mysql:3306`、`redis:6379` 访问中间件。

完整文件已放在：[examples/compose-springboot-stack/](examples/compose-springboot-stack/)
- [examples/compose-springboot-stack/docker-compose.yml](examples/compose-springboot-stack/docker-compose.yml)
- [examples/compose-springboot-stack/.env.example](examples/compose-springboot-stack/.env.example)
- [examples/compose-springboot-stack/nginx/default.conf](examples/compose-springboot-stack/nginx/default.conf)
- [examples/compose-springboot-stack/app/](examples/compose-springboot-stack/app/pom.xml)（内置极简 Spring Boot 3 Demo + 多阶段 `Dockerfile`，开箱即用）

**运行步骤**：

```powershell
cd E:\Project\docker-learning\examples\compose-springboot-stack

# 1. （可选）复制环境变量示例文件并按需修改端口/密码
Copy-Item .env.example .env

# 2. 校验配置文件语法是否正确（不会真正启动容器）
docker compose config

# 3. 构建内置 ./app 并启动整套服务
docker compose up -d --build

# 4. 观察 MySQL/Redis 变为 healthy 后 app 自动启动
docker compose ps

# 5. 验证 Nginx -> Spring Boot -> MySQL / Redis 全链路
curl.exe http://localhost:8080/hello
curl.exe http://localhost:8080/db
curl.exe http://localhost:8080/redis
curl.exe http://localhost:8080/actuator/health
```

---

## 第 5 章：日常排障、资源清理与镜像分发

> **速查与 Windows 避坑**：日常查命令以及 WSL2 内存限额、C 盘 `ext4.vhdx` 压缩、日志防爆盘、Hyper-V 保留端口排查，请直接查看 [DOCKER_CHEATSHEET.md](DOCKER_CHEATSHEET.md)。

### 5.1 排障四板斧（`logs` / `inspect` / `exec` / `stats`）

**使用场景**：遇到容器起不来、接口超时、内存飙高、配置文件没生效等问题时，按以下顺序排查。

```powershell
# 1. 查日志：90% 的启动报错都能在这里直接看到
docker logs -f --tail 100 <容器名>

# 2. 查元数据：查看容器实际挂载了哪些目录、有哪些环境变量、在哪个网络、什么 IP、为何退出
docker inspect <容器名>
# 常用快捷过滤：仅看容器 IP 和端口绑定
docker inspect -f '{{range .NetworkSettings.Networks}}{{.IPAddress}} {{end}}' <容器名>
# 常用快捷过滤：看上次退出的 ExitCode 和是否触发 OOM（内存溢出）
docker inspect -f 'ExitCode={{.State.ExitCode}} OOMKilled={{.State.OOMKilled}}' <容器名>

# 3. 进容器现场排查：测连通性、看配置文件内容
docker exec -it <容器名> sh

# 4. 看实时资源占用：CPU、内存、网络 I/O、磁盘读写（按 Ctrl+C 退出）
docker stats
```

#### 常见 4 类故障速查表

| 故障现象 | 常见原因 | 排查与解决思路 |
|---|---|---|
| **端口占用**（`port is already allocated`） | 宿主机端口被其他容器或本地服务（如本地安装的 MySQL）占用了 | `Get-NetTCPConnection -LocalPort 3306` 查占用进程，或改 Compose 的宿主机端口 |
| **容器启动后秒退**（`Exited (1)`） | 环境变量缺失、配置文件挂载路径写错、主进程在前台运行完就退出了 | 立刻执行 `docker logs <容器名>`；若提示 `Is a directory`，检查 Bind Mount 单文件是否在宿主机存在 |
| **容器连不上其他容器 / 宿主机** | 用了默认 `bridge` 网络却填了容器名；或在容器里写了 `localhost` 企图连宿主机 | 容器间通信必须加入**同一自定义网络**并用服务名/容器名；连宿主机请用 `host.docker.internal` |
| **应用突然无报错被重启** | 容器触发内存限制被内核杀掉（`ExitCode=137`） | `docker inspect` 查看 `OOMKilled` 是否为 `true`，调大容器内存限制或为 JVM 配置 `-XX:MaxRAMPercentage=75.0` |

### 5.2 磁盘空间查看与安全清理

**使用场景**：学习一段时间后，Docker Desktop 虚拟磁盘（WSL2 vhdx）会越来越大，定期安全清理可释放大量 C 盘空间。

```powershell
# 查看镜像、容器、数据卷、构建缓存各占了多少空间
docker system df

# 删除悬空镜像（标签显示为 <none> 的中间产物，通常是重新 docker build 留下的，最安全）
docker image prune

# 删除所有已停止的容器
docker container prune

# 清理无用的构建缓存（释放空间非常明显）
docker builder prune

# 【一键清理】删除所有已停止容器 + 未使用网络 + 悬空镜像 + 构建缓存
# 不会删除正在运行的容器，也不会默认删除 Named Volume 数据卷
docker system prune
```

> **谨慎**：不要随手加 `--volumes` 参数（`docker system prune --volumes`），否则未被运行容器引用的数据库卷会被清空！

### 5.3 镜像分发：推送仓库与离线导入导出

**使用场景**：
- **在线分发**：本地或 CI 构建好镜像，推送到 Docker Hub / 阿里云 ACR / Harbor，服务器直接 `docker pull`。
- **离线迁移**：内网生产服务器没有外网权限，需要打包成 `.tar` 文件拷贝过去加载。

#### 在线推送仓库

```powershell
# 1. 登录目标镜像仓库（Docker Hub 直接 docker login；私服或阿里云加上域名）
docker login registry.cn-hangzhou.aliyuncs.com

# 2. 按目标仓库规范重新打标签
docker tag my-springboot:v2 registry.cn-hangzhou.aliyuncs.com/my-ns/my-springboot:1.0.0

# 3. 推送镜像
docker push registry.cn-hangzhou.aliyuncs.com/my-ns/my-springboot:1.0.0
```

#### 离线导出与导入（内网部署必备）

```powershell
# 在有网机器或构建机上：将镜像导出为 tar 压缩包（-o 指定输出文件路径）
docker save -o D:\temp\my-springboot-v2.tar my-springboot:v2

# 拷贝到离线服务器后：从 tar 包导入镜像（注意导入后镜像名与标签会原样保留）
docker load -i D:\temp\my-springboot-v2.tar

# 验证导入成功
docker images my-springboot
```

---

## 第 6 章：常用容器脚本速查与扩展指南

### 6.1 常用容器总览表（`containers/` 模块化脚本库，共 25 个）

所有常用中间件均已整理为**独立的 `docker-compose.yml` 目录**，位于 [containers/](containers/README.md)。默认全部加入共享网络 `dev-net`，所有默认宿主机端口互不冲突，方便随时按需组合启动。

> 完整分类说明与 **4 套企业联动组合**（Spring AI RAG、微服务治理、CI/CD 流水线、可观测性监控）见 [containers/README.md](containers/README.md)。

| 服务 | 默认镜像 | 默认宿主机端口 | 默认账号 / 密码 | 使用场景 | 脚本目录 |
|---|---|---|---|---|---|
| **MySQL** | `mysql:8.0` | `3306` | `root` / `root123456` | 关系型数据库（附 UTF8MB4 与东八区 `my.cnf`） | [containers/mysql](containers/mysql/docker-compose.yml) |
| **PostgreSQL** | `postgres:16-alpine` | `5432` | `postgres` / `postgres123456` | 通用数据库；改环境变量可一键切 `pgvector` 做向量库 | [containers/postgresql](containers/postgresql/docker-compose.yml) |
| **Redis** | `redis:7-alpine` | `6379` | 密码 `123456` | 缓存、分布式锁、会话（附 AOF 持久化 `redis.conf`） | [containers/redis](containers/redis/docker-compose.yml) |
| **MongoDB** | `mongo:7` | `27017` | `admin` / `admin123456` | 文档型数据库（动态结构 JSON / 评论快照等） | [containers/mongodb](containers/mongodb/docker-compose.yml) |
| **Nginx** | `nginx:1.27-alpine` | `8080` | 无 | 静态资源托管、反向代理（附 `default.conf` 与首页） | [containers/nginx](containers/nginx/docker-compose.yml) |
| **MinIO** | `cgr.dev/chainguard/minio:latest` | `9000`(API) / `9001`(UI) | `minioadmin` / `minioadmin123` | S3 兼容对象存储（Chainguard 镜像替代原 `minio/minio`） | [containers/minio](containers/minio/docker-compose.yml) |
| **Elasticsearch + Kibana** | `elasticsearch:8.17.0` / `kibana:8.17.0` | `9200` / `5601`(UI) | 无（本地关认证） | 全文检索与日志分析（已限堆 512MB、Kibana 中文界面） | [containers/elasticsearch](containers/elasticsearch/docker-compose.yml) |
| **RabbitMQ** | `rabbitmq:3.13-management-alpine` | `5672` / `15672`(UI) | `admin` / `admin123456` | 消息队列、异步解耦（自带 Web 管理控制台） | [containers/rabbitmq](containers/rabbitmq/docker-compose.yml) |
| **Kafka** | `apache/kafka:3.9.0` | `9092` | 无 | 高吞吐消息队列（KRaft 单机，容器内用 `dev-kafka:29092`） | [containers/kafka](containers/kafka/docker-compose.yml) |
| **RocketMQ** | `apache/rocketmq:5.3.1` | `9876` / `10909` / `10911` / `8085`(UI) | 无 | 事务/延迟/顺序消息（含 NameServer + Broker + Dashboard） | [containers/rocketmq](containers/rocketmq/docker-compose.yml) |
| **Nacos** | `nacos/nacos-server:v2.4.3` | `8848` / `9848` | 单机默认免登（可配鉴权） | Spring Cloud Alibaba 注册中心 / 配置中心 | [containers/nacos](containers/nacos/docker-compose.yml) |
| **Sentinel** | `bladex/sentinel-dashboard:1.8.8` | `8858` | `sentinel` / `sentinel` | 微服务限流、熔断、降级控制台 | [containers/sentinel](containers/sentinel/docker-compose.yml) |
| **Seata** | `apache/seata-server:2.2.0` | `8091`(TC) / `7091`(UI) | `seata` / `seata` | 分布式事务协调器（默认 `file` 模式，可切 `db`） | [containers/seata](containers/seata/docker-compose.yml) |
| **XXL-JOB Admin** | `xuxueli/xxl-job-admin:2.4.2` | `8082` | `admin` / `123456` | 分布式定时任务调度（需先在 `dev-mysql` 初始化 SQL） | [containers/xxl-job](containers/xxl-job/docker-compose.yml) |
| **Prometheus + Grafana** | `prom/prometheus:v2.55.1` / `grafana:11.3.0` | `9090` / `3000`(UI) | `admin` / `admin123456` | 指标采集与监控大盘（已自动预置 Prometheus 数据源） | [containers/prometheus-grafana](containers/prometheus-grafana/docker-compose.yml) |
| **SkyWalking** | `apache/skywalking-*:10.1.0` | `11800` / `12800` / `8086`(UI) | 无 | 微服务全链路追踪与拓扑分析（默认 H2，可切 ES） | [containers/skywalking](containers/skywalking/docker-compose.yml) |
| **Ollama** | `ollama/ollama:latest` | `11434` | 无 | 本地大模型推理服务（适配 Spring AI 本地调试） | [containers/ollama](containers/ollama/docker-compose.yml) |
| **Open WebUI** | `ghcr.io/open-webui/open-webui:main` | `3002` | 首次访问自行注册 | 本地大模型网页对话界面（默认连 `dev-ollama`） | [containers/open-webui](containers/open-webui/docker-compose.yml) |
| **Qdrant** | `qdrant/qdrant:v1.12.5` | `6333`(HTTP) / `6334`(gRPC) | 无 | 轻量向量数据库（自带 Dashboard，适配 Spring AI RAG） | [containers/qdrant](containers/qdrant/docker-compose.yml) |
| **Milvus + Attu** | `milvusdb/milvus:v2.4.15` / `zilliz/attu:v2.4.9` | `19530`(gRPC) / `9091` / `8087`(UI) | 无 | 生产级 RAG 向量库（内置 etcd/MinIO 不占宿主端口） | [containers/milvus](containers/milvus/docker-compose.yml) |
| **Jenkins** | `jenkins/jenkins:lts-jdk17` | `8088`(UI) / `50000` | 首次启动日志/文件取密 | CI/CD 持续集成与自动化构建部署 | [containers/jenkins](containers/jenkins/docker-compose.yml) |
| **Gitea** | `gitea/gitea:1.22.6` | `3001`(HTTP) / `2222`(SSH) | 首次访问向导创建 | 轻量自建 Git（已放行向 `dev-jenkins` 发 Webhook） | [containers/gitea](containers/gitea/docker-compose.yml) |
| **SonarQube** | `sonarqube:10.7-community` | `9002` | `admin` / `admin` | 代码静态质量与安全漏洞扫描 | [containers/sonarqube](containers/sonarqube/docker-compose.yml) |
| **Nexus 3** | `sonatype/nexus3:3.75.1` | `8089`(UI/Maven) / `8090`(Docker) | 启动后读 `admin.password` | 私有 Maven / Docker 制品库 | [containers/nexus](containers/nexus/docker-compose.yml) |
| **Mailpit** | `axllent/mailpit:v1.21` | `1025`(SMTP) / `8025`(UI) | 无 | 本地假邮件服务器（拦截验证码/告警邮件到 Web 收件箱） | [containers/mailpit](containers/mailpit/docker-compose.yml) |

### 6.2 临时体验用单行 `docker run` 速查

**使用场景**：偶尔只想快速起一个一次性容器做几分钟测试，不想切目录跑 Compose（长期开发推荐直接用下面 6.3 的 `containers/` 脚本库）。

```powershell
# MySQL 8 临时实例
docker run -d --name tmp-mysql -p 3306:3306 -e MYSQL_ROOT_PASSWORD=root123456 -e TZ=Asia/Shanghai -v tmp_mysql_data:/var/lib/mysql mysql:8.0

# Redis 7 临时实例
docker run -d --name tmp-redis -p 6379:6379 -v tmp_redis_data:/data redis:7-alpine redis-server --appendonly yes --requirepass 123456

# Nginx 临时实例
docker run -d --name tmp-nginx -p 8080:80 nginx:1.27-alpine

# PostgreSQL 16 临时实例
docker run -d --name tmp-postgres -p 5432:5432 -e POSTGRES_PASSWORD=postgres123456 -v tmp_pg_data:/var/lib/postgresql/data postgres:16-alpine
```

### 6.3 使用 `containers/` 模块化脚本库

```powershell
# 1. 首次使用前创建一次共享网络（已创建过会提示 already exists，可忽略）
docker network create dev-net

# 2. 按需启动任意中间件，例如启动 MySQL 和 Redis
cd E:\Project\docker-learning\containers\mysql
docker compose up -d

cd E:\Project\docker-learning\containers\redis
docker compose up -d

# 3. 需要修改默认端口、密码或镜像版本（如 PostgreSQL 切 pgvector）时：
#    复制该目录下的 .env.example 为 .env，修改里面的变量值后重新执行 docker compose up -d
#    （.env 已被根 .gitignore 忽略，不会泄露密码）
Copy-Item .env.example .env
```

### 6.4 后期扩展规范：3 步新增任意常用容器

以后学到 **Kafka、Elasticsearch、MongoDB、Milvus、Qdrant、Grafana、Prometheus** 等新组件时，直接按下面 3 步扩充 [containers/](containers/README.md)：

1. **复制模板目录**：将 `containers\_template` 复制一份并命名为新服务名（全小写），例如 `containers\qdrant`。
2. **修改配置与变量**：编辑其中的 `docker-compose.yml` 和 `.env.example`，按 `# TODO:` 提示替换镜像版本、端口、环境变量、挂载卷和健康检查；所有可调参数保持 `${VAR:-默认值}` 写法，保证“不建 `.env` 也能直接跑”。
3. **登记到索引并验证**：在 `containers\README.md` 的总览表中补充一行，并执行 `docker compose config --quiet` 校验语法通过后再 `docker compose up -d` 启动。

```powershell
# 示例：快速复制模板目录来准备新增 qdrant 容器
Copy-Item -Recurse E:\Project\docker-learning\containers\_template E:\Project\docker-learning\containers\qdrant
cd E:\Project\docker-learning\containers\qdrant
# 编辑 docker-compose.yml 和 .env.example 后校验语法：
docker compose config --quiet
```

完整使用与扩展约定请见 [containers/README.md](containers/README.md)。
