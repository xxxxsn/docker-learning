# ============================================================
# 示例 v1：基础版 Spring Boot Dockerfile
# 使用场景：本地已经用 Maven 打好了 jar 包（target/*.jar），
#           想用最少步骤把它装进容器运行。
# 构建命令（在 Spring Boot 项目根目录执行）：
#   mvn clean package -DskipTests
#   docker build -t my-springboot:v1 .
# 运行命令：
#   docker run -d --name my-app-v1 -p 8080:8080 my-springboot:v1
# ============================================================

# 1. 基础镜像：Eclipse Temurin 17 JRE（仅含运行时，比完整 JDK 更轻量）
FROM eclipse-temurin:17-jre

# 2. 设置容器时区为东八区，保证日志时间、定时任务与本地一致
ENV TZ=Asia/Shanghai

# 3. 设置工作目录，若不存在会自动创建
WORKDIR /app

# 4. 把本地构建产物 jar 复制到容器工作目录，并统一命名为 app.jar
#    注意：要求构建上下文 target/ 目录下只有一个可执行 jar
COPY target/*.jar app.jar

# 5. 声明容器监听端口（仅作为文档说明，实际端口映射仍需 docker run -p）
EXPOSE 8080

# 6. 设置默认 JVM 参数：最多使用容器内存上限的 75%，运行时可用 -e JAVA_OPTS=... 覆盖
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75.0 -Dfile.encoding=UTF-8"

# 7. 使用 shell 形式启动，确保环境变量 $JAVA_OPTS 能正确展开
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]
