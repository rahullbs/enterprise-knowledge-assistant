FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:21-jre-jammy
RUN useradd --system --create-home application
WORKDIR /app
COPY --from=build /workspace/target/enterprise-knowledge-assistant-0.1.0-SNAPSHOT.jar app.jar
USER application
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
