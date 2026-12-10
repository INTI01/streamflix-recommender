
# Etapa 1: Compilación con Maven y Java 21
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -DskipTests -B

# Etapa 2: Ejecución ligera en producción
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/target/streamflix-recommender-1.0-SNAPSHOT.jar app.jar
EXPOSE 7070
ENTRYPOINT ["java", "-Xmx384m", "-jar", "app.jar"]