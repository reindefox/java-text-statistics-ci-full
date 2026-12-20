# syntax=docker/dockerfile:1

# Этап сборки: Maven и JDK используются только для компиляции приложения.
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /workspace

COPY pom.xml ./
RUN mvn --batch-mode --no-transfer-progress dependency:go-offline

COPY src ./src
RUN mvn --batch-mode --no-transfer-progress -DskipTests package \
    && cp target/java-text-statistics-*.jar /workspace/app.jar

# Этап выполнения: включены только Java 17 JRE и исполняемый JAR-файл.
FROM eclipse-temurin:17-jre-jammy AS runtime
WORKDIR /app

COPY --from=build /workspace/app.jar /app/app.jar

ENV PORT=8080
EXPOSE 8080

# Приложение слушает непривилегированный порт и запускается от имени пользователя без прав root.
USER 10001:10001
LABEL org.opencontainers.image.source="https://github.com/reindefox/java-text-statistics-ci-full"
ENTRYPOINT ["java", "-jar", "/app/app.jar"]