# 后端 Dockerfile - 多阶段构建
# 基础镜像选用支持 ARM64 和 AMD64 的跨平台版本

# ============ 构建阶段 ============
FROM --platform=$BUILDPLATFORM docker.m.daocloud.io/library/maven:3.9-eclipse-temurin-17 AS builder

WORKDIR /app

# 复制 pom.xml 先下载依赖（利用 Docker 缓存）
COPY pom.xml .
COPY settings.xml /usr/share/maven/ref/settings-docker.xml
RUN mvn -s /usr/share/maven/ref/settings-docker.xml dependency:go-offline -B

# 复制源码并编译（新目录结构）
COPY java ./java
COPY resources ./resources
RUN mvn -s /usr/share/maven/ref/settings-docker.xml clean package -DskipTests -B

# ============ 运行阶段 ============
# 使用 Eclipse Temurin JRE 17，支持多平台 (linux/amd64, linux/arm64)
FROM docker.m.daocloud.io/library/eclipse-temurin:17-jre

LABEL maintainer="ledger-app"
LABEL description="记账小程序后端服务"

WORKDIR /app

# 创建非 root 用户运行应用
RUN groupadd -r appgroup && useradd -r -g appgroup appuser

# 从构建阶段复制 jar 包
COPY --from=builder /app/target/*.jar app.jar

# 设置时区
ENV TZ=Asia/Shanghai
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

# 切换到非 root 用户
USER appuser

# 暴露端口
EXPOSE 8080

# JVM 优化参数
ENV JAVA_OPTS="-Xms256m -Xmx512m -XX:+UseG1GC -XX:+HeapDumpOnOutOfMemoryError"

# 启动命令
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
