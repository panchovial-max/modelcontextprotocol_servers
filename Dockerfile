# syntax=docker/dockerfile:1
FROM eclipse-temurin:17-jdk AS build
WORKDIR /app
COPY mcp-java-server/ ./mcp-java-server/
RUN ./mvnw -v || true
RUN apt-get update && apt-get install -y maven && rm -rf /var/lib/apt/lists/*
RUN mvn -q -f mcp-java-server/pom.xml -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /srv
COPY --from=build /app/mcp-java-server/target/mcp-java-server-0.1.0-shaded.jar ./server.jar
ENTRYPOINT ["java","-jar","/srv/server.jar"]
