# ---------- Etapa 1: compila o projeto ----------
FROM docker.io/library/maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build

# Baixa as dependências primeiro (fica em cache enquanto o pom.xml não mudar)
COPY pom.xml .
RUN mvn -q -B dependency:go-offline

COPY src ./src
# Os testes rodam no "mvn clean package" local/CI; aqui só empacota
RUN mvn -q -B package -DskipTests

# ---------- Etapa 2: imagem final, só com Java (JRE) e o JAR ----------
FROM docker.io/library/eclipse-temurin:17-jre-alpine
WORKDIR /app

# Roda sem privilégios de root
RUN addgroup -S app && adduser -S app -G app && mkdir -p /app/logs && chown -R app:app /app
USER app

COPY --from=build --chown=app:app /build/target/logistica-solidaria-*.jar app.jar

ENV SPRING_PROFILES_ACTIVE=prod \
    PORT=8080 \
    JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75"

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 \
  CMD wget -q -O /dev/null http://localhost:8080/login || exit 1

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
