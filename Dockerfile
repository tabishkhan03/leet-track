# Stage 1: Build the application
FROM maven:3.9.6-eclipse-temurin-21 AS builder
WORKDIR /app

# Copy the pom.xml and download dependencies
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy the source code and build the application
COPY src ./src
RUN mvn clean compile

# Command to run the application using Maven
ENV PORT=8080
EXPOSE $PORT
CMD ["mvn", "exec:java", "-Dexec.mainClass=com.tabish.leettrack.Main"]
