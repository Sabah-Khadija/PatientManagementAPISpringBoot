# Étape 1 : Build du projet avec Maven
FROM maven:3.9.9-eclipse-temurin-21 AS builder
WORKDIR /app

# Copier le pom et télécharger les dépendances
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copier le code source et construire le jar
COPY src ./src
RUN mvn clean package -DskipTests

# Étape 2 : Image d'exécution
FROM openjdk:21-jdk AS runner
WORKDIR /app

# Copier le jar depuis le builder
COPY --from=builder /app/target/*.jar ./app.jar

EXPOSE 4000
ENTRYPOINT ["java", "-jar", "app.jar"]
