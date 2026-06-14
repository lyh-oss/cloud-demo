# Java 17 基础镜像
FROM openjdk:17-jdk-slim

# 设置工作目录
WORKDIR /app

# 复制Maven构建的JAR包
COPY target/*.jar app.jar

# 暴露端口（默认，实际由各服务指定）
EXPOSE 8080

# 启动命令
ENTRYPOINT ["java", "-jar", "app.jar"]