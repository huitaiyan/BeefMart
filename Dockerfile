# 多阶段构建：编译 + 运行
FROM maven:3.8-openjdk-17 AS builder
WORKDIR /build
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -DskipTests -B

# 运行阶段
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# 创建必要目录（头像走OSS，无需本地uploads）
RUN mkdir -p /app/images /app/logs

# 从构建阶段复制 jar
COPY --from=builder /build/target/*.jar app.jar

# 复制静态资源（图片等）
COPY images/ /app/images/

# 复制 SQL 初始化脚本（供 docker-compose 中 mysql 使用）
COPY yuanhaoran.sql /app/sql/yuanhaoran.sql

EXPOSE 8888

ENV JAVA_OPTS="-Xms256m -Xmx512m"
ENV SPRING_PROFILES_ACTIVE=prod

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
