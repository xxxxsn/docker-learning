# ============================================================
# 示例 v2：多阶段构建优化版 Spring Boot Dockerfile
# 使用场景：服务器或 CI 环境没有安装 Maven/JDK，希望直接从源码构建；
#           同时缩小最终镜像体积、复用 Maven 依赖缓存、使用非 root 运行。
# 注意：请配合同目录下的 .dockerignore 一起放到 Spring Boot 项目根目录！
# 构建命令：
#   docker build -t my-springboot:v2 .
# 运行命令：
#   docker run -d --name my-app-v2 -p 8080:8080 my-springboot:v2
# ============================================================

# -------------------- 阶段 1：编译构建阶段 --------------------
# 使用包含 Maven 3.9 与 JDK 17 的镜像，并命名为 builder（不会进入最终运行镜像）
FROM maven:3.9-eclipse-temurin-17 AS builder

WORKDIR /build

# 优先单独复制 pom.xml 并预下载依赖：
# 利用 Docker 分层缓存，只要依赖声明未变化，改业务代码就不会重新下载依赖
COPY pom.xml .
RUN mvn dependency:go-offline -B

# 复制源代码并打包（-B 为批处理模式，日志更简洁）
COPY src ./src
RUN mvn clean package -DskipTests -B

# -------------------- 阶段 2：轻量运行阶段 --------------------
# 仅使用 Alpine 精简版 JRE，最终镜像只包含运行所需的最小环境
FROM eclipse-temurin:17-jre-alpine

# Alpine 默认不含完整时区文件，安装 tzdata 并配置上海时区
ENV TZ=Asia/Shanghai
RUN apk add --no-cache tzdata && \
    cp /usr/share/zoneinfo/Asia/Shanghai /etc/localtime && \
    echo "Asia/Shanghai" > /etc/timezone

# 创建非 root 用户和用户组（生产安全最佳实践：避免以 root 权限运行 Java 进程）
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

WORKDIR /app

# 从 builder 阶段仅复制最终生成的 jar 文件，并直接赋予 appuser 归属权
COPY --from=builder --chown=appuser:appgroup /build/target/*.jar app.jar

# 切换到普通用户执行后续启动命令
USER appuser

# 声明应用端口
EXPOSE 8080

# JVM 容器内存友好参数，可通过 docker run -e JAVA_OPTS=... 或 Compose environment 覆盖
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75.0 -Dfile.encoding=UTF-8"

# 启动 Spring Boot 应用
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]
