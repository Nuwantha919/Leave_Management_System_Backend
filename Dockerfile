# Stage 1: Use a Maven image that includes Java 21 to build the app
FROM maven:3-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
# Build the project but skip running the tests
RUN mvn clean install -DskipTests

# Stage 2: Use a lightweight Java 21 runtime for the final image
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
# Copy only the built application jar from the build stage
COPY --from=build /app/target/*.jar app.jar
# Expose the port the application runs on
EXPOSE 8080
# Command to run the application
ENTRYPOINT ["java", "-jar", "app.jar"]
