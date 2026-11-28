# Etape 1 : compilation (JDK 21 + Maven)
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 mvn -B -q package -DskipTests

# Etape 2 : execution (JRE 21 legere, utilisateur non root, curl pour le healthcheck)
FROM eclipse-temurin:21-jre
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/* \
    && useradd --system --uid 1001 --no-create-home app
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
USER app
EXPOSE 8080
# Les variables (JWT_SECRET, DB, RabbitMQ...) viennent de docker-compose, pas de l'image.
# La memoire est limitee par JAVA_TOOL_OPTIONS=-Xmx256m (docker-compose).
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
