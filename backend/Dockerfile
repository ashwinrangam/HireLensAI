# syntax=docker/dockerfile:1

FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /workspace

COPY mvnw .
COPY mvnw.cmd .
COPY .mvn .mvn
COPY pom.xml .
COPY common common
COPY auth auth
COPY candidate candidate
COPY employer employer
COPY jobs jobs
COPY ai ai
COPY search search
COPY integration integration
COPY app app

RUN chmod +x mvnw && ./mvnw -B -DskipTests clean package -pl app -am

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

RUN apk add --no-cache curl && \
    addgroup -S hirelens && adduser -S hirelens -G hirelens
USER hirelens

COPY --from=build /workspace/app/target/app-*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
