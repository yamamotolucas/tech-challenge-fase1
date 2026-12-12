# ---------- 1. deps: baixa as dependências ----------
FROM maven:3.9-eclipse-temurin-21 AS deps
RUN apt-get update \
 && apt-get upgrade -y \
 && rm -rf /var/lib/apt/lists/*
WORKDIR /workspace
COPY pom.xml .
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -q dependency:go-offline

# ---------- 2. build: compila o código e gera o jar ----------
FROM deps AS build
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -q package -DskipTests

# ---------- 3. runtime: imagem final, só com JRE + jar ----------
FROM eclipse-temurin:21-jre-alpine AS runtime

# Atualiza os pacotes do Alpine
RUN apk upgrade --no-cache

WORKDIR /app

RUN addgroup -S spring && adduser -S spring -G spring
COPY --from=build --chown=spring:spring /workspace/target/*.jar app.jar
USER spring:spring

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
  CMD wget -qO- http://localhost:8080/v3/api-docs >/dev/null || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]