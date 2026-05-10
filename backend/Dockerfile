# 多阶段构建
FROM maven:3.8.6-eclipse-temurin-11 AS builder

WORKDIR /app

# 复制Maven配置文件（使用阿里云镜像源加速）
COPY settings.xml /usr/share/maven/ref/settings.xml

# 复制 pom.xml 并下载依赖（利用缓存，使用阿里云镜像源）
COPY pom.xml .
RUN mvn -s /usr/share/maven/ref/settings.xml dependency:go-offline -B

# 复制源代码并构建（使用阿里云镜像源）
COPY src ./src
RUN mvn -s /usr/share/maven/ref/settings.xml clean package -DskipTests -B

# 运行阶段
FROM eclipse-temurin:11-jre-alpine

WORKDIR /app

# 安装 curl（用于健康检查）
RUN apk add --no-cache curl

# 从构建阶段复制 jar 包
COPY --from=builder /app/target/*.jar app.jar

# 暴露端口
EXPOSE 8080

# 启动应用
ENTRYPOINT ["java", "-jar", "-Xmx512m", "-Xms256m", "app.jar"]
