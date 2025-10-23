FROM maven:3.9.9-eclipse-temurin-17 AS builder

WORKDIR /app
COPY pom.xml .
# Ajouter des flags pour mieux gérer les téléchargements
RUN mvn dependency:go-offline -B -Dmaven.wagon.http.retryHandler.count=3
COPY src ./src
RUN mvn clean package -DskipTests

FROM openjdk:17-jdk-slim AS runner
WORKDIR /app
COPY --from=builder /app/target/analytic-service-0.0.1-SNAPSHOT.jar ./app.jar
EXPOSE 4002
ENTRYPOINT ["java", "-jar", "app.jar"]