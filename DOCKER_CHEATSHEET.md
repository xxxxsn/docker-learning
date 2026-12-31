# Docker 一页纸速查卡 & Windows / WSL2 避坑清单

> 适合平时开发时快速查命令和排错；系统性学习请看 [DOCKER_LEARNING_GUIDE.md](DOCKER_LEARNING_GUIDE.md)。

---

## 一、高频命令一页纸速查

### 1. 镜像管理
| 场景 | 命令 |
|---|---|
| 拉取指定版本镜像 | `docker pull redis:7-alpine` |
| 查看本地镜像 | `docker images` |
| 构建镜像（当前目录 Dockerfile） | `docker build -t my-app:v1 .` |
| 给镜像打标签 | `docker tag my-app:v1 registry/ns/my-app:1.0` |
| 推送到仓库 | `docker push registry/ns/my-app:1.0` |
| 删除镜像 | `docker rmi my-app:v1` |
| 离线导出 / 导入 | `docker save -o app.tar my-app:v1` / `docker load -i app.tar` |

### 2. 容器生命周期与排查
| 场景 | 命令 |
|---|---|
| 后台运行并映射端口 | `docker run -d --name web -p 8080:80 nginx:1.27-alpine` |
| 查看运行中 / 全部容器 | `docker ps` / `docker ps -a` |
| 停止 / 启动 / 重启 | `docker stop <名>` / `docker start <名>` / `docker restart <名>` |
| 强制删除容器 | `docker rm -f <名>` |
| 实时追踪最后 100 行日志 | `docker logs -f --tail 100 <名>` |
| 进入容器交互终端 | `docker exec -it <名> sh`（或 `bash`） |
| 宿主机 ↔ 容器拷文件 | `docker cp <名>:/path/a ./a` / `docker cp ./a <名>:/path/a` |
| 查看 IP / 退出码 / 是否 OOM | `docker inspect -f 'Exit={{.State.ExitCode}} OOM={{.State.OOMKilled}}' <名>` |
| 实时查看 CPU / 内存占用 | `docker stats` |

### 3. 数据卷与网络
| 场景 | 命令 |
|---|---|
| 创建 / 查看 / 删除数据卷 | `docker volume create v1` / `docker volume ls` / `docker volume rm v1` |
| 创建共享自定义网络 | `docker network create dev-net` |
| 查看网络内接入的容器 | `docker network inspect dev-net` |
| 查看磁盘空间占用 | `docker system df` |
| 安全清理（不删运行中容器和命名卷） | `docker system prune` |
| 仅清理构建缓存 | `docker builder prune` |

### 4. Docker Compose V2（必须在含 `docker-compose.yml` 目录执行）
| 场景 | 命令 |
|---|---|
| 校验配置语法（不启动容器） | `docker compose config --quiet` |
| 后台启动整套服务 | `docker compose up -d` |
| 改完 Dockerfile / 代码后重建启动 | `docker compose up -d --build` |
| 查看服务与健康状态 | `docker compose ps` |
| 追踪某个服务日志 | `docker compose logs -f <服务名>` |
| 进入某个服务容器 | `docker compose exec <服务名> sh` |
| 停止并移除容器（**保留数据卷**） | `docker compose down` |
| 停止并连数据卷一起彻底清空（**慎用**） | `docker compose down -v` |

---

## 二、容器日志防爆盘配置

Docker 默认的 `json-file` 日志驱动**没有大小上限**，长期运行的高流量容器可能写满磁盘。

### 方式 1：单个服务配置（推荐写进生产 `docker-compose.yml`）
```yaml
services:
  app:
    image: my-springboot:v2
    logging:
      driver: "json-file"
      options:
        max-size: "10m"   # 单个日志文件最大 10MB
        max-file: "3"     # 最多保留 3 个滚动文件（合计 30MB）
```

### 方式 2：全局默认配置（Docker Desktop → Settings → Docker Engine）
```json
{
  "log-driver": "json-file",
  "log-opts": {
    "max-size": "10m",
    "max-file": "3"
  }
}
```
修改后点击 **Apply & Restart**，仅对之后**新建**的容器生效。

---

## 三、Windows + Docker Desktop（WSL2）7 大高频避坑清单

### 坑 1：WSL2 内存越占越高，电脑发卡
Linux 内核会用空闲内存做页面缓存，默认可能吃掉宿主机 50% 物理内存。

**解决办法**：新建或编辑 `C:\Users\<你的用户名>\.wslconfig`：
```ini
[wsl2]
# 根据本机内存调整（如 16G 机器建议设 6GB~8GB）
memory=6GB
processors=4
swap=2GB
```
保存后在 PowerShell 执行 `wsl --shutdown`，再重新打开 Docker Desktop 生效。

### 坑 2：删了一堆镜像，C 盘 `ext4.vhdx` 还是没变小
WSL2 虚拟磁盘文件默认**只增不减**。

**解决办法**（通用 `diskpart` 法，Windows 家庭版/专业版都能用）：
```powershell
# 1. 先清理 Docker 内无用镜像与构建缓存
docker system prune
docker builder prune

# 2. 彻底退出 Docker Desktop，然后关闭 WSL2
wsl --shutdown

# 3. 定位你的 vhdx 文件路径（常见位置如下，以本机实际为准）
Get-ChildItem "$env:LOCALAPPDATA\Docker\wsl" -Recurse -Filter "*.vhdx" | Select-Object FullName, @{N="GB";E={[math]::Round($_.Length/1GB,2)}}

# 4. 以【管理员身份】打开 PowerShell，启动 diskpart 并压缩（替换成上一步查到的真实路径）
diskpart
# 进入 DISKPART> 提示符后依次执行：
#   select vdisk file="C:\Users\<用户名>\AppData\Local\Docker\wsl\disk\docker_data.vhdx"
#   attach vdisk readonly
#   compact vdisk
#   detach vdisk
#   exit
```

### 坑 3：CRLF 换行符导致容器内脚本报 `$'\r': command not found`
Windows 编辑器默认可能保存为 CRLF（`\r\n`），挂载进 Linux 容器后 Shell 会把 `\r` 当成命令一部分。

**解决办法**：
- 本仓库已添加 [.gitattributes](.gitattributes) 强制 `*.sh`、`*.yml`、`*.conf`、`Dockerfile` 等文件保持 LF（`\n`）。
- 自己新建脚本时，在 VS Code / IDEA 右下角确认行尾序列为 **`LF`**。

### 坑 4：拉取镜像慢或超时
- 打开 Docker Desktop → **Settings → Docker Engine**，在 JSON 中加入可用的国内镜像加速地址：
  ```json
  {
    "registry-mirrors": [
      "https://<你的加速地址>"
    ]
  }
  ```
- 如果你使用本地代理工具，去 **Settings → Resources → Proxies** 显式配置 HTTP/HTTPS Proxy 后重启。

### 坑 5：宿主机没起程序，却报错 `bind: An attempt was made to access a socket in a way forbidden`
通常是 **Windows Hyper-V / WinNAT 动态保留端口段**正好盖住了你要映射的端口。

**排查命令**：
```powershell
# 查看 Windows 当前保留的 TCP 端口段
netsh interface ipv4 show excludedportrange protocol=tcp
```
如果目标端口（如 `8080`、`8848`）落在某个排除范围内，最简单的方法是复制对应服务的 `.env.example` 为 `.env` 换一个宿主机端口。

### 坑 6：容器里用 `localhost` 连不上宿主机 IDEA 里的 Spring Boot
容器拥有独立的网络命名空间，容器内的 `localhost` 指的是**容器自己**，不是你的 Windows 宿主机。

**解决办法**：
- **容器 → 宿主机**：统一使用 `host.docker.internal`（例如 `http://host.docker.internal:8080`）。
- **容器 → 容器**：加入同一自定义网络（如本仓库统一的 `dev-net`），直接使用**容器名**（如 `dev-mysql:3306`、`dev-redis:6379`）。

### 坑 7：拉取 `minio/minio` 报 `pull access denied` / `401` / 镜像源 `403`
- **背景**：Chainguard 官方说明 MinIO 于 2025-10-23 停止发布免费社区版预编译二进制，Docker Hub（`registry-1.docker.io/minio/minio`）与 Quay（`quay.io/minio/minio`）上的镜像已撤下；同时国内第三方加速源返回 `403 Forbidden` 也可能是加速地址本身已失效。
- **替代方案**：本仓库已切换至 Chainguard 维护的 `cgr.dev/chainguard/minio:latest`（可按 `@sha256:...` 摘要固定版本以保证可重复部署）。
- **兼容提示**：
  - Chainguard 为 distroless 极简镜像，**不含 `mc`、`curl`、`sh`**，因此不要再配容器内 `healthcheck: ["CMD", "mc", "ready", "local"]`，改为从宿主机访问 `http://localhost:9000/minio/health/live` 探测。
  - 镜像 `Entrypoint` 已是 `["/usr/bin/minio"]`，Compose 中 `command` 直接从 `server` 开始传参即可（不要再多写一个 `minio`）。
  - 镜像默认以非 root 用户（UID `65532`）运行；如果挂载本地卷出现 `permission denied`，可先给卷授权或仅在本地调试时加上 `user: "0:0"`。
