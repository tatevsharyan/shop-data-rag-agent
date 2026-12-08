# Build stage: compile the jar with Maven.
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q dependency:go-offline
COPY src src
RUN mvn -q -DskipTests package

# Run stage: only the JRE and the jar.
# The database (data/) and the embedding model (models/) are mounted at run time, not baked in:
# the Olist data has its own license, and the model is downloaded separately.
FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --create-home app
COPY --from=build /app/target/shop-assistant-0.1.0.jar app.jar
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
