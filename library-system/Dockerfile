# 构建阶段：编译打包
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
RUN mvn -q dependency:go-offline -B
COPY src ./src
RUN mvn -q clean package -DskipTests -B

# 运行阶段：只带 JRE 和 jar
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /build/target/library-system-1.0.0.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
